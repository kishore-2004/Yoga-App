package com.yoga.attendance.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class AttendanceRequest {
    @NotNull(message = "Attendance status is required")
    private Boolean attended;
    
    private String deviceInfo;
}
