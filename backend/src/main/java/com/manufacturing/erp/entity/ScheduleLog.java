package com.manufacturing.erp.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScheduleLog {
    private String id;
    private String taskName;
    private String status;
    private String message;
    private LocalDateTime executeTime;
}
