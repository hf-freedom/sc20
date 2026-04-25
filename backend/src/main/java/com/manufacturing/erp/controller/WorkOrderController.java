package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.WorkOrder;
import com.manufacturing.erp.service.WorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-orders")
@CrossOrigin(origins = "http://localhost:3002")
public class WorkOrderController {

    @Autowired
    private WorkOrderService workOrderService;

    @GetMapping
    public List<WorkOrder> getAllWorkOrders() {
        return workOrderService.getAllWorkOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrder> getWorkOrderById(@PathVariable String id) {
        WorkOrder wo = workOrderService.getWorkOrderById(id);
        return wo != null ? ResponseEntity.ok(wo) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<WorkOrder> startWorkOrder(@PathVariable String id) {
        WorkOrder wo = workOrderService.startWorkOrder(id);
        return wo != null ? ResponseEntity.ok(wo) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/pause")
    public ResponseEntity<WorkOrder> pauseWorkOrder(@PathVariable String id) {
        WorkOrder wo = workOrderService.pauseWorkOrder(id);
        return wo != null ? ResponseEntity.ok(wo) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<WorkOrder> resumeWorkOrder(@PathVariable String id) {
        WorkOrder wo = workOrderService.resumeWorkOrder(id);
        return wo != null ? ResponseEntity.ok(wo) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<WorkOrder> completeWorkOrder(@PathVariable String id) {
        WorkOrder wo = workOrderService.completeWorkOrder(id);
        return wo != null ? ResponseEntity.ok(wo) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/scrap")
    public ResponseEntity<WorkOrder> scrapWorkOrder(@PathVariable String id, 
            @RequestParam(required = false) String reason) {
        if (reason == null) reason = "用户申请报废";
        WorkOrder wo = workOrderService.scrapWorkOrder(id, reason);
        return wo != null ? ResponseEntity.ok(wo) : ResponseEntity.notFound().build();
    }
}
