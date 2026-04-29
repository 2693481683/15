package com.pethospital.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentRequest {
    @NotNull(message = "宠物ID不能为空")
    private Long petId;
    
    @NotNull(message = "主人ID不能为空")
    private Long ownerId;
    
    @NotNull(message = "科室ID不能为空")
    private Long departmentId;
    
    private Long doctorId;
    
    @NotNull(message = "预约日期不能为空")
    private LocalDate appointmentDate;
    
    @NotNull(message = "预约时间不能为空")
    private LocalTime appointmentTime;
    
    private String appointmentType;
    
    private String symptoms;
    
    private String remark;
}
