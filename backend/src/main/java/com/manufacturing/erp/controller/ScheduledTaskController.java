package com.manufacturing.erp.controller;

import com.manufacturing.erp.entity.ScheduleLog;
import com.manufacturing.erp.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin(origins = "http://localhost:3002")
public class ScheduledTaskController {

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @GetMapping("/logs")
    public List<ScheduleLog> getAllLogs() {
        return scheduledTaskService.getAllLogs();
    }

    @PostMapping("/execute-all")
    public List<ScheduleLog> executeAllTasks() {
        return scheduledTaskService.executeAllTasks();
    }

    @PostMapping("/scan-overdue")
    public ScheduleLog scanOverdueWorkOrders() {
        return scheduledTaskService.scanOverdueWorkOrders();
    }

    @PostMapping("/scan-shortage")
    public ScheduleLog scanMaterialShortageWorkOrders() {
        return scheduledTaskService.scanMaterialShortageWorkOrders();
    }

    @PostMapping("/scan-quality")
    public ScheduleLog scanPendingQualityInspections() {
        return scheduledTaskService.scanPendingQualityInspections();
    }
}
