package com.aicreative.platform.controller;

import com.aicreative.platform.dto.ApiResponse;
import com.aicreative.platform.dto.MonitorOverviewDTO;
import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.AiCallLog;
import com.aicreative.platform.service.MonitorService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {

    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @GetMapping("/overview")
    public ApiResponse<MonitorOverviewDTO> overview(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(required = false) List<String> modelNames,
            @RequestParam(required = false, defaultValue = "all") String status,
            @RequestParam(required = false) String agentId
    ) {
        return ApiResponse.ok(monitorService.getOverview(startTime, endTime, modelNames, status, agentId));
    }

    @GetMapping("/trends/call-count")
    public ApiResponse<List<Map<String, Object>>> callCountTrend(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(required = false) List<String> modelNames,
            @RequestParam(required = false, defaultValue = "all") String status,
            @RequestParam(required = false) String agentId
    ) {
        return ApiResponse.ok(monitorService.getCallCountTrend(startTime, endTime, modelNames, status, agentId));
    }

    @GetMapping("/trends/latency")
    public ApiResponse<List<Map<String, Object>>> latencyTrend(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(required = false) List<String> modelNames,
            @RequestParam(required = false, defaultValue = "all") String status,
            @RequestParam(required = false) String agentId
    ) {
        return ApiResponse.ok(monitorService.getLatencyTrend(startTime, endTime, modelNames, status, agentId));
    }

    @GetMapping("/logs")
    public ApiResponse<PageResult<AiCallLog>> logs(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(required = false) List<String> modelNames,
            @RequestParam(required = false, defaultValue = "all") String status,
            @RequestParam(required = false) String agentId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(monitorService.getLogs(page, pageSize, startTime, endTime, modelNames, status, agentId, keyword));
    }

    @GetMapping("/logs/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(required = false) List<String> modelNames,
            @RequestParam(required = false, defaultValue = "all") String status,
            @RequestParam(required = false) String agentId,
            @RequestParam(required = false) String keyword
    ) {
        PageResult<AiCallLog> page = monitorService.getLogs(1, 5000, startTime, endTime, modelNames, status, agentId, keyword);
        StringBuilder csv = new StringBuilder();
        csv.append("requestId,provider,modelName,agentId,status,latencyMs,startTime,errorCode,errorMessage\n");
        for (AiCallLog l : page.getRecords()) {
            csv.append(safe(l.getRequestId())).append(",")
                    .append(safe(l.getProvider())).append(",")
                    .append(safe(l.getModelName())).append(",")
                    .append(safe(l.getAgentId())).append(",")
                    .append(safe(l.getStatus())).append(",")
                    .append(l.getLatencyMs() == null ? "" : l.getLatencyMs()).append(",")
                    .append(l.getStartTime() == null ? "" : l.getStartTime()).append(",")
                    .append(safe(l.getErrorCode())).append(",")
                    .append(safe(l.getErrorMessage()))
                    .append("\n");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=monitor_logs.csv")
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String safe(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
