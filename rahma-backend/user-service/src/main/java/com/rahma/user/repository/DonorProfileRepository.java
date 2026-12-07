package com.rahma.user.repository;

import com.rahma.user.entity.DonorProfile;
import com.rahma.user.enums.DonorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DonorProfileRepository extends JpaRepository<DonorProfile, UUID> {

    List<DonorProfile> findByDonorType(DonorType donorType);
}