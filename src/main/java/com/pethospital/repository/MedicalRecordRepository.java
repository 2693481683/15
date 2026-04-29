package com.pethospital.repository;

import com.pethospital.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPetId(Long petId);
    List<MedicalRecord> findByOwnerId(Long ownerId);
    List<MedicalRecord> findByDoctorId(Long doctorId);
    List<MedicalRecord> findByStatus(String status);
}
