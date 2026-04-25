package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductionLine {
    private String id;
    private String lineName;
    private String lineCode;
    private Integer dailyCapacity;
    private String supportedProductType;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
