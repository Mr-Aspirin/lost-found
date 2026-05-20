package com.lostfound.audit.dto;

import jakarta.validation.constraints.Size;

public class AuditActionRequest {

    @Size(max = 255, message = "审核备注长度不能超过255位")
    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
