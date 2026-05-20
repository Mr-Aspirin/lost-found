package com.lostfound.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class NotificationCreateRequest {

    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    @NotBlank(message = "通知类型不能为空")
    @Size(max = 64, message = "通知类型长度不能超过 64 个字符")
    private String type;

    @NotBlank(message = "通知标题不能为空")
    @Size(max = 128, message = "通知标题长度不能超过 128 个字符")
    private String title;

    @NotBlank(message = "通知内容不能为空")
    @Size(max = 500, message = "通知内容长度不能超过 500 个字符")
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
