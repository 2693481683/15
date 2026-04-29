package com.pethospital.repository;

import com.pethospital.entity.Drug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DrugRepository extends JpaRepository<Drug, Long> {
    List<Drug> findByCategory(String category);
    List<Drug> findByStatus(String status);
    
    @Query("SELECT d FROM Drug d WHERE d.stockQuantity <= d.minStock AND d.status = 'ACTIVE'")
    List<Drug> findLowStockDrugs();
}
