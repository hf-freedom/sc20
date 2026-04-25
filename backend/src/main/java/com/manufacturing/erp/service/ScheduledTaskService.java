package com.manufacturing.erp.service;

import com.manufacturing.erp.entity.*;
import com.manufacturing.erp.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduledTaskService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private WorkOrderService workOrderService;

    public List<ScheduleLog> executeAllTasks() {
        List<ScheduleLog> logs = new ArrayList<>();
        logs.add(scanOverdueWorkOrders());
        logs.add(scanMaterialShortageWorkOrders());
        logs.add(scanPendingQualityInspections());
        return logs;
    }

    public ScheduleLog scanOverdueWorkOrders() {
        ScheduleLog log = new ScheduleLog();
        String id = "SL" + String.format("%06d", dataStore.nextScheduleLogId());
        log.setId(id);
        log.setTaskName("扫描延期工单");
        log.setExecuteTime(LocalDateTime.now());

        int count = 0;
        LocalDateTime now = LocalDateTime.now();
        for (WorkOrder wo : dataStore.getWorkOrders().values()) {
            if (("PENDING".equals(wo.getStatus()) || "IN_PROGRESS".equals(wo.getStatus()))
                    && wo.getExpectedEndDate() != null
                    && wo.getExpectedEndDate().isBefore(now)) {
                count++;
            }
        }

        log.setStatus("SUCCESS");
        log.setMessage("扫描完成，发现 " + count + " 个延期工单");
        dataStore.getScheduleLogs().put(id, log);
        return log;
    }

    public ScheduleLog scanMaterialShortageWorkOrders() {
        ScheduleLog log = new ScheduleLog();
        String id = "SL" + String.format("%06d", dataStore.nextScheduleLogId());
        log.setId(id);
        log.setTaskName("扫描缺料工单");
        log.setExecuteTime(LocalDateTime.now());

        int count = 0;
        for (WorkOrder wo : dataStore.getWorkOrders().values()) {
            if ("MATERIAL_SHORTAGE".equals(wo.getStatus())) {
                count++;
            }
        }

        log.setStatus("SUCCESS");
        log.setMessage("扫描完成，发现 " + count + " 个缺料工单");
        dataStore.getScheduleLogs().put(id, log);
        return log;
    }

    public ScheduleLog scanPendingQualityInspections() {
        ScheduleLog log = new ScheduleLog();
        String id = "SL" + String.format("%06d", dataStore.nextScheduleLogId());
        log.setId(id);
        log.setTaskName("扫描待质检工单");
        log.setExecuteTime(LocalDateTime.now());

        int count = 0;
        for (QualityInspection qi : dataStore.getQualityInspections().values()) {
            if ("PENDING".equals(qi.getResult())) {
                count++;
            }
        }

        log.setStatus("SUCCESS");
        log.setMessage("扫描完成，发现 " + count + " 个待质检工单");
        dataStore.getScheduleLogs().put(id, log);
        return log;
    }

    public List<ScheduleLog> getAllLogs() {
        return new ArrayList<>(dataStore.getScheduleLogs().values());
    }
}
