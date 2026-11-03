package com.example.demo.repository;

import com.example.demo.models.Band;
import com.example.demo.models.ProjectProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BandsRepository extends JpaRepository<Band, Long> {

    List<Band> findByProjectProfile(ProjectProfile projectProfile);

    Band findByBandCodeAndProjectProfile(String bandCode,
                                         ProjectProfile projectProfile);

    @Query("""
           SELECT b
           FROM Band b
           WHERE b.id = :bandId
           AND b.projectProfile.id = :projectProfileId
           """)
    Band findByIdAndProjectProfile(@Param("bandId") Long bandId,
                                     @Param("projectProfileId") Long projectProfileId);

    @Query(value = """
            SELECT raw_type
            FROM BAND
            WHERE project_profile_id = :projectCode
            GROUP BY raw_type
            """, nativeQuery = true)
    List<String> getRawsBandByProjectId(@Param("projectCode") Long projectCode);

    @Query(value = """
            SELECT *
            FROM BAND
            WHERE project_profile_id = :projectCode
            AND unit = :unit
            """, nativeQuery = true)
    List<Band> getBandByProjectIdGroupByUnit(@Param("projectCode") Long projectCode,
                                             @Param("unit") String unit);

    @Query(value = """
            SELECT unit
            FROM BAND
            WHERE project_profile_id = :projectCode
            GROUP BY unit
            """, nativeQuery = true)
    List<String> getAllUnits(@Param("projectCode") Long projectCode);

    @Query(value = """
            SELECT *
            FROM BAND
            WHERE project_profile_id = :projectCode
            AND raw_type = :rawType
            ORDER BY thickness ASC
            """, nativeQuery = true)
    List<Band> getBandByRawType(@Param("projectCode") Long projectCode,
                                @Param("rawType") String rawType);

    void deleteByProjectProfile(ProjectProfile projectProfile);

    @Query(value = """
            SELECT DISTINCT raw_type
            FROM BAND
            WHERE project_profile_id = :projectCode
            """, nativeQuery = true)
    List<String> getRawTypeByProjectId(@Param("projectCode") Long projectCode);

    @Query("""
           SELECT b.restQuantity
           FROM Band b
           WHERE b.bandCode = :bandCode
           AND b.projectProfile.id = :projectProfileId
           """)
    double findRestQuantityByBandCodeAndProjectProfile(
            @Param("bandCode") String bandCode,
            @Param("projectProfileId") Long projectProfileId);

    @Query("""
           SELECT SUM(b.restQuantity * 100.0) / SUM(b.totalQuantity)
           FROM Band b
           WHERE b.projectProfile.id = :id
           """)
    Double sumUsedMaterial(@Param("id") Long id);

    @Query(value = """
            SELECT SUM(total_quantity)
            FROM BAND
            """, nativeQuery = true)
    Double findTotalQuantity();
}
