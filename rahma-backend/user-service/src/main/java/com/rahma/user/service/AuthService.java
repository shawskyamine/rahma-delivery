package com.rahma.user.service;

import com.rahma.common.enums.Language;
import com.rahma.common.enums.Role;
import com.rahma.common.exception.BusinessException;
import com.rahma.user.dto.request.LoginRequest;
import com.rahma.user.dto.request.RegisterRequest;
import com.rahma.user.dto.response.AuthResponse;
import com.rahma.user.dto.response.DonorProfileResponse;
import com.rahma.user.dto.response.UserResponse;
import com.rahma.user.dto.response.VolunteerProfileResponse;
import com.rahma.user.entity.DonorProfile;
import com.rahma.user.entity.RefreshToken;
import com.rahma.user.entity.User;
import com.rahma.user.entity.VolunteerProfile;
import com.rahma.user.enums.UserStatus;
import com.rahma.user.mapper.UserMapper;
import com.rahma.user.repository.DonorProfileRepository;
import com.rahma.user.repository.RefreshTokenRepository;
import com.rahma.user.repository.UserRepository;
import com.rahma.user.repository.VolunteerProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final VolunteerProfileRepository volunteerProfileRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final long refreshTtlDays;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       VolunteerProfileRepository volunteerProfileRepository,
                       DonorProfileRepository donorProfileRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       UserMapper userMapper,
                       @Value("${rahma.jwt.refresh-ttl-days:14}") long refreshTtlDays) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.volunteerProfileRepository = volunteerProfileRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.refreshTtlDays = refreshTtlDays;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        // uniqueness checks
        if (req.email() != null && userRepository.existsByEmail(req.email())) {
            throw new BusinessException("EMAIL_TAKEN", "An account with this email already exists", 409);
        }
        if (userRepository.existsByPhoneNumber(req.phoneNumber())) {
            throw new BusinessException("PHONE_TAKEN", "An account with this phone number already exists", 409);
        }

        User user = new User();
        user.setEmail(req.email());
        user.setPhoneNumber(req.phoneNumber());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName());
        user.setRole(req.role());
        user.setStatus(UserStatus.PENDING_VERIFICATION);
        user.setPreferredLanguage(req.preferredLanguage() != null ? req.preferredLanguage() : Language.FR);

        userRepository.save(user);

        // Auto-create role-specific profile
        if (req.role() == Role.VOLUNTEER) {
            VolunteerProfile vp = new VolunteerProfile();
            vp.setUserId(user.getId());
            vp.setVehicleType(com.rahma.user.enums.VehicleType.FOOT);
            vp.setMaxRadiusKm(10);
            vp.setAvailable(true);
            volunteerProfileRepository.save(vp);
        } else if (req.role() == Role.DONOR) {
            DonorProfile dp = new DonorProfile();
            dp.setUserId(user.getId());
            dp.setDonorType(com.rahma.user.enums.DonorType.INDIVIDUAL);
            donorProfileRepository.save(dp);
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        if ((req.email() == null || req.email().isBlank())
                && (req.phoneNumber() == null || req.phoneNumber().isBlank())) {
            throw new BusinessException("MISSING_IDENTIFIER", "Provide either email or phoneNumber", 400);
        }

        User user = userRepository.findByEmailOrPhoneNumber(req.email(), req.phoneNumber())
                .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS", "Invalid credentials", 401));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BusinessException("INVALID_CREDENTIALS", "Invalid credentials", 401);
        }

        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new BusinessException("ACCOUNT_SUSPENDED", "Account is suspended", 403);
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        String hash = sha256Hex(rawRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new BusinessException("INVALID_REFRESH_TOKEN", "Invalid refresh token", 401));

        if (stored.isRevoked()) {
            throw new BusinessException("REFRESH_TOKEN_REVOKED", "Refresh token has been revoked", 401);
        }
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("REFRESH_TOKEN_EXPIRED", "Refresh token expired", 401);
        }

        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", 404));

        // Rotate: revoke old token, issue new pair
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        return issueTokens(user);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String hash = sha256Hex(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Transactional
    public void verifyPhone(UUID userId, String otp) {
        // Simulated OTP in dev — accept 123456
        if (!"123456".equals(otp)) {
            throw new BusinessException("INVALID_OTP", "Invalid OTP code", 400);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", 404));
        user.setPhoneVerified(true);
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            user.setStatus(UserStatus.ACTIVE);
        }
        userRepository.save(user);
    }

    // ---------- internal helpers ----------

    private AuthResponse issueTokens(User user) {
        String access = jwtService.generateAccessToken(user);
        String rawRefresh = jwtService.generateRefreshToken();

        RefreshToken rt = new RefreshToken();
        rt.setUserId(user.getId());
        rt.setTokenHash(sha256Hex(rawRefresh));
        rt.setExpiresAt(Instant.now().plusSeconds(refreshTtlDays * 24 * 3600));
        refreshTokenRepository.save(rt);

        return new AuthResponse(access, rawRefresh, jwtService.getAccessTtlMinutes() * 60, toEnrichedUserResponse(user));
    }

    private UserResponse toEnrichedUserResponse(User user) {
        UserResponse base = userMapper.toResponse(user);
        VolunteerProfileResponse vp = volunteerProfileRepository.findById(user.getId())
                .map(userMapper::toResponse).orElse(null);
        DonorProfileResponse dp = donorProfileRepository.findById(user.getId())
                .map(userMapper::toResponse).orElse(null);
        return new UserResponse(
                base.id(), base.email(), base.phoneNumber(), base.fullName(), base.role(),
                base.status(), base.preferredLanguage(), base.organizationId(),
                base.phoneVerified(), base.lastLoginAt(), base.createdAt(),
                vp, dp
        );
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}