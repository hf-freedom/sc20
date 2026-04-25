package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.*;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PurchaseService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private MaterialService materialService;

    public List<PurchaseSuggestion> getAllSuggestions() {
        return new ArrayList<>(dataStore.getPurchaseSuggestions().values());
    }

    public List<PurchaseOrder> getAllOrders() {
        return new ArrayList<>(dataStore.getPurchaseOrders().values());
    }

    public PurchaseSuggestion getSuggestionById(String id) {
        return dataStore.getPurchaseSuggestions().get(id);
    }

    public PurchaseOrder getOrderById(String id) {
        return dataStore.getPurchaseOrders().get(id);
    }

    public PurchaseSuggestion createSuggestion(String materialId, int requiredQty, int availableStock, int lockedStock) {
        MaterialInventory material = materialService.getMaterialById(materialId);
        String materialName = material != null ? material.getMaterialName() : "Unknown";

        PurchaseSuggestion suggestion = new PurchaseSuggestion();
        String id = "PS" + String.format("%06d", dataStore.nextPurchaseSuggestionId());
        suggestion.setId(id);
        suggestion.setSuggestionNo("PS" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
        suggestion.setMaterialId(materialId);
        suggestion.setMaterialName(materialName);
        suggestion.setRequiredQuantity(requiredQty);
        suggestion.setAvailableStock(availableStock);
        suggestion.setLockedStock(lockedStock);
        suggestion.setSuggestedQuantity(requiredQty);
        suggestion.setStatus("PENDING");
        suggestion.setCreatedAt(LocalDateTime.now());
        suggestion.setUpdatedAt(LocalDateTime.now());

        dataStore.getPurchaseSuggestions().put(id, suggestion);
        return suggestion;
    }

    public PurchaseOrder createOrderFromSuggestion(String suggestionId, String supplierName) {
        PurchaseSuggestion suggestion = dataStore.getPurchaseSuggestions().get(suggestionId);
        if (suggestion == null) {
            return null;
        }

        PurchaseOrder order = new PurchaseOrder();
        String id = "PO" + String.format("%06d", dataStore.nextPurchaseOrderId());
        order.setId(id);
        order.setOrderNo("PO" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
        order.setSuggestionId(suggestionId);
        order.setMaterialId(suggestion.getMaterialId());
        order.setMaterialName(suggestion.getMaterialName());
        order.setQuantity(suggestion.getSuggestedQuantity());
        order.setSupplierName(supplierName);
        order.setStatus("ORDERED");
        order.setOrderDate(LocalDateTime.now());
        order.setExpectedArrivalDate(LocalDateTime.now().plusDays(7));
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        dataStore.getPurchaseOrders().put(id, order);

        MaterialInventory material = materialService.getMaterialById(suggestion.getMaterialId());
        if (material != null) {
            material.setInTransitStock(material.getInTransitStock() + order.getQuantity());
        }

        suggestion.setStatus("ORDERED");
        suggestion.setUpdatedAt(LocalDateTime.now());

        return order;
    }

    public PurchaseOrder receivePurchase(String purchaseOrderId) {
        PurchaseOrder order = dataStore.getPurchaseOrders().get(purchaseOrderId);
        if (order == null || !"ORDERED".equals(order.getStatus())) {
            return null;
        }

        materialService.addStock(order.getMaterialId(), order.getQuantity());

        MaterialInventory material = materialService.getMaterialById(order.getMaterialId());
        if (material != null) {
            material.setInTransitStock(material.getInTransitStock() - order.getQuantity());
        }

        order.setStatus("RECEIVED");
        order.setActualArrivalDate(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        recheckMaterialShortageWorkOrders(order.getMaterialId());

        return order;
    }

    private void recheckMaterialShortageWorkOrders(String materialId) {
        List<WorkOrder> shortageWorkOrders = dataStore.findWorkOrdersByStatus("MATERIAL_SHORTAGE");
        for (WorkOrder wo : shortageWorkOrders) {
            boolean hasThisMaterial = false;
            boolean allMaterialsOk = true;
            
            for (WorkOrderMaterial wom : wo.getMaterials()) {
                if (materialId.equals(wom.getMaterialId())) {
                    hasThisMaterial = true;
                }
                if (wom.getLockedQuantity() > 0) {
                    continue;
                }
                MaterialInventory mat = materialService.getMaterialById(wom.getMaterialId());
                if (mat == null || mat.getAvailableStock() < wom.getRequiredQuantity()) {
                    allMaterialsOk = false;
                }
            }
            
            if (hasThisMaterial && allMaterialsOk) {
                for (WorkOrderMaterial wom : wo.getMaterials()) {
                    if (wom.getLockedQuantity() <= 0) {
                        materialService.lockMaterial(wom.getMaterialId(), wom.getRequiredQuantity());
                        wom.setLockedQuantity(wom.getRequiredQuantity());
                    }
                }
                wo.setStatus("PENDING");
                wo.setUpdatedAt(LocalDateTime.now());
                
                updateProductionPlanStatus(wo.getProductionPlanId());
            }
        }
    }
    
    private void updateProductionPlanStatus(String planId) {
        ProductionPlan plan = dataStore.getProductionPlans().get(planId);
        if (plan == null) {
            return;
        }
        
        List<WorkOrder> planWorkOrders = dataStore.findWorkOrdersByProductionPlanId(planId);
        boolean allPending = true;
        boolean hasShortage = false;
        
        for (WorkOrder wo : planWorkOrders) {
            if ("MATERIAL_SHORTAGE".equals(wo.getStatus())) {
                hasShortage = true;
                allPending = false;
                break;
            }
        }
        
        if (allPending && !hasShortage && "MATERIAL_SHORTAGE".equals(plan.getStatus())) {
            plan.setStatus("PENDING");
            plan.setUpdatedAt(LocalDateTime.now());
        }
    }
}
