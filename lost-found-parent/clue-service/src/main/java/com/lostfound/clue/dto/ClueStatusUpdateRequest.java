package com.lostfound.clue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClueStatusUpdateRequest {

    @NotBlank(message = "状态不能为空")
    @Size(max = 32, message = "状态长度不能超过32位")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
