package com.rahma.user.service;

import com.rahma.common.exception.BusinessException;
import com.rahma.user.dto.response.DonorProfileResponse;
import com.rahma.user.entity.DonorProfile;
import com.rahma.user.enums.DonorType;
import com.rahma.user.mapper.UserMapper;
import com.rahma.user.repository.DonorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DonorService {

    private final DonorProfileRepository donorProfileRepository;
    private final UserMapper userMapper;

    public DonorService(DonorProfileRepository donorProfileRepository,
                        UserMapper userMapper) {
        this.donorProfileRepository = donorProfileRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public DonorProfileResponse getProfile(UUID userId) {
        return userMapper.toResponse(donorProfileRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("PROFILE_NOT_FOUND", "Donor profile not found", 404)));
    }

    @Transactional
    public DonorProfileResponse ensureProfile(UUID userId, DonorType type) {
        return donorProfileRepository.findById(userId)
                .map(userMapper::toResponse)
                .orElseGet(() -> {
                    DonorProfile dp = new DonorProfile();
                    dp.setUserId(userId);
                    dp.setDonorType(type != null ? type : DonorType.INDIVIDUAL);
                    return userMapper.toResponse(donorProfileRepository.save(dp));
                });
    }

    @Transactional
    public void incrementDonations(UUID userId) {
        donorProfileRepository.findById(userId).ifPresent(dp -> {
            dp.setTotalDonationsCount(dp.getTotalDonationsCount() + 1);
            dp.setUpdatedAt(Instant.now());
            donorProfileRepository.save(dp);
        });
    }

    @Transactional(readOnly = true)
    public List<DonorProfileResponse> listByType(DonorType type) {
        return donorProfileRepository.findByDonorType(type).stream()
                .map(userMapper::toResponse).toList();
    }
}