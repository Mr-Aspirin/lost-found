package com.lostfound.subscription.feign.payload;

public class NotificationCreateFeignRequest {

    private Long userId;
    private String type;
    private String title;
    private String content;
    private Long relatedClueId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getRelatedClueId() {
        return relatedClueId;
    }

    public void setRelatedClueId(Long relatedClueId) {
        this.relatedClueId = relatedClueId;
    }
}
