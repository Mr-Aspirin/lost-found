package com.lostfound.subscription.dto;

import jakarta.validation.constraints.Size;

public class SubscriptionCreateRequest {

    @Size(max = 128, message = "关键词长度不能超过 128 个字符")
    private String keyword;

    @Size(max = 128, message = "地点长度不能超过 128 个字符")
    private String location;

    @Size(max = 64, message = "分类长度不能超过 64 个字符")
    private String category;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
