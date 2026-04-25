package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QualityInspection {
    private String id;
    private String inspectionNo;
    private String workOrderId;
    private String workOrderNo;
    private String productId;
    private String productName;
    private Integer totalQuantity;
    private Integer passedQuantity;
    private Integer failedQuantity;
    private String result;
    private String inspector;
    private String remark;
    private String reworkOrderId;
    private String scrapOrderId;
    private LocalDateTime inspectionDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
