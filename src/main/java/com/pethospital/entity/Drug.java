package com.pethospital.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "drug")
public class Drug extends BaseEntity {
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 50)
    private String code;
    
    @Column(length = 50)
    private String category;
    
    @Column(length = 100)
    private String specification;
    
    @Column(length = 20)
    private String unit;
    
    @Column(length = 100)
    private String manufacturer;
    
    @Column(name = "purchase_price", precision = 10, scale = 2)
    private BigDecimal purchasePrice;
    
    @Column(name = "sale_price", precision = 10, scale = 2)
    private BigDecimal salePrice;
    
    @Column(name = "stock_quantity")
    private Integer stockQuantity = 0;
    
    @Column(name = "min_stock")
    private Integer minStock = 10;
    
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
    
    @Column(length = 20)
    private String status = "ACTIVE";
}
