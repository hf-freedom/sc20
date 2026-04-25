package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScrapOrder {
    private String id;
    private String orderNo;
    private String qualityInspectionId;
    private String qualityInspectionNo;
    private String workOrderId;
    private String workOrderNo;
    private String productId;
    private String productName;
    private Integer quantity;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
