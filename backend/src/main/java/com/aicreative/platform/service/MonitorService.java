package com.aicreative.platform.service;

import com.aicreative.platform.dto.MonitorOverviewDTO;
import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.AiCallLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface MonitorService {
    MonitorOverviewDTO getOverview(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId);
    List<Map<String, Object>> getCallCountTrend(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId);
    List<Map<String, Object>> getLatencyTrend(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId);
    PageResult<AiCallLog> getLogs(int page, int pageSize, LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId, String keyword);
}
