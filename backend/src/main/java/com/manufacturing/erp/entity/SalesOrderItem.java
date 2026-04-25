package com.manufacturing.erp.entity;

import lombok.Data;

@Data
public class SalesOrderItem {
    private String productId;
    private String productName;
    private Integer quantity;
    private String unit;
}
