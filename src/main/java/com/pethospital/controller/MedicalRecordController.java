package com.pethospital.controller;

import com.pethospital.common.Result;
import com.pethospital.dto.MedicalRecordRequest;
import com.pethospital.entity.MedicalRecord;
import com.pethospital.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping
    public Result<List<MedicalRecord>> getAll() {
        return Result.success(medicalRecordService.findAll());
    }

    @GetMapping("/{id}")
    public Result<MedicalRecord> getById(@PathVariable Long id) {
        Optional<MedicalRecord> record = medicalRecordService.findById(id);
        return record.map(Result::success)
            .orElse(Result.error("病历不存在"));
    }

    @GetMapping("/pet/{petId}")
    public Result<List<MedicalRecord>> getByPetId(@PathVariable Long petId) {
        return Result.success(medicalRecordService.findByPetId(petId));
    }

    @GetMapping("/owner/{ownerId}")
    public Result<List<MedicalRecord>> getByOwnerId(@PathVariable Long ownerId) {
        return Result.success(medicalRecordService.findByOwnerId(ownerId));
    }

    @GetMapping("/doctor/{doctorId}")
    public Result<List<MedicalRecord>> getByDoctorId(@PathVariable Long doctorId) {
        return Result.success(medicalRecordService.findByDoctorId(doctorId));
    }

    @GetMapping("/status/{status}")
    public Result<List<MedicalRecord>> getByStatus(@PathVariable String status) {
        return Result.success(medicalRecordService.findByStatus(status));
    }

    @PostMapping
    public Result<MedicalRecord> create(@Valid @RequestBody MedicalRecordRequest request) {
        try {
            MedicalRecord record = medicalRecordService.create(request);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error("创建病历失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<MedicalRecord> update(@PathVariable Long id, @Valid @RequestBody MedicalRecordRequest request) {
        try {
            MedicalRecord record = medicalRecordService.update(id, request);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error("更新病历失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<MedicalRecord> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            MedicalRecord record = medicalRecordService.updateStatus(id, status);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error("更新状态失败：" + e.getMessage());
        }
    }
}
