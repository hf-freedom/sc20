package com.manufacturing.erp.entity;

import lombok.Data;

@Data
public class WorkOrderMaterial {
    private String materialId;
    private String materialName;
    private Integer requiredQuantity;
    private Integer lockedQuantity;
    private String unit;
}
