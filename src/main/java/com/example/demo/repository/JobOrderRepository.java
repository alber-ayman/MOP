package com.example.demo.repository;

import com.example.demo.models.JobOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobOrderRepository extends JpaRepository<JobOrder,Long> {

    @Query(
            value = """
        SELECT MAX(j.number)
        FROM Job_Order j
        WHERE project_profile_id = :projectId
          AND j.year = EXTRACT(YEAR FROM CURRENT_DATE)
        """,
            nativeQuery = true)
    Integer findMaxNumber(@Param("projectId") Long projectId);

    @Query(value = "SELECT MAX(j.id) FROM Job_Order j", nativeQuery = true)
    Long findMaxId();

    @Query(value = "SELECT * FROM Job_Order where project_profile_id = :projectCode ORDER BY id DESC LIMIT 1 ", nativeQuery = true)
    JobOrder findLastInserted(@Param("projectCode")Long projectCode);


    @Query(value = "SELECT * FROM Job_Order where project_code = :projectCode and inc_Number = :incNumber", nativeQuery = true)
    JobOrder getByProjectCodeAndIncNumber(@Param("projectCode")String projectCode,@Param("incNumber") int incNumber);

    @Query(value = "SELECT * FROM Job_Order where project_profile_id = :project_profile_id and work_order_header = :job_order_Number", nativeQuery = true)
    JobOrder getByProjectCodeAndJobOrderNumber(@Param("project_profile_id")Long projectCode,@Param("job_order_Number") String jobOrderNumber);


    List<JobOrder> findByProjectProfileIdOrderByIdDesc(Long id);

    JobOrder getByJobOrderNumber(String jobOrder);

    void deleteByProjectProfileId(Long id);

    @Query(value = "SELECT * FROM job_order where created_by = :userName order by id desc limit 1", nativeQuery = true)
    JobOrder getJobOrderByUser(@Param("userName") String userName);

    @Query(value = "SELECT * FROM job_order where approved = false", nativeQuery = true)
    List<JobOrder> getPendingJobOrder();

    @Query(value = "SELECT * FROM job_order where manufacturing_manager is true and manufacturing_approve is false", nativeQuery = true)
    List<JobOrder> getPendingManufacturingJobOrder();

    @Query(value = "SELECT * FROM job_order where store_manager is true and store_approved is false", nativeQuery = true)
    List<JobOrder> getPendingStoreJobOrder();

    @Query(value = "SELECT * FROM job_order where purchasing_manager is true and purchase_approved is false", nativeQuery = true)
    List<JobOrder> getPendingPurchaseJobOrder();

    @Query(value = "SELECT * FROM job_order where created_by = :userName and reverted is true", nativeQuery = true)
    List<JobOrder> getRevertedWorkOrdersByUser(@Param("userName") String userName);

    List<JobOrder> getByProjectCode(String projectCode);

    @Query(value = "SELECT * FROM job_order order BY project_code asc", nativeQuery = true)
    List<JobOrder> FindAllGroupByProject();

    @Query(value = """
    SELECT *
    FROM job_order
    WHERE project_profile_id = :projectId
      AND job_order_date >= :fromDate
      AND job_order_date <= :toDate
    ORDER BY project_profile_id DESC
    """, nativeQuery = true)
    List<JobOrder> findByProjectProfileIdByDate(
            @Param("projectId") Long projectId,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate);

    @Query(value = """
    SELECT *
    FROM job_order
    WHERE project_profile_id = :projectId
      AND job_order_date >= :fromDate
      AND job_order_date <= :toDate
      AND status = :status
    ORDER BY project_profile_id DESC
    """, nativeQuery = true)
    List<JobOrder> findByProjectAndDateAndPercentageStatus(@Param("projectId") Long projectId,
                                                 @Param("fromDate") String fromDate,
                                                 @Param("toDate") String toDate,
                                                 @Param("status") int status);

    @Query(value = """
    SELECT *
    FROM job_order
    WHERE job_order_date >= :fromDate
      AND job_order_date <= :toDate
    ORDER BY project_profile_id DESC
    """, nativeQuery = true)
    List<JobOrder> findByAllProjectProfileIdByDate(@Param("fromDate")String from,@Param("toDate") String to);

    @Query(value = """
    SELECT *
    FROM job_order
    WHERE job_order_date >= :fromDate
      AND job_order_date <= :toDate
      AND status = :status
    ORDER BY project_profile_id DESC
    """, nativeQuery = true)
    List<JobOrder> findByAllProjectAndDateAndPercentageStatus(@Param("fromDate")String from,@Param("toDate") String to,@Param("status") int status);

    Optional<JobOrder> findByJobOrderNumber(String jobOrderId);
}
