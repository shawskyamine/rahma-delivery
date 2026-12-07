package com.rahma.user.repository;

import com.rahma.user.entity.Organization;
import com.rahma.user.enums.OrganizationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    List<Organization> findByVerified(boolean verified);

    List<Organization> findByType(OrganizationType type);

    List<Organization> findByVerifiedAndType(boolean verified, OrganizationType type);

    List<Organization> findByCityIgnoreCase(String city);
}