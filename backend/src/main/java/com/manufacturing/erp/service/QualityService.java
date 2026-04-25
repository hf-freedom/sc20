package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.*;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class QualityService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private MaterialService materialService;

    public List<QualityInspection> getAllInspections() {
        return new ArrayList<>(dataStore.getQualityInspections().values());
    }

    public QualityInspection getInspectionById(String id) {
        return dataStore.getQualityInspections().get(id);
    }

    public QualityInspection createInspection(String workOrderId) {
        WorkOrder wo = dataStore.getWorkOrders().get(workOrderId);
        if (wo == null || !"COMPLETED".equals(wo.getStatus())) {
            throw new RuntimeException("工单不存在或未完成");
        }

        QualityInspection inspection = new QualityInspection();
        String id = "QI" + String.format("%06d", dataStore.nextQualityInspectionId());
        inspection.setId(id);
        inspection.setInspectionNo("QI" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
        inspection.setWorkOrderId(workOrderId);
        inspection.setWorkOrderNo(wo.getOrderNo());
        inspection.setProductId(wo.getProductId());
        inspection.setProductName(wo.getProductName());
        inspection.setTotalQuantity(wo.getQuantity());
        inspection.setPassedQuantity(0);
        inspection.setFailedQuantity(0);
        inspection.setResult("PENDING");
        inspection.setInspectionDate(LocalDateTime.now());
        inspection.setCreatedAt(LocalDateTime.now());
        inspection.setUpdatedAt(LocalDateTime.now());

        dataStore.getQualityInspections().put(id, inspection);

        wo.setStatus("IN_QUALITY");
        wo.setUpdatedAt(LocalDateTime.now());

        return inspection;
    }

    public QualityInspection passInspection(String id, int passedQty, String inspector) {
        QualityInspection inspection = dataStore.getQualityInspections().get(id);
        if (inspection == null) {
            return null;
        }

        WorkOrder wo = dataStore.getWorkOrders().get(inspection.getWorkOrderId());
        if (wo == null) {
            return null;
        }

        inspection.setPassedQuantity(passedQty);
        inspection.setFailedQuantity(inspection.getTotalQuantity() - passedQty);
        inspection.setResult("PASSED");
        inspection.setInspector(inspector);
        inspection.setInspectionDate(LocalDateTime.now());
        inspection.setUpdatedAt(LocalDateTime.now());

        for (WorkOrderMaterial wom : wo.getMaterials()) {
            materialService.consumeLockedMaterial(wom.getMaterialId(), wom.getLockedQuantity());
        }

        wo.setStatus("QUALITY_PASSED");
        wo.setUpdatedAt(LocalDateTime.now());

        return inspection;
    }

    public QualityInspection failInspection(String id, int failedQty, String inspector, String remark, boolean createRework) {
        QualityInspection inspection = dataStore.getQualityInspections().get(id);
        if (inspection == null) {
            return null;
        }

        WorkOrder wo = dataStore.getWorkOrders().get(inspection.getWorkOrderId());
        if (wo == null) {
            return null;
        }

        inspection.setPassedQuantity(inspection.getTotalQuantity() - failedQty);
        inspection.setFailedQuantity(failedQty);
        inspection.setResult("FAILED");
        inspection.setInspector(inspector);
        inspection.setRemark(remark);
        inspection.setInspectionDate(LocalDateTime.now());
        inspection.setUpdatedAt(LocalDateTime.now());

        wo.setStatus("QUALITY_FAILED");
        wo.setUpdatedAt(LocalDateTime.now());

        if (createRework && failedQty > 0) {
            ReworkOrder rework = new ReworkOrder();
            String reworkId = "RO" + String.format("%06d", dataStore.nextReworkOrderId());
            rework.setId(reworkId);
            rework.setOrderNo("RO" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
            rework.setQualityInspectionId(inspection.getId());
            rework.setQualityInspectionNo(inspection.getInspectionNo());
            rework.setWorkOrderId(wo.getId());
            rework.setWorkOrderNo(wo.getOrderNo());
            rework.setProductId(wo.getProductId());
            rework.setProductName(wo.getProductName());
            rework.setQuantity(failedQty);
            rework.setStatus("PENDING");
            rework.setCreatedAt(LocalDateTime.now());
            rework.setUpdatedAt(LocalDateTime.now());
            
            for (WorkOrderMaterial wom : wo.getMaterials()) {
                materialService.unlockMaterial(wom.getMaterialId(), wom.getLockedQuantity());
            }
            
            WorkOrder reworkWO = createReworkWorkOrder(wo, failedQty, reworkId);
            rework.setReworkWorkOrderId(reworkWO.getId());
            rework.setReworkWorkOrderNo(reworkWO.getOrderNo());
            
            dataStore.getReworkOrders().put(reworkId, rework);
            inspection.setReworkOrderId(reworkId);
        } else if (failedQty > 0) {
            ScrapOrder scrap = new ScrapOrder();
            String scrapId = "SO" + String.format("%06d", dataStore.nextScrapOrderId());
            scrap.setId(scrapId);
            scrap.setOrderNo("SO" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
            scrap.setQualityInspectionId(inspection.getId());
            scrap.setQualityInspectionNo(inspection.getInspectionNo());
            scrap.setWorkOrderId(wo.getId());
            scrap.setWorkOrderNo(wo.getOrderNo());
            scrap.setProductId(wo.getProductId());
            scrap.setProductName(wo.getProductName());
            scrap.setQuantity(failedQty);
            scrap.setReason(remark);
            scrap.setCreatedAt(LocalDateTime.now());
            scrap.setUpdatedAt(LocalDateTime.now());
            dataStore.getScrapOrders().put(scrapId, scrap);
            inspection.setScrapOrderId(scrapId);

            for (WorkOrderMaterial wom : wo.getMaterials()) {
                materialService.unlockMaterial(wom.getMaterialId(), wom.getLockedQuantity());
            }
        }

        return inspection;
    }

    public List<ReworkOrder> getAllReworkOrders() {
        return new ArrayList<>(dataStore.getReworkOrders().values());
    }

    public List<ScrapOrder> getAllScrapOrders() {
        return new ArrayList<>(dataStore.getScrapOrders().values());
    }
    
    public ReworkOrder getReworkOrderById(String id) {
        return dataStore.getReworkOrders().get(id);
    }
    
    private WorkOrder createReworkWorkOrder(WorkOrder originalWO, int quantity, String reworkOrderId) {
        WorkOrder reworkWO = new WorkOrder();
        String id = "WO" + String.format("%06d", dataStore.nextWorkOrderId());
        reworkWO.setId(id);
        reworkWO.setOrderNo("RW" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
        reworkWO.setProductionPlanId(originalWO.getProductionPlanId());
        reworkWO.setProductionPlanNo(originalWO.getProductionPlanNo());
        reworkWO.setProductId(originalWO.getProductId());
        reworkWO.setProductName(originalWO.getProductName());
        reworkWO.setQuantity(quantity);
        reworkWO.setProductionLineId(originalWO.getProductionLineId());
        reworkWO.setProductionLineName(originalWO.getProductionLineName());
        reworkWO.setScheduledStartDate(LocalDateTime.now());
        reworkWO.setExpectedEndDate(LocalDateTime.now().plusHours(8));
        reworkWO.setCreatedAt(LocalDateTime.now());
        reworkWO.setUpdatedAt(LocalDateTime.now());
        
        reworkWO.setIsRework(true);
        reworkWO.setReworkOrderId(reworkOrderId);
        reworkWO.setOriginalWorkOrderId(originalWO.getId());
        
        List<WorkOrderMaterial> materials = new ArrayList<>();
        boolean allMaterialsSufficient = true;
        
        for (WorkOrderMaterial originalMaterial : originalWO.getMaterials()) {
            WorkOrderMaterial wom = new WorkOrderMaterial();
            wom.setMaterialId(originalMaterial.getMaterialId());
            wom.setMaterialName(originalMaterial.getMaterialName());
            wom.setRequiredQuantity(originalMaterial.getRequiredQuantity());
            wom.setLockedQuantity(0);
            
            MaterialInventory material = materialService.getMaterialById(originalMaterial.getMaterialId());
            if (material != null && material.getAvailableStock() >= wom.getRequiredQuantity()) {
                materialService.lockMaterial(originalMaterial.getMaterialId(), wom.getRequiredQuantity());
                wom.setLockedQuantity(wom.getRequiredQuantity());
            } else {
                allMaterialsSufficient = false;
            }
            materials.add(wom);
        }
        
        reworkWO.setMaterials(materials);
        reworkWO.setStatus(allMaterialsSufficient ? "PENDING" : "MATERIAL_SHORTAGE");
        
        dataStore.getWorkOrders().put(id, reworkWO);
        
        return reworkWO;
    }
    
    public ReworkOrder updateReworkOrderStatus(String id, String status) {
        ReworkOrder rework = dataStore.getReworkOrders().get(id);
        if (rework == null) {
            return null;
        }
        rework.setStatus(status);
        rework.setUpdatedAt(LocalDateTime.now());
        return rework;
    }
}
