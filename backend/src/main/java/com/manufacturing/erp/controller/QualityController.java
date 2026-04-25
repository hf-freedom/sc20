package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.QualityInspection;
import com.manufacturing.erp.entity.ReworkOrder;
import com.manufacturing.erp.entity.ScrapOrder;
import com.manufacturing.erp.service.QualityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quality")
@CrossOrigin(origins = "http://localhost:3002")
public class QualityController {

    @Autowired
    private QualityService qualityService;

    @GetMapping("/inspections")
    public List<QualityInspection> getAllInspections() {
        return qualityService.getAllInspections();
    }

    @GetMapping("/reworks")
    public List<ReworkOrder> getAllReworkOrders() {
        return qualityService.getAllReworkOrders();
    }

    @GetMapping("/scraps")
    public List<ScrapOrder> getAllScrapOrders() {
        return qualityService.getAllScrapOrders();
    }

    @GetMapping("/inspections/{id}")
    public ResponseEntity<QualityInspection> getInspectionById(@PathVariable String id) {
        QualityInspection inspection = qualityService.getInspectionById(id);
        return inspection != null ? ResponseEntity.ok(inspection) : ResponseEntity.notFound().build();
    }

    @PostMapping("/inspections/create")
    public ResponseEntity<QualityInspection> createInspection(@RequestParam String workOrderId) {
        QualityInspection inspection = qualityService.createInspection(workOrderId);
        return inspection != null ? ResponseEntity.ok(inspection) : ResponseEntity.notFound().build();
    }

    @PostMapping("/inspections/{id}/pass")
    public ResponseEntity<QualityInspection> passInspection(
            @PathVariable String id,
            @RequestParam int passedQuantity,
            @RequestParam(required = false) String inspector) {
        if (inspector == null) inspector = "系统管理员";
        QualityInspection inspection = qualityService.passInspection(id, passedQuantity, inspector);
        return inspection != null ? ResponseEntity.ok(inspection) : ResponseEntity.notFound().build();
    }

    @PostMapping("/inspections/{id}/fail")
    public ResponseEntity<QualityInspection> failInspection(
            @PathVariable String id,
            @RequestParam int failedQuantity,
            @RequestParam(required = false) String inspector,
            @RequestParam(required = false) String remark,
            @RequestParam(required = false, defaultValue = "true") boolean createRework) {
        if (inspector == null) inspector = "系统管理员";
        if (remark == null) remark = "质检不通过";
        QualityInspection inspection = qualityService.failInspection(id, failedQuantity, inspector, remark, createRework);
        return inspection != null ? ResponseEntity.ok(inspection) : ResponseEntity.notFound().build();
    }
}
