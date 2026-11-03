package com.example.demo.repository;

import com.example.demo.DTO.RawTypeTotalDto;
import com.example.demo.DTO.ThicknessUnitDTO;
import com.example.demo.models.BandsToJobOrder;
import com.example.demo.payload.RawTypeDTO;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BandsToJobOrderRepository extends JpaRepository<BandsToJobOrder, Long> {

    /* --------------------------------------------------------------------------
     * BASIC FINDERS
     * -------------------------------------------------------------------------- */

    List<BandsToJobOrder> findByJobOrder_JobOrderNumber(String jobOrderId);

    List<BandsToJobOrder> findByProjectProfileId(Long projectProfileId);

    List<BandsToJobOrder> findByBandCodeAndProjectCode(String bandCode, String projectCode);

    Optional<BandsToJobOrder> findByUniqueId(String uniqueId);

    Optional<BandsToJobOrder> findByJobOrder_JobOrderNumberAndBandCode(
            String jobOrderId,
            String bandCode
    );

    Optional<BandsToJobOrder> findByUniqueIdAndJobOrder_JobOrderNumberAndWidthAndHeight(
            String uniqueId,
            String jobOrderId,
            String width,
            String height
    );

    /* --------------------------------------------------------------------------
     * UNITS
     * -------------------------------------------------------------------------- */

    @Query("""
            SELECT DISTINCT p.unit
            FROM BandsToJobOrder p
            WHERE p.jobOrder.id = :jobOrderId
            ORDER BY p.unit
            """)
    List<String> findDistinctUnitsByJobOrderId(
            @Param("jobOrderId") Long jobOrderId
    );

    @Query("""
            SELECT p
            FROM BandsToJobOrder p
            WHERE p.unit = :unit
            AND p.jobOrder.id = :jobOrderId
            """)
    List<BandsToJobOrder> findByUnitAndJobOrderId(
            @Param("unit") String unit,
            @Param("jobOrderId") Long jobOrderId
    );

    /* --------------------------------------------------------------------------
     * JOB ORDERS
     * -------------------------------------------------------------------------- */

    @Query("""
            SELECT DISTINCT p.jobOrder.id
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            """)
    List<Long> findDistinctJobOrdersByProjectProfileId(
            @Param("projectProfileId") Long projectProfileId
    );

    @Query("""
            SELECT p
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            """)
    List<BandsToJobOrder> findByProjectProfileIdAndJobOrderId(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId
    );

    @Query("""
            SELECT DISTINCT p.bandCode
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            """)
    List<String> findDistinctBandCodesByProjectProfileIdAndJobOrderId(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId
    );

    /* --------------------------------------------------------------------------
     * BANDS
     * -------------------------------------------------------------------------- */

    @Query("""
            SELECT p
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.bandCode = :bandCode
            """)
    List<BandsToJobOrder> findByProjectProfileIdAndBandCode(
            @Param("projectProfileId") Long projectProfileId,
            @Param("bandCode") String bandCode
    );

    @Query("""
            SELECT DISTINCT p.jobOrder.jobOrderNumber
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.bandCode = :bandCode
            """)
    List<String> findBandDetails(
            @Param("projectProfileId") Long projectProfileId,
            @Param("bandCode") String bandCode
    );

    /* --------------------------------------------------------------------------
     * RAW TYPES
     * -------------------------------------------------------------------------- */

    @Query("""
            SELECT DISTINCT p.rawType
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            """)
    List<String> findDistinctRawTypesByProjectAndJobOrder(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId
    );

    @Query("""
            SELECT p
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            AND p.rawType = :rawType
            """)
    List<BandsToJobOrder> findByProjectProfileIdAndJobOrderIdAndRawType(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId,
            @Param("rawType") String rawType
    );

    @Query("""
    SELECT new com.example.demo.DTO.RawTypeTotalDto(
        b.rawType,
        SUM(b.mainTotal)
    )
    FROM BandsToJobOrder b
    WHERE b.projectProfileId = :projectProfileId
      AND b.jobOrder.id = :jobOrderId
    GROUP BY b.rawType
    """)
    List<RawTypeTotalDto> findMainTotalSumByRawType(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId
    );

    @Query("""
            SELECT DISTINCT p
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            ORDER BY p.rawType
            """)
    List<BandsToJobOrder> findGroupedByRawType(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId
    );

    @Query("""
            SELECT DISTINCT p
            FROM BandsToJobOrder p
            WHERE p.jobOrder.id = :jobOrderId
            ORDER BY p.rawType
            """)
    List<BandsToJobOrder> allJobOrderIdGroupByRawType(
            @Param("jobOrderId") Long jobOrderId
    );

    /* --------------------------------------------------------------------------
     * THICKNESS
     * -------------------------------------------------------------------------- */

    @Query("""
            SELECT DISTINCT p.thickness
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectCode
            AND p.jobOrder.id = :jobOrderId
            AND p.rawType = :rawType
            ORDER BY p.thickness ASC
            """)
    List<String> findDistinctThicknesses(
            @Param("projectCode") Long projectCode,
            @Param("jobOrderId") Long jobOrderId,
            @Param("rawType") String rawType
    );

    @Query("""
            SELECT p
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            AND p.rawType = :rawType
            AND p.thickness = :thickness
            AND p.unit = :unit
            """)
    List<BandsToJobOrder> findByThicknessAndRawTypeAndUnit(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId,
            @Param("rawType") String rawType,
            @Param("thickness") String thickness,
            @Param("unit") String unit
    );

    @Query(value = """
            SELECT DISTINCT
                   thickness AS thickness,
                   unit AS unit,
                   raw_type AS rawType
            FROM bands_to_job_order
            WHERE project_profile_id = :projectCode
              AND job_order_id = :jobOrderId
              AND raw_type = :rawType
            ORDER BY thickness ASC
            """, nativeQuery = true)
    List<ThicknessUnitDTO> findDistinctThicknessAndUnit(
            @Param("projectCode") Long projectCode,
            @Param("jobOrderId") Long jobOrderId,
            @Param("rawType") String rawType
    );

    /* --------------------------------------------------------------------------
     * SUMS & TOTALS
     * -------------------------------------------------------------------------- */

    @Query("""
            SELECT COALESCE(SUM(p.mainTotal), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.bandCode = :bandCode
            """)
    Double sumMainTotalByBandCode(
            @Param("projectProfileId") Long projectProfileId,
            @Param("bandCode") String bandCode
    );

    @Query("""
            SELECT COALESCE(SUM(p.mainTotal), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.bandCode = :bandCode
            AND p.rawType = :rawType
            AND p.thickness = :thickness
            """)
    Double sumMainTotalByRawTypeAndThickness(
            @Param("projectProfileId") Long projectProfileId,
            @Param("bandCode") String bandCode,
            @Param("rawType") String rawType,
            @Param("thickness") String thickness
    );

    @Query("""
            SELECT COALESCE(SUM(p.mainTotal), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            AND p.rawType = :rawType
            """)
    Double sumMainTotalByRawType(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId,
            @Param("rawType") String rawType
    );

    @Query("""
            SELECT COALESCE(SUM(p.mainQuantity), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            AND p.rawType = :rawType
            """)
    Double sumMainQuantityByRawType(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId,
            @Param("rawType") String rawType
    );

    @Query("""
            SELECT COALESCE(SUM(p.mainQuantity * p.repetition), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.jobOrder.id = :jobOrderId
            """)
    Double sumMainQuantity(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId
    );

    @Query("""
            SELECT COALESCE(SUM(p.quantity), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.rawType = :rawType
            """)
    Double sumQuantityByRawType(
            @Param("projectProfileId") Long projectProfileId,
            @Param("rawType") String rawType
    );

    @Query("""
            SELECT COALESCE(SUM(p.mainTotal), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            AND p.bandCode = :bandCode
            AND p.jobOrder.jobOrderNumber = :jobOrderId
            """)
    Double sumMainTotalByBandCodeAndJobOrder(
            @Param("projectProfileId") Long projectProfileId,
            @Param("bandCode") String bandCode,
            @Param("jobOrderId") String jobOrderId
    );

    @Query("""
            SELECT COALESCE(SUM(p.mainQuantity * p.repetition), 0)
            FROM BandsToJobOrder p
            WHERE p.projectProfileId = :projectProfileId
            """)
    double sumTotalWorkOrderByProject(
            @Param("projectProfileId") Long id
    );

    /* --------------------------------------------------------------------------
     * REPORTS
     * -------------------------------------------------------------------------- */

    @Query(value = """
            SELECT
                raw_type AS rawType,
                SUM(main_total) AS total
            FROM bands_to_job_order
            WHERE project_profile_id = :projectProfileId
            AND job_order_id = :jobOrderId
            GROUP BY raw_type
            """, nativeQuery = true)
    List<RawTypeDTO> getMaterialsByWorkOrder(
            @Param("projectProfileId") Long projectProfileId,
            @Param("jobOrderId") Long jobOrderId
    );

    /* --------------------------------------------------------------------------
     * DELETES
     * -------------------------------------------------------------------------- */

    @Transactional
    @Modifying
    @Query(value = """
            DELETE FROM job_order_bands_to_job_orders
            WHERE bands_to_job_orders_id = :id
            """, nativeQuery = true)
    void deleteRelationByBandsToJobOrderId(@Param("id") Long id);

    void deleteByProjectProfileId(Long projectProfileId);

    /* --------------------------------------------------------------------------
     * PROCEDURES
     * -------------------------------------------------------------------------- */

    @Procedure(procedureName = "deducting_quantity_from_bands")
    void deductingQuantityFromBands(
            @Param("p_project_code") String projectCode,
            @Param("p_job_order_id") String jobOrderId
    );

    @Query(value = """
            SELECT SUM(total) AS underFabrication
            FROM bands_to_job_order
            """, nativeQuery = true)
    Double findUnderFabricationAnalysis();
}