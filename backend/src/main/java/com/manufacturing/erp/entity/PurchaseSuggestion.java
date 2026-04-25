package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PurchaseSuggestion {
    private String id;
    private String suggestionNo;
    private String materialId;
    private String materialName;
    private Integer requiredQuantity;
    private Integer availableStock;
    private Integer lockedStock;
    private Integer suggestedQuantity;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
