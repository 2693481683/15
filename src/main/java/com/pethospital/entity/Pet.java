package com.pethospital.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "pet")
public class Pet extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private PetOwner owner;
    
    @Column(nullable = false, length = 50)
    private String name;
    
    @Column(length = 50)
    private String species;
    
    @Column(length = 100)
    private String breed;
    
    @Column(length = 10)
    private String gender;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal weight;
    
    @Column(length = 50)
    private String color;
    
    @Column(length = 20)
    private String status = "ACTIVE";
}
