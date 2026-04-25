package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReworkOrder {
    private String id;
    private String orderNo;
    private String qualityInspectionId;
    private String qualityInspectionNo;
    private String workOrderId;
    private String workOrderNo;
    private String productId;
    private String productName;
    private Integer quantity;
    private String status;
    
    private String reworkWorkOrderId;
    private String reworkWorkOrderNo;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
