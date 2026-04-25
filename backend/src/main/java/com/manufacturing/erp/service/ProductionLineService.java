package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.ProductionLine;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductionLineService {

    @Autowired
    private DataStore dataStore;

    public List<ProductionLine> getAllLines() {
        return new ArrayList<>(dataStore.getProductionLines().values());
    }

    public ProductionLine getLineById(String id) {
        return dataStore.getProductionLines().get(id);
    }

    public ProductionLine createLine(ProductionLine line) {
        String id = "PL" + String.format("%06d", dataStore.nextProductionLineId());
        line.setId(id);
        line.setCreatedAt(LocalDateTime.now());
        line.setUpdatedAt(LocalDateTime.now());
        dataStore.getProductionLines().put(id, line);
        return line;
    }

    public ProductionLine findSuitableLine(String productId) {
        for (ProductionLine line : dataStore.getProductionLines().values()) {
            if ("ACTIVE".equals(line.getStatus()) && 
                (line.getSupportedProductType() == null || 
                 line.getSupportedProductType().contains("ALL") ||
                 productId.startsWith(line.getSupportedProductType()))) {
                return line;
            }
        }
        if (!dataStore.getProductionLines().isEmpty()) {
            for (ProductionLine line : dataStore.getProductionLines().values()) {
                if ("ACTIVE".equals(line.getStatus())) {
                    return line;
                }
            }
        }
        return null;
    }

    public ProductionLine updateLine(String id, ProductionLine line) {
        ProductionLine existing = dataStore.getProductionLines().get(id);
        if (existing == null) {
            return null;
        }
        existing.setLineName(line.getLineName());
        existing.setLineCode(line.getLineCode());
        existing.setDailyCapacity(line.getDailyCapacity());
        existing.setSupportedProductType(line.getSupportedProductType());
        existing.setStatus(line.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());
        return existing;
    }

    public boolean deleteLine(String id) {
        return dataStore.getProductionLines().remove(id) != null;
    }
}
