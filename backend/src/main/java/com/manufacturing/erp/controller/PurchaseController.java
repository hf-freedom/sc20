package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.PurchaseOrder;
import com.manufacturing.erp.entity.PurchaseSuggestion;
import com.manufacturing.erp.service.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@CrossOrigin(origins = "http://localhost:3002")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    @GetMapping("/suggestions")
    public List<PurchaseSuggestion> getAllSuggestions() {
        return purchaseService.getAllSuggestions();
    }

    @GetMapping("/orders")
    public List<PurchaseOrder> getAllOrders() {
        return purchaseService.getAllOrders();
    }

    @GetMapping("/suggestions/{id}")
    public ResponseEntity<PurchaseSuggestion> getSuggestionById(@PathVariable String id) {
        PurchaseSuggestion suggestion = purchaseService.getSuggestionById(id);
        return suggestion != null ? ResponseEntity.ok(suggestion) : ResponseEntity.notFound().build();
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<PurchaseOrder> getOrderById(@PathVariable String id) {
        PurchaseOrder order = purchaseService.getOrderById(id);
        return order != null ? ResponseEntity.ok(order) : ResponseEntity.notFound().build();
    }

    @PostMapping("/suggestions/{id}/create-order")
    public ResponseEntity<PurchaseOrder> createOrderFromSuggestion(
            @PathVariable String id, 
            @RequestParam(required = false) String supplierName) {
        if (supplierName == null) supplierName = "默认供应商";
        PurchaseOrder order = purchaseService.createOrderFromSuggestion(id, supplierName);
        return order != null ? ResponseEntity.ok(order) : ResponseEntity.notFound().build();
    }

    @PostMapping("/orders/{id}/receive")
    public ResponseEntity<PurchaseOrder> receivePurchase(@PathVariable String id) {
        PurchaseOrder order = purchaseService.receivePurchase(id);
        return order != null ? ResponseEntity.ok(order) : ResponseEntity.notFound().build();
    }
}
