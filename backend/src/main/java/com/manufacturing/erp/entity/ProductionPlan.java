package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductionPlan {
    private String id;
    private String planNo;
    private String salesOrderId;
    private String salesOrderNo;
    private String productId;
    private String productName;
    private Integer totalQuantity;
    private Integer remainingQuantity;
    private LocalDate planDate;
    private String productionLineId;
    private String productionLineName;
    private String status;
    private List<String> workOrderIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
