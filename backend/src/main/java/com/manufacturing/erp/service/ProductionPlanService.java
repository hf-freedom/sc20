package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.*;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ProductionPlanService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private BomService bomService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private ProductionLineService productionLineService;

    public List<ProductionPlan> getAllPlans() {
        return new ArrayList<>(dataStore.getProductionPlans().values());
    }

    public ProductionPlan getPlanById(String id) {
        return dataStore.getProductionPlans().get(id);
    }

    public List<ProductionPlan> generateProductionPlans(String salesOrderId) {
        SalesOrder salesOrder = dataStore.getSalesOrders().get(salesOrderId);
        if (salesOrder == null || !"CONFIRMED".equals(salesOrder.getStatus())) {
            throw new RuntimeException("销售订单不存在或未确认");
        }

        List<ProductionPlan> plans = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (SalesOrderItem item : salesOrder.getItems()) {
            List<Bom> boms = bomService.getBomsByProductId(item.getProductId());
            if (boms.isEmpty()) {
                throw new RuntimeException("产品 " + item.getProductName() + " 没有配置BOM");
            }

            Map<String, Integer> materialRequirements = new HashMap<>();
            for (Bom bom : boms) {
                int requiredQty = bom.getQuantity() * item.getQuantity();
                materialRequirements.put(bom.getMaterialId(), 
                    materialRequirements.getOrDefault(bom.getMaterialId(), 0) + requiredQty);
            }

            boolean allMaterialsSufficient = true;
            for (Map.Entry<String, Integer> entry : materialRequirements.entrySet()) {
                MaterialInventory material = materialService.getMaterialById(entry.getKey());
                if (material == null) {
                    allMaterialsSufficient = false;
                    purchaseService.createSuggestion(entry.getKey(), entry.getValue(), 0, 0);
                } else {
                    if (material.getAvailableStock() < entry.getValue()) {
                        allMaterialsSufficient = false;
                        int suggestedQty = entry.getValue() - material.getAvailableStock();
                        purchaseService.createSuggestion(entry.getKey(), entry.getValue(), 
                            material.getAvailableStock(), material.getLockedStock());
                    }
                }
            }

            ProductionLine line = productionLineService.findSuitableLine(item.getProductId());
            if (line == null) {
                throw new RuntimeException("没有找到适合生产产品 " + item.getProductName() + " 的生产线");
            }

            int dailyCapacity = line.getDailyCapacity();
            int totalQty = item.getQuantity();
            int remainingQty = totalQty;
            int daysNeeded = (totalQty + dailyCapacity - 1) / dailyCapacity;

            for (int day = 0; day < daysNeeded; day++) {
                int planQty = Math.min(dailyCapacity, remainingQty);
                LocalDate planDate = today.plusDays(day);

                ProductionPlan plan = new ProductionPlan();
                String id = "PP" + String.format("%06d", dataStore.nextProductionPlanId());
                plan.setId(id);
                plan.setPlanNo("PP" + LocalDate.now().toString().replace("-", "") + String.format("%04d", dataStore.nextProductionPlanId()));
                plan.setSalesOrderId(salesOrderId);
                plan.setSalesOrderNo(salesOrder.getOrderNo());
                plan.setProductId(item.getProductId());
                plan.setProductName(item.getProductName());
                plan.setTotalQuantity(totalQty);
                plan.setRemainingQuantity(planQty);
                plan.setPlanDate(planDate);
                plan.setProductionLineId(line.getId());
                plan.setProductionLineName(line.getLineName());
                plan.setStatus(allMaterialsSufficient ? "PENDING" : "MATERIAL_SHORTAGE");
                plan.setCreatedAt(LocalDateTime.now());
                plan.setUpdatedAt(LocalDateTime.now());

                dataStore.getProductionPlans().put(id, plan);
                plans.add(plan);

                workOrderService.createWorkOrderFromPlan(plan, planQty);

                remainingQty -= planQty;
            }
        }

        salesOrder.setStatus("PRODUCTION_PLANNED");
        salesOrder.setUpdatedAt(LocalDateTime.now());

        return plans;
    }

    public ProductionPlan updateStatus(String id, String status) {
        ProductionPlan plan = dataStore.getProductionPlans().get(id);
        if (plan == null) {
            return null;
        }
        plan.setStatus(status);
        plan.setUpdatedAt(LocalDateTime.now());
        return plan;
    }
}
