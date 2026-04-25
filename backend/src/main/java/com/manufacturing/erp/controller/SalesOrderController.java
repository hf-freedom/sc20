package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.SalesOrder;
import com.manufacturing.erp.service.SalesOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales-orders")
@CrossOrigin(origins = "http://localhost:3002")
public class SalesOrderController {

    @Autowired
    private SalesOrderService salesOrderService;

    @GetMapping
    public List<SalesOrder> getAllOrders() {
        return salesOrderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesOrder> getOrderById(@PathVariable String id) {
        SalesOrder order = salesOrderService.getOrderById(id);
        return order != null ? ResponseEntity.ok(order) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public SalesOrder createOrder(@RequestBody SalesOrder order) {
        return salesOrderService.createOrder(order);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SalesOrder> updateOrder(@PathVariable String id, @RequestBody SalesOrder order) {
        SalesOrder updated = salesOrderService.updateOrder(id, order);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<SalesOrder> confirmOrder(@PathVariable String id) {
        SalesOrder confirmed = salesOrderService.confirmOrder(id);
        return confirmed != null ? ResponseEntity.ok(confirmed) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id) {
        boolean deleted = salesOrderService.deleteOrder(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
