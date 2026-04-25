package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.Bom;
import com.manufacturing.erp.service.BomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boms")
@CrossOrigin(origins = "http://localhost:3002")
public class BomController {

    @Autowired
    private BomService bomService;

    @GetMapping
    public List<Bom> getAllBoms() {
        return bomService.getAllBoms();
    }

    @GetMapping("/product/{productId}")
    public List<Bom> getBomsByProductId(@PathVariable String productId) {
        return bomService.getBomsByProductId(productId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bom> getBomById(@PathVariable String id) {
        List<Bom> all = bomService.getAllBoms();
        for (Bom bom : all) {
            if (id.equals(bom.getId())) {
                return ResponseEntity.ok(bom);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public Bom createBom(@RequestBody Bom bom) {
        return bomService.createBom(bom);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bom> updateBom(@PathVariable String id, @RequestBody Bom bom) {
        Bom updated = bomService.updateBom(id, bom);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBom(@PathVariable String id) {
        boolean deleted = bomService.deleteBom(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
