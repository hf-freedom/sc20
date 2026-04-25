package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.MaterialInventory;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MaterialService {

    @Autowired
    private DataStore dataStore;

    public List<MaterialInventory> getAllMaterials() {
        return new ArrayList<>(dataStore.getMaterials().values());
    }

    public MaterialInventory getMaterialById(String id) {
        return dataStore.getMaterials().get(id);
    }

    public MaterialInventory createMaterial(MaterialInventory material) {
        String id = "MAT" + String.format("%06d", dataStore.nextMaterialId());
        material.setId(id);
        if (material.getAvailableStock() == null) material.setAvailableStock(0);
        if (material.getLockedStock() == null) material.setLockedStock(0);
        if (material.getInTransitStock() == null) material.setInTransitStock(0);
        if (material.getSafetyStock() == null) material.setSafetyStock(0);
        material.setCreatedAt(LocalDateTime.now());
        material.setUpdatedAt(LocalDateTime.now());
        dataStore.getMaterials().put(id, material);
        return material;
    }

    public MaterialInventory updateMaterial(String id, MaterialInventory material) {
        MaterialInventory existing = dataStore.getMaterials().get(id);
        if (existing == null) {
            return null;
        }
        existing.setMaterialName(material.getMaterialName());
        existing.setMaterialCode(material.getMaterialCode());
        existing.setUnit(material.getUnit());
        existing.setSafetyStock(material.getSafetyStock());
        existing.setUpdatedAt(LocalDateTime.now());
        return existing;
    }

    public boolean lockMaterial(String materialId, int quantity) {
        MaterialInventory material = dataStore.findMaterialById(materialId);
        if (material == null) {
            return false;
        }
        if (material.getAvailableStock() < quantity) {
            return false;
        }
        material.setAvailableStock(material.getAvailableStock() - quantity);
        material.setLockedStock(material.getLockedStock() + quantity);
        material.setUpdatedAt(LocalDateTime.now());
        return true;
    }

    public boolean unlockMaterial(String materialId, int quantity) {
        MaterialInventory material = dataStore.findMaterialById(materialId);
        if (material == null) {
            return false;
        }
        if (material.getLockedStock() < quantity) {
            return false;
        }
        material.setLockedStock(material.getLockedStock() - quantity);
        material.setAvailableStock(material.getAvailableStock() + quantity);
        material.setUpdatedAt(LocalDateTime.now());
        return true;
    }

    public boolean consumeLockedMaterial(String materialId, int quantity) {
        MaterialInventory material = dataStore.findMaterialById(materialId);
        if (material == null) {
            return false;
        }
        if (material.getLockedStock() < quantity) {
            return false;
        }
        material.setLockedStock(material.getLockedStock() - quantity);
        material.setUpdatedAt(LocalDateTime.now());
        return true;
    }

    public boolean addStock(String materialId, int quantity) {
        MaterialInventory material = dataStore.findMaterialById(materialId);
        if (material == null) {
            return false;
        }
        material.setAvailableStock(material.getAvailableStock() + quantity);
        material.setUpdatedAt(LocalDateTime.now());
        return true;
    }

    public boolean deleteMaterial(String id) {
        return dataStore.getMaterials().remove(id) != null;
    }
}
