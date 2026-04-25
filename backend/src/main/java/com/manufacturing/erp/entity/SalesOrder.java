package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SalesOrder {
    private String id;
    private String orderNo;
    private String customerName;
    private List<SalesOrderItem> items;
    private String status;
    private LocalDateTime orderDate;
    private LocalDateTime deliveryDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
