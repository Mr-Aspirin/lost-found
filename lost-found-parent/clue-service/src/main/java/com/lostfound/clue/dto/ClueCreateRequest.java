package com.lostfound.clue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClueCreateRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 128, message = "标题长度不能超过128位")
    private String title;

    @NotBlank(message = "线索类型不能为空")
    @Size(max = 32, message = "线索类型长度不能超过32位")
    private String clueType;

    @NotBlank(message = "分类不能为空")
    @Size(max = 64, message = "分类长度不能超过64位")
    private String category;

    @NotBlank(message = "地点不能为空")
    @Size(max = 128, message = "地点长度不能超过128位")
    private String location;

    @NotBlank(message = "描述不能为空")
    @Size(max = 2000, message = "描述长度不能超过2000位")
    private String description;

    @Size(max = 255, message = "标签长度不能超过255位")
    private String tags;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getClueType() {
        return clueType;
    }

    public void setClueType(String clueType) {
        this.clueType = clueType;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }
}
