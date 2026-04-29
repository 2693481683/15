package com.pethospital.controller;

import com.pethospital.common.Result;
import com.pethospital.dto.AppointmentRequest;
import com.pethospital.entity.Appointment;
import com.pethospital.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public Result<List<Appointment>> getAll() {
        return Result.success(appointmentService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Appointment> getById(@PathVariable Long id) {
        Optional<Appointment> appointment = appointmentService.findById(id);
        return appointment.map(Result::success)
            .orElse(Result.error("预约不存在"));
    }

    @GetMapping("/pet/{petId}")
    public Result<List<Appointment>> getByPetId(@PathVariable Long petId) {
        return Result.success(appointmentService.findByPetId(petId));
    }

    @GetMapping("/owner/{ownerId}")
    public Result<List<Appointment>> getByOwnerId(@PathVariable Long ownerId) {
        return Result.success(appointmentService.findByOwnerId(ownerId));
    }

    @GetMapping("/doctor/{doctorId}")
    public Result<List<Appointment>> getByDoctorId(@PathVariable Long doctorId) {
        return Result.success(appointmentService.findByDoctorId(doctorId));
    }

    @GetMapping("/date/{date}")
    public Result<List<Appointment>> getByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(appointmentService.findByDate(date));
    }

    @GetMapping("/status/{status}")
    public Result<List<Appointment>> getByStatus(@PathVariable String status) {
        return Result.success(appointmentService.findByStatus(status));
    }

    @PostMapping
    public Result<Appointment> create(@Valid @RequestBody AppointmentRequest request) {
        try {
            Appointment appointment = appointmentService.create(request);
            return Result.success(appointment);
        } catch (Exception e) {
            return Result.error("创建预约失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Appointment> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            Appointment appointment = appointmentService.updateStatus(id, status);
            return Result.success(appointment);
        } catch (Exception e) {
            return Result.error("更新状态失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            appointmentService.delete(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
