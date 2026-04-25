package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PurchaseOrder {
    private String id;
    private String orderNo;
    private String suggestionId;
    private String materialId;
    private String materialName;
    private Integer quantity;
    private String supplierName;
    private String status;
    private LocalDateTime orderDate;
    private LocalDateTime expectedArrivalDate;
    private LocalDateTime actualArrivalDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
