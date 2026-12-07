package com.rahma.user.service;

import com.rahma.common.exception.BusinessException;
import com.rahma.user.dto.response.OrganizationResponse;
import com.rahma.user.entity.Organization;
import com.rahma.user.enums.OrganizationType;
import com.rahma.user.mapper.OrganizationMapper;
import com.rahma.user.repository.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;

    public OrganizationService(OrganizationRepository organizationRepository,
                               OrganizationMapper organizationMapper) {
        this.organizationRepository = organizationRepository;
        this.organizationMapper = organizationMapper;
    }

    @Transactional
    public OrganizationResponse create(Organization org) {
        org.setVerified(false);
        return organizationMapper.toResponse(organizationRepository.save(org));
    }

    @Transactional(readOnly = true)
    public OrganizationResponse get(UUID id) {
        return organizationMapper.toResponse(organizationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("ORG_NOT_FOUND", "Organization not found", 404)));
    }

    @Transactional
    public OrganizationResponse verify(UUID id) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("ORG_NOT_FOUND", "Organization not found", 404));
        org.setVerified(true);
        org.setVerifiedAt(Instant.now());
        return organizationMapper.toResponse(organizationRepository.save(org));
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> listVerified() {
        return organizationRepository.findByVerified(true).stream()
                .map(organizationMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> listByType(OrganizationType type) {
        return organizationRepository.findByType(type).stream()
                .map(organizationMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> listByCity(String city) {
        return organizationRepository.findByCityIgnoreCase(city).stream()
                .map(organizationMapper::toResponse).toList();
    }
}