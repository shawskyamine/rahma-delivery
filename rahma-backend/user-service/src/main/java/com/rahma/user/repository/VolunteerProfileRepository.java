package com.rahma.user.repository;

import com.rahma.user.entity.VolunteerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, UUID> {

    List<VolunteerProfile> findByAvailable(boolean available);

    /**
     * Haversine-based nearby search. PostGIS ST_DWithin upgrade happens in a later brick.
     * Returns volunteers sorted by straight-line distance (km).
     */
    @Query(value = """
            SELECT vp.* FROM volunteer_profiles vp
            WHERE vp.available = true
              AND vp.current_latitude IS NOT NULL
              AND vp.current_longitude IS NOT NULL
              AND (6371 * acos(
                    cos(radians(:lat)) * cos(radians(vp.current_latitude)) *
                    cos(radians(vp.current_longitude) - radians(:lng)) +
                    sin(radians(:lat)) * sin(radians(vp.current_latitude))
                  )) <= :radiusKm
            ORDER BY (6371 * acos(
                    cos(radians(:lat)) * cos(radians(vp.current_latitude)) *
                    cos(radians(vp.current_longitude) - radians(:lng)) +
                    sin(radians(:lat)) * sin(radians(vp.current_latitude))
                  ))
            """, nativeQuery = true)
    List<VolunteerProfile> findNearby(@Param("lat") double lat,
                                       @Param("lng") double lng,
                                       @Param("radiusKm") int radiusKm);
}