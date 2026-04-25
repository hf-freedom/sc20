package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.Bom;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BomService {

    @Autowired
    private DataStore dataStore;

    public List<Bom> getAllBoms() {
        return new ArrayList<>(dataStore.getBoms().values());
    }

    public List<Bom> getBomsByProductId(String productId) {
        return dataStore.findBomsByProductId(productId);
    }

    public Bom createBom(Bom bom) {
        String id = "BOM" + String.format("%06d", dataStore.nextBomId());
        bom.setId(id);
        bom.setCreatedAt(LocalDateTime.now());
        bom.setUpdatedAt(LocalDateTime.now());
        dataStore.getBoms().put(id, bom);
        return bom;
    }

    public Bom updateBom(String id, Bom bom) {
        Bom existing = dataStore.getBoms().get(id);
        if (existing == null) {
            return null;
        }
        existing.setProductId(bom.getProductId());
        existing.setProductName(bom.getProductName());
        existing.setMaterialId(bom.getMaterialId());
        existing.setMaterialName(bom.getMaterialName());
        existing.setQuantity(bom.getQuantity());
        existing.setUpdatedAt(LocalDateTime.now());
        return existing;
    }

    public boolean deleteBom(String id) {
        return dataStore.getBoms().remove(id) != null;
    }
}
