package com.lostfound.audit.feign.payload;

public class ClueStatusUpdateFeignRequest {

    private String status;

    public ClueStatusUpdateFeignRequest() {
    }

    public ClueStatusUpdateFeignRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
