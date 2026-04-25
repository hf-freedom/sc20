package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.*;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WorkOrderService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private BomService bomService;

    @Autowired
    private MaterialService materialService;

    public List<WorkOrder> getAllWorkOrders() {
        return new ArrayList<>(dataStore.getWorkOrders().values());
    }

    public WorkOrder getWorkOrderById(String id) {
        return dataStore.getWorkOrders().get(id);
    }

    public WorkOrder createWorkOrderFromPlan(ProductionPlan plan, int quantity) {
        List<Bom> boms = bomService.getBomsByProductId(plan.getProductId());
        
        List<WorkOrderMaterial> materials = new ArrayList<>();
        boolean allMaterialsSufficient = true;

        for (Bom bom : boms) {
            WorkOrderMaterial wom = new WorkOrderMaterial();
            wom.setMaterialId(bom.getMaterialId());
            wom.setMaterialName(bom.getMaterialName());
            wom.setRequiredQuantity(bom.getQuantity() * quantity);
            wom.setLockedQuantity(0);
            
            MaterialInventory material = materialService.getMaterialById(bom.getMaterialId());
            if (material != null && material.getAvailableStock() >= wom.getRequiredQuantity()) {
                materialService.lockMaterial(bom.getMaterialId(), wom.getRequiredQuantity());
                wom.setLockedQuantity(wom.getRequiredQuantity());
            } else {
                allMaterialsSufficient = false;
            }
            materials.add(wom);
        }

        WorkOrder workOrder = new WorkOrder();
        String id = "WO" + String.format("%06d", dataStore.nextWorkOrderId());
        workOrder.setId(id);
        workOrder.setOrderNo("WO" + LocalDateTime.now().toString().replace("-", "").replace(":", "").replace("T", "").substring(0, 12));
        workOrder.setProductionPlanId(plan.getId());
        workOrder.setProductionPlanNo(plan.getPlanNo());
        workOrder.setProductId(plan.getProductId());
        workOrder.setProductName(plan.getProductName());
        workOrder.setQuantity(quantity);
        workOrder.setProductionLineId(plan.getProductionLineId());
        workOrder.setProductionLineName(plan.getProductionLineName());
        workOrder.setStatus(allMaterialsSufficient ? "PENDING" : "MATERIAL_SHORTAGE");
        workOrder.setMaterials(materials);
        workOrder.setScheduledStartDate(LocalDateTime.now());
        workOrder.setExpectedEndDate(LocalDateTime.now().plusHours(8));
        workOrder.setCreatedAt(LocalDateTime.now());
        workOrder.setUpdatedAt(LocalDateTime.now());

        dataStore.getWorkOrders().put(id, workOrder);

        if (plan.getWorkOrderIds() == null) {
            plan.setWorkOrderIds(new ArrayList<>());
        }
        plan.getWorkOrderIds().add(id);

        return workOrder;
    }

    public WorkOrder startWorkOrder(String id) {
        WorkOrder wo = dataStore.getWorkOrders().get(id);
        if (wo == null) {
            return null;
        }
        if (!"PENDING".equals(wo.getStatus())) {
            throw new RuntimeException("只有待处理状态的工单才能开始");
        }
        wo.setStatus("IN_PROGRESS");
        wo.setActualStartDate(LocalDateTime.now());
        wo.setUpdatedAt(LocalDateTime.now());
        return wo;
    }

    public WorkOrder pauseWorkOrder(String id) {
        WorkOrder wo = dataStore.getWorkOrders().get(id);
        if (wo == null) {
            return null;
        }
        if (!"IN_PROGRESS".equals(wo.getStatus())) {
            throw new RuntimeException("只有进行中状态的工单才能暂停");
        }
        wo.setStatus("PAUSED");
        wo.setUpdatedAt(LocalDateTime.now());
        return wo;
    }

    public WorkOrder resumeWorkOrder(String id) {
        WorkOrder wo = dataStore.getWorkOrders().get(id);
        if (wo == null) {
            return null;
        }
        if (!"PAUSED".equals(wo.getStatus())) {
            throw new RuntimeException("只有暂停状态的工单才能恢复");
        }
        wo.setStatus("IN_PROGRESS");
        wo.setUpdatedAt(LocalDateTime.now());
        return wo;
    }

    public WorkOrder completeWorkOrder(String id) {
        WorkOrder wo = dataStore.getWorkOrders().get(id);
        if (wo == null) {
            return null;
        }
        if (!"IN_PROGRESS".equals(wo.getStatus())) {
            throw new RuntimeException("只有进行中状态的工单才能完成");
        }
        wo.setStatus("COMPLETED");
        wo.setActualEndDate(LocalDateTime.now());
        wo.setUpdatedAt(LocalDateTime.now());
        return wo;
    }

    public WorkOrder scrapWorkOrder(String id, String reason) {
        WorkOrder wo = dataStore.getWorkOrders().get(id);
        if (wo == null) {
            return null;
        }
        if ("PENDING".equals(wo.getStatus())) {
            for (WorkOrderMaterial wom : wo.getMaterials()) {
                materialService.unlockMaterial(wom.getMaterialId(), wom.getLockedQuantity());
            }
        }
        wo.setStatus("SCRAPPED");
        wo.setUpdatedAt(LocalDateTime.now());
        return wo;
    }
}
