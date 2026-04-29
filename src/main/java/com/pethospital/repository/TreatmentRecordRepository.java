package com.pethospital.repository;

import com.pethospital.entity.TreatmentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TreatmentRecordRepository extends JpaRepository<TreatmentRecord, Long> {
    List<TreatmentRecord> findByMedicalRecordId(Long medicalRecordId);
    List<TreatmentRecord> findByOperatorId(Long operatorId);
    List<TreatmentRecord> findByStatus(String status);
}
