package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.MaterialInventory;
import com.manufacturing.erp.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@CrossOrigin(origins = "http://localhost:3002")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @GetMapping
    public List<MaterialInventory> getAllMaterials() {
        return materialService.getAllMaterials();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialInventory> getMaterialById(@PathVariable String id) {
        MaterialInventory material = materialService.getMaterialById(id);
        return material != null ? ResponseEntity.ok(material) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public MaterialInventory createMaterial(@RequestBody MaterialInventory material) {
        return materialService.createMaterial(material);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaterialInventory> updateMaterial(@PathVariable String id, @RequestBody MaterialInventory material) {
        MaterialInventory updated = materialService.updateMaterial(id, material);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/add-stock")
    public ResponseEntity<Void> addStock(@PathVariable String id, @RequestParam int quantity) {
        boolean success = materialService.addStock(id, quantity);
        return success ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable String id) {
        boolean deleted = materialService.deleteMaterial(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
