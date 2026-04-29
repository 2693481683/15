package com.pethospital.service;

import com.pethospital.dto.MedicalRecordRequest;
import com.pethospital.entity.*;
import com.pethospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MedicalRecordService {

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    
    @Autowired
    private PetRepository petRepository;
    
    @Autowired
    private PetOwnerRepository petOwnerRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;

    public List<MedicalRecord> findAll() {
        return medicalRecordRepository.findAll();
    }

    public Optional<MedicalRecord> findById(Long id) {
        return medicalRecordRepository.findById(id);
    }

    public List<MedicalRecord> findByPetId(Long petId) {
        return medicalRecordRepository.findByPetId(petId);
    }

    public List<MedicalRecord> findByOwnerId(Long ownerId) {
        return medicalRecordRepository.findByOwnerId(ownerId);
    }

    public List<MedicalRecord> findByDoctorId(Long doctorId) {
        return medicalRecordRepository.findByDoctorId(doctorId);
    }

    public List<MedicalRecord> findByStatus(String status) {
        return medicalRecordRepository.findByStatus(status);
    }

    public MedicalRecord create(MedicalRecordRequest request) {
        MedicalRecord record = new MedicalRecord();
        
        Pet pet = petRepository.findById(request.getPetId())
            .orElseThrow(() -> new RuntimeException("宠物不存在"));
        record.setPet(pet);
        
        PetOwner owner = petOwnerRepository.findById(request.getOwnerId())
            .orElseThrow(() -> new RuntimeException("宠物主人不存在"));
        record.setOwner(owner);
        
        if (request.getAppointmentId() != null) {
            Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("预约不存在"));
            record.setAppointment(appointment);
        }
        
        User doctor = userRepository.findById(request.getDoctorId())
            .orElseThrow(() -> new RuntimeException("医生不存在"));
        record.setDoctor(doctor);
        
        record.setVisitDate(request.getVisitDate());
        record.setChiefComplaint(request.getChiefComplaint());
        record.setPresentIllness(request.getPresentIllness());
        record.setPastHistory(request.getPastHistory());
        record.setPhysicalExamination(request.getPhysicalExamination());
        record.setAuxiliaryExamination(request.getAuxiliaryExamination());
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatmentPlan(request.getTreatmentPlan());
        record.setStatus("IN_PROGRESS");
        
        MedicalRecord saved = medicalRecordRepository.save(record);
        
        if (saved.getAppointment() != null) {
            appointmentRepository.findById(saved.getAppointment().getId()).ifPresent(appointment -> {
                appointment.setStatus("IN_PROGRESS");
                appointmentRepository.save(appointment);
            });
        }
        
        return saved;
    }

    public MedicalRecord update(Long id, MedicalRecordRequest request) {
        MedicalRecord record = medicalRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("病历不存在"));
        
        if (request.getChiefComplaint() != null) {
            record.setChiefComplaint(request.getChiefComplaint());
        }
        if (request.getPresentIllness() != null) {
            record.setPresentIllness(request.getPresentIllness());
        }
        if (request.getPastHistory() != null) {
            record.setPastHistory(request.getPastHistory());
        }
        if (request.getPhysicalExamination() != null) {
            record.setPhysicalExamination(request.getPhysicalExamination());
        }
        if (request.getAuxiliaryExamination() != null) {
            record.setAuxiliaryExamination(request.getAuxiliaryExamination());
        }
        if (request.getDiagnosis() != null) {
            record.setDiagnosis(request.getDiagnosis());
        }
        if (request.getTreatmentPlan() != null) {
            record.setTreatmentPlan(request.getTreatmentPlan());
        }
        
        return medicalRecordRepository.save(record);
    }

    public MedicalRecord updateStatus(Long id, String status) {
        MedicalRecord record = medicalRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("病历不存在"));
        
        record.setStatus(status);
        MedicalRecord updated = medicalRecordRepository.save(record);
        
        if ("COMPLETED".equals(status) || "DISCHARGED".equals(status)) {
            if (updated.getAppointment() != null) {
                appointmentRepository.findById(updated.getAppointment().getId()).ifPresent(appointment -> {
                    appointment.setStatus("COMPLETED");
                    appointmentRepository.save(appointment);
                });
            }
        }
        
        return updated;
    }
}
