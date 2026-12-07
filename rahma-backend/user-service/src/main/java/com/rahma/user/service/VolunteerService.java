package com.rahma.user.service;

import com.rahma.common.exception.BusinessException;
import com.rahma.user.dto.request.UpdateAvailabilityRequest;
import com.rahma.user.dto.request.UpdateLocationRequest;
import com.rahma.user.dto.response.VolunteerProfileResponse;
import com.rahma.user.entity.VolunteerProfile;
import com.rahma.user.enums.VehicleType;
import com.rahma.user.mapper.UserMapper;
import com.rahma.user.repository.VolunteerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class VolunteerService {

    private final VolunteerProfileRepository volunteerProfileRepository;
    private final UserMapper userMapper;

    public VolunteerService(VolunteerProfileRepository volunteerProfileRepository,
                            UserMapper userMapper) {
        this.volunteerProfileRepository = volunteerProfileRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public VolunteerProfileResponse getProfile(UUID userId) {
        return userMapper.toResponse(volunteerProfileRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("PROFILE_NOT_FOUND", "Volunteer profile not found", 404)));
    }

    @Transactional
    public VolunteerProfileResponse updateAvailability(UUID userId, UpdateAvailabilityRequest req) {
        VolunteerProfile vp = volunteerProfileRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("PROFILE_NOT_FOUND", "Volunteer profile not found", 404));
        vp.setAvailable(req.available());
        if (req.maxRadiusKm() != null) vp.setMaxRadiusKm(req.maxRadiusKm());
        if (req.vehicleType() != null) vp.setVehicleType(req.vehicleType());
        vp.setUpdatedAt(Instant.now());
        return userMapper.toResponse(volunteerProfileRepository.save(vp));
    }

    @Transactional
    public VolunteerProfileResponse updateLocation(UUID userId, UpdateLocationRequest req) {
        VolunteerProfile vp = volunteerProfileRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("PROFILE_NOT_FOUND", "Volunteer profile not found", 404));
        vp.setCurrentLatitude(req.latitude());
        vp.setCurrentLongitude(req.longitude());
        vp.setLastLocationAt(Instant.now());
        vp.setUpdatedAt(Instant.now());
        return userMapper.toResponse(volunteerProfileRepository.save(vp));
    }

    @Transactional(readOnly = true)
    public List<VolunteerProfileResponse> findNearby(double lat, double lng, int radiusKm) {
        return volunteerProfileRepository.findNearby(lat, lng, radiusKm).stream()
                .map(userMapper::toResponse).toList();
    }

    @Transactional
    public void incrementDeliveries(UUID userId) {
        volunteerProfileRepository.findById(userId).ifPresent(vp -> {
            vp.setDeliveriesCompleted(vp.getDeliveriesCompleted() + 1);
            vp.setUpdatedAt(Instant.now());
            volunteerProfileRepository.save(vp);
        });
    }
}