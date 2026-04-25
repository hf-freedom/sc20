package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MaterialInventory {
    private String id;
    private String materialId;
    private String materialName;
    private String materialCode;
    private Integer availableStock;
    private Integer lockedStock;
    private Integer inTransitStock;
    private Integer safetyStock;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
