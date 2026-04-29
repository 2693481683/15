package com.pethospital.service;

import com.pethospital.dto.AppointmentRequest;
import com.pethospital.entity.*;
import com.pethospital.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private PetRepository petRepository;
    
    @Autowired
    private PetOwnerRepository petOwnerRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public Optional<Appointment> findById(Long id) {
        return appointmentRepository.findById(id);
    }

    public List<Appointment> findByPetId(Long petId) {
        return appointmentRepository.findByPetId(petId);
    }

    public List<Appointment> findByOwnerId(Long ownerId) {
        return appointmentRepository.findByOwnerId(ownerId);
    }

    public List<Appointment> findByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    public List<Appointment> findByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date);
    }

    public List<Appointment> findByStatus(String status) {
        return appointmentRepository.findByStatus(status);
    }

    public Appointment create(AppointmentRequest request) {
        Appointment appointment = new Appointment();
        
        Pet pet = petRepository.findById(request.getPetId())
            .orElseThrow(() -> new RuntimeException("宠物不存在"));
        appointment.setPet(pet);
        
        PetOwner owner = petOwnerRepository.findById(request.getOwnerId())
            .orElseThrow(() -> new RuntimeException("宠物主人不存在"));
        appointment.setOwner(owner);
        
        Department department = departmentRepository.findById(request.getDepartmentId())
            .orElseThrow(() -> new RuntimeException("科室不存在"));
        appointment.setDepartment(department);
        
        if (request.getDoctorId() != null) {
            User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("医生不存在"));
            appointment.setDoctor(doctor);
        }
        
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setAppointmentType(request.getAppointmentType());
        appointment.setSymptoms(request.getSymptoms());
        appointment.setRemark(request.getRemark());
        appointment.setStatus("PENDING");
        
        Appointment saved = appointmentRepository.save(appointment);
        
        if (saved.getDoctor() != null) {
            notificationService.createNotification(
                saved.getDoctor().getId(),
                "新预约通知",
                "您有一个新的预约：" + saved.getPet().getName() + "，预约时间：" + saved.getAppointmentDate() + " " + saved.getAppointmentTime(),
                "APPOINTMENT",
                saved.getId()
            );
        }
        
        return saved;
    }

    public Appointment updateStatus(Long id, String status) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("预约不存在"));
        
        appointment.setStatus(status);
        Appointment updated = appointmentRepository.save(appointment);
        
        if (updated.getDoctor() != null) {
            String statusText = "";
            switch (status) {
                case "CONFIRMED": statusText = "已确认"; break;
                case "COMPLETED": statusText = "已完成"; break;
                case "CANCELLED": statusText = "已取消"; break;
            }
            notificationService.createNotification(
                updated.getDoctor().getId(),
                "预约状态更新",
                "预约状态已更新为：" + statusText + "，宠物：" + updated.getPet().getName(),
                "APPOINTMENT",
                updated.getId()
            );
        }
        
        return updated;
    }

    public void delete(Long id) {
        appointmentRepository.deleteById(id);
    }
}
