package com.pethospital.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "treatment_record")
public class TreatmentRecord extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medical_record_id", nullable = false)
    private MedicalRecord medicalRecord;
    
    @Column(name = "treatment_date", nullable = false)
    private LocalDate treatmentDate;
    
    @Column(name = "treatment_type", length = 50)
    private String treatmentType;
    
    @Column(name = "treatment_content", columnDefinition = "TEXT")
    private String treatmentContent;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "operator_id", nullable = false)
    private User operator;
    
    @Column(length = 500)
    private String remark;
    
    @Column(length = 20)
    private String status = "PENDING";
}
