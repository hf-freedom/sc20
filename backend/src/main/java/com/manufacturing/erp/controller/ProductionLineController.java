package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.ProductionLine;
import com.manufacturing.erp.service.ProductionLineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/production-lines")
@CrossOrigin(origins = "http://localhost:3002")
public class ProductionLineController {

    @Autowired
    private ProductionLineService productionLineService;

    @GetMapping
    public List<ProductionLine> getAllLines() {
        return productionLineService.getAllLines();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductionLine> getLineById(@PathVariable String id) {
        ProductionLine line = productionLineService.getLineById(id);
        return line != null ? ResponseEntity.ok(line) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ProductionLine createLine(@RequestBody ProductionLine line) {
        return productionLineService.createLine(line);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductionLine> updateLine(@PathVariable String id, @RequestBody ProductionLine line) {
        ProductionLine updated = productionLineService.updateLine(id, line);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLine(@PathVariable String id) {
        boolean deleted = productionLineService.deleteLine(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
