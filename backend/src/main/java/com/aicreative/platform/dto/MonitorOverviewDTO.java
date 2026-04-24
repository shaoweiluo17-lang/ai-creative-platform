package com.aicreative.platform.dto;

import java.math.BigDecimal;

public class MonitorOverviewDTO {
    private Long totalCalls;
    private Long successCalls;
    private Long failedCalls;
    private BigDecimal successRate;
    private BigDecimal avgLatencyMs;
    private BigDecimal p95LatencyMs;

    public Long getTotalCalls() { return totalCalls; }
    public void setTotalCalls(Long totalCalls) { this.totalCalls = totalCalls; }
    public Long getSuccessCalls() { return successCalls; }
    public void setSuccessCalls(Long successCalls) { this.successCalls = successCalls; }
    public Long getFailedCalls() { return failedCalls; }
    public void setFailedCalls(Long failedCalls) { this.failedCalls = failedCalls; }
    public BigDecimal getSuccessRate() { return successRate; }
    public void setSuccessRate(BigDecimal successRate) { this.successRate = successRate; }
    public BigDecimal getAvgLatencyMs() { return avgLatencyMs; }
    public void setAvgLatencyMs(BigDecimal avgLatencyMs) { this.avgLatencyMs = avgLatencyMs; }
    public BigDecimal getP95LatencyMs() { return p95LatencyMs; }
    public void setP95LatencyMs(BigDecimal p95LatencyMs) { this.p95LatencyMs = p95LatencyMs; }
}
