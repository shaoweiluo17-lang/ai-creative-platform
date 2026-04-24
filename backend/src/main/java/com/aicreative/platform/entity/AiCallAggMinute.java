package com.aicreative.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("ai_call_agg_minute")
public class AiCallAggMinute {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDateTime bucketTime;
    private String provider;
    private String modelName;
    private String agentId;
    private Integer totalCalls;
    private Integer successCalls;
    private Integer failedCalls;
    private BigDecimal avgLatencyMs;
    private BigDecimal p95LatencyMs;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getBucketTime() { return bucketTime; }
    public void setBucketTime(LocalDateTime bucketTime) { this.bucketTime = bucketTime; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getAgentId() { return agentId; }
    public void setAgentId(String agentId) { this.agentId = agentId; }
    public Integer getTotalCalls() { return totalCalls; }
    public void setTotalCalls(Integer totalCalls) { this.totalCalls = totalCalls; }
    public Integer getSuccessCalls() { return successCalls; }
    public void setSuccessCalls(Integer successCalls) { this.successCalls = successCalls; }
    public Integer getFailedCalls() { return failedCalls; }
    public void setFailedCalls(Integer failedCalls) { this.failedCalls = failedCalls; }
    public BigDecimal getAvgLatencyMs() { return avgLatencyMs; }
    public void setAvgLatencyMs(BigDecimal avgLatencyMs) { this.avgLatencyMs = avgLatencyMs; }
    public BigDecimal getP95LatencyMs() { return p95LatencyMs; }
    public void setP95LatencyMs(BigDecimal p95LatencyMs) { this.p95LatencyMs = p95LatencyMs; }
}
