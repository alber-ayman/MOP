package com.example.demo.repository;

import com.example.demo.models.MaterialIssueRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface MaterialIssueRequestReporitory extends JpaRepository<MaterialIssueRequest,Long>{
    List<MaterialIssueRequest> findAllByWorkOrderNo(String workOrder);

    List<MaterialIssueRequest> findByStoreManagerTrue();

    List<MaterialIssueRequest> findByGeneralManagerTrue();

    @Modifying
    @Transactional
    @Query("""
    UPDATE MaterialIssueRequest e
    SET e.storeManager = false
    WHERE e.workOrderNo = :workOrderNo
    """)
    int updateStoreManagerByWorkOrderNo(@Param("workOrderNo") String workOrderNo);

    @Modifying
    @Transactional
    @Query("""
    UPDATE MaterialIssueRequest e
    SET e.generalManager = false
    WHERE e.workOrderNo = :workOrderNo
    """)
    int generalManagerApproval(@Param("workOrderNo") String workOrderNo);
}
