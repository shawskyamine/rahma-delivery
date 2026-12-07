package com.rahma.user.service;

import com.rahma.common.enums.Role;
import com.rahma.common.exception.BusinessException;
import com.rahma.user.dto.request.UpdateUserRequest;
import com.rahma.user.dto.response.DonorProfileResponse;
import com.rahma.user.dto.response.UserResponse;
import com.rahma.user.dto.response.VolunteerProfileResponse;
import com.rahma.user.entity.User;
import com.rahma.user.enums.UserStatus;
import com.rahma.user.mapper.UserMapper;
import com.rahma.user.repository.DonorProfileRepository;
import com.rahma.user.repository.UserRepository;
import com.rahma.user.repository.VolunteerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final VolunteerProfileRepository volunteerProfileRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository,
                       VolunteerProfileRepository volunteerProfileRepository,
                       DonorProfileRepository donorProfileRepository,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.volunteerProfileRepository = volunteerProfileRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public UserResponse getMe(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", 404));
        return enrich(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID userId) {
        return enrich(userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", 404)));
    }

    @Transactional
    public UserResponse updateMe(UUID userId, UpdateUserRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", 404));

        if (req.email() != null && !req.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(req.email())) {
                throw new BusinessException("EMAIL_TAKEN", "Email already in use", 409);
            }
            user.setEmail(req.email());
        }
        if (req.fullName() != null && !req.fullName().isBlank()) {
            user.setFullName(req.fullName());
        }
        if (req.preferredLanguage() != null) {
            user.setPreferredLanguage(req.preferredLanguage());
        }

        return enrich(userRepository.save(user));
    }

    @Transactional
    public UserResponse changeStatus(UUID userId, UserStatus newStatus) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", 404));
        user.setStatus(newStatus);
        return enrich(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listByRole(Role role) {
        return userRepository.findByRole(role).stream().map(this::enrich).toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listByStatus(UserStatus status) {
        return userRepository.findByStatus(status).stream().map(this::enrich).toList();
    }

    private UserResponse enrich(User user) {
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
}