package com.manufacturing.erp.store;

import com.manufacturing.erp.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class DataStore {
    private final Map<String, Bom> boms = new ConcurrentHashMap<>();
    private final Map<String, MaterialInventory> materials = new ConcurrentHashMap<>();
    private final Map<String, SalesOrder> salesOrders = new ConcurrentHashMap<>();
    private final Map<String, ProductionPlan> productionPlans = new ConcurrentHashMap<>();
    private final Map<String, ProductionLine> productionLines = new ConcurrentHashMap<>();
    private final Map<String, PurchaseSuggestion> purchaseSuggestions = new ConcurrentHashMap<>();
    private final Map<String, PurchaseOrder> purchaseOrders = new ConcurrentHashMap<>();
    private final Map<String, WorkOrder> workOrders = new ConcurrentHashMap<>();
    private final Map<String, QualityInspection> qualityInspections = new ConcurrentHashMap<>();
    private final Map<String, ReworkOrder> reworkOrders = new ConcurrentHashMap<>();
    private final Map<String, ScrapOrder> scrapOrders = new ConcurrentHashMap<>();
    private final Map<String, ScheduleLog> scheduleLogs = new ConcurrentHashMap<>();

    private final AtomicInteger bomIdCounter = new AtomicInteger(1);
    private final AtomicInteger materialIdCounter = new AtomicInteger(1);
    private final AtomicInteger salesOrderIdCounter = new AtomicInteger(1);
    private final AtomicInteger productionPlanIdCounter = new AtomicInteger(1);
    private final AtomicInteger productionLineIdCounter = new AtomicInteger(1);
    private final AtomicInteger purchaseSuggestionIdCounter = new AtomicInteger(1);
    private final AtomicInteger purchaseOrderIdCounter = new AtomicInteger(1);
    private final AtomicInteger workOrderIdCounter = new AtomicInteger(1);
    private final AtomicInteger qualityInspectionIdCounter = new AtomicInteger(1);
    private final AtomicInteger reworkOrderIdCounter = new AtomicInteger(1);
    private final AtomicInteger scrapOrderIdCounter = new AtomicInteger(1);
    private final AtomicInteger scheduleLogIdCounter = new AtomicInteger(1);

    public Map<String, Bom> getBoms() { return boms; }
    public Map<String, MaterialInventory> getMaterials() { return materials; }
    public Map<String, SalesOrder> getSalesOrders() { return salesOrders; }
    public Map<String, ProductionPlan> getProductionPlans() { return productionPlans; }
    public Map<String, ProductionLine> getProductionLines() { return productionLines; }
    public Map<String, PurchaseSuggestion> getPurchaseSuggestions() { return purchaseSuggestions; }
    public Map<String, PurchaseOrder> getPurchaseOrders() { return purchaseOrders; }
    public Map<String, WorkOrder> getWorkOrders() { return workOrders; }
    public Map<String, QualityInspection> getQualityInspections() { return qualityInspections; }
    public Map<String, ReworkOrder> getReworkOrders() { return reworkOrders; }
    public Map<String, ScrapOrder> getScrapOrders() { return scrapOrders; }
    public Map<String, ScheduleLog> getScheduleLogs() { return scheduleLogs; }

    public int nextBomId() { return bomIdCounter.getAndIncrement(); }
    public int nextMaterialId() { return materialIdCounter.getAndIncrement(); }
    public int nextSalesOrderId() { return salesOrderIdCounter.getAndIncrement(); }
    public int nextProductionPlanId() { return productionPlanIdCounter.getAndIncrement(); }
    public int nextProductionLineId() { return productionLineIdCounter.getAndIncrement(); }
    public int nextPurchaseSuggestionId() { return purchaseSuggestionIdCounter.getAndIncrement(); }
    public int nextPurchaseOrderId() { return purchaseOrderIdCounter.getAndIncrement(); }
    public int nextWorkOrderId() { return workOrderIdCounter.getAndIncrement(); }
    public int nextQualityInspectionId() { return qualityInspectionIdCounter.getAndIncrement(); }
    public int nextReworkOrderId() { return reworkOrderIdCounter.getAndIncrement(); }
    public int nextScrapOrderId() { return scrapOrderIdCounter.getAndIncrement(); }
    public int nextScheduleLogId() { return scheduleLogIdCounter.getAndIncrement(); }

    public List<Bom> findBomsByProductId(String productId) {
        List<Bom> result = new ArrayList<>();
        for (Bom bom : boms.values()) {
            if (productId.equals(bom.getProductId())) {
                result.add(bom);
            }
        }
        return result;
    }

    public MaterialInventory findMaterialById(String materialId) {
        return materials.get(materialId);
    }

    public List<WorkOrder> findWorkOrdersByStatus(String status) {
        List<WorkOrder> result = new ArrayList<>();
        for (WorkOrder wo : workOrders.values()) {
            if (status.equals(wo.getStatus())) {
                result.add(wo);
            }
        }
        return result;
    }

    public List<WorkOrder> findWorkOrdersByProductionPlanId(String planId) {
        List<WorkOrder> result = new ArrayList<>();
        for (WorkOrder wo : workOrders.values()) {
            if (planId.equals(wo.getProductionPlanId())) {
                result.add(wo);
            }
        }
        return result;
    }
}
