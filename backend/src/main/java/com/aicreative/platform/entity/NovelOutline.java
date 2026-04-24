package com.aicreative.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("novel_outline")
public class NovelOutline {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long novelId;
    private String worldSetting;
    private String characters;
    private String mainPlot;
    private String volumePlan;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getNovelId() { return novelId; }
    public void setNovelId(Long novelId) { this.novelId = novelId; }
    public String getWorldSetting() { return worldSetting; }
    public void setWorldSetting(String worldSetting) { this.worldSetting = worldSetting; }
    public String getCharacters() { return characters; }
    public void setCharacters(String characters) { this.characters = characters; }
    public String getMainPlot() { return mainPlot; }
    public void setMainPlot(String mainPlot) { this.mainPlot = mainPlot; }
    public String getVolumePlan() { return volumePlan; }
    public void setVolumePlan(String volumePlan) { this.volumePlan = volumePlan; }
    public Long getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(Long updatedBy) { this.updatedBy = updatedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
