package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Bom {
    private String id;
    private String productId;
    private String productName;
    private String materialId;
    private String materialName;
    private Integer quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
