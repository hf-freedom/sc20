package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorkOrder {
    private String id;
    private String orderNo;
    private String productionPlanId;
    private String productionPlanNo;
    private String productId;
    private String productName;
    private Integer quantity;
    private String productionLineId;
    private String productionLineName;
    private String status;
    private List<WorkOrderMaterial> materials;
    private LocalDateTime scheduledStartDate;
    private LocalDateTime actualStartDate;
    private LocalDateTime expectedEndDate;
    private LocalDateTime actualEndDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private Boolean isRework = false;
    private String reworkOrderId;
    private String originalWorkOrderId;
}
