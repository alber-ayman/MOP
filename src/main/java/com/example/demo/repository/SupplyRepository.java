package com.example.demo.repository;

import com.example.demo.models.Supply;
import com.example.demo.models.SupplyDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplyRepository extends JpaRepository<Supply,Long> {

    Optional<Supply> findAllById(Long id);

    Supply getAllBySupplyNumber(String supplierNumber);

    List<Supply> findByPurchaseManagerTrue();

    @Modifying
    @Transactional
    @Query("""
    UPDATE Supply e
    SET e.purchaseManager = false
    WHERE e.supplyNumber = :SupplyNumber
    """)
    int updatePurchaseManagerBySupplyNumber(@Param("SupplyNumber") String SupplyNumber);
}
