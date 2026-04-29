package com.pethospital.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class MedicalRecordRequest {
    @NotNull(message = "宠物ID不能为空")
    private Long petId;
    
    @NotNull(message = "主人ID不能为空")
    private Long ownerId;
    
    private Long appointmentId;
    
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    
    @NotNull(message = "就诊日期不能为空")
    private LocalDate visitDate;
    
    private String chiefComplaint;
    
    private String presentIllness;
    
    private String pastHistory;
    
    private String physicalExamination;
    
    private String auxiliaryExamination;
    
    private String diagnosis;
    
    private String treatmentPlan;
}
