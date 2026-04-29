package com.pethospital.repository;

import com.pethospital.entity.FollowUp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {
    List<FollowUp> findByMedicalRecordId(Long medicalRecordId);
    List<FollowUp> findByOperatorId(Long operatorId);
    List<FollowUp> findByStatus(String status);
}
