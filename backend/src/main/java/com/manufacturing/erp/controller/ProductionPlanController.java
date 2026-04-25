package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.ProductionPlan;
import com.manufacturing.erp.service.ProductionPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/production-plans")
@CrossOrigin(origins = "http://localhost:3002")
public class ProductionPlanController {

    @Autowired
    private ProductionPlanService productionPlanService;

    @GetMapping
    public List<ProductionPlan> getAllPlans() {
        return productionPlanService.getAllPlans();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductionPlan> getPlanById(@PathVariable String id) {
        ProductionPlan plan = productionPlanService.getPlanById(id);
        return plan != null ? ResponseEntity.ok(plan) : ResponseEntity.notFound().build();
    }

    @PostMapping("/generate")
    public List<ProductionPlan> generatePlans(@RequestParam String salesOrderId) {
        return productionPlanService.generateProductionPlans(salesOrderId);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ProductionPlan> updateStatus(@PathVariable String id, @RequestParam String status) {
        ProductionPlan updated = productionPlanService.updateStatus(id, status);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
}
