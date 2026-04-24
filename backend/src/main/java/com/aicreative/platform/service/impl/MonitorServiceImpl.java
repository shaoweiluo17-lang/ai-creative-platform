package com.aicreative.platform.service.impl;

import com.aicreative.platform.dto.MonitorOverviewDTO;
import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.AiCallAggMinute;
import com.aicreative.platform.entity.AiCallLog;
import com.aicreative.platform.mapper.AiCallAggMinuteMapper;
import com.aicreative.platform.mapper.AiCallLogMapper;
import com.aicreative.platform.service.MonitorService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MonitorServiceImpl implements MonitorService {

    private final AiCallLogMapper aiCallLogMapper;
    private final AiCallAggMinuteMapper aggMinuteMapper;

    public MonitorServiceImpl(AiCallLogMapper aiCallLogMapper, AiCallAggMinuteMapper aggMinuteMapper) {
        this.aiCallLogMapper = aiCallLogMapper;
        this.aggMinuteMapper = aggMinuteMapper;
    }

    @Override
    public MonitorOverviewDTO getOverview(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId) {
        LambdaQueryWrapper<AiCallLog> wrapper = buildWrapper(startTime, endTime, modelNames, status, agentId, null);
        List<AiCallLog> logs = aiCallLogMapper.selectList(wrapper);

        long total = logs.size();
        long success = logs.stream().filter(x -> "success".equalsIgnoreCase(x.getStatus())).count();
        long failed = total - success;
        BigDecimal avg = logs.stream().map(AiCallLog::getLatencyMs).filter(x -> x != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgLatency = total == 0 ? BigDecimal.ZERO : avg.divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        MonitorOverviewDTO dto = new MonitorOverviewDTO();
        dto.setTotalCalls(total);
        dto.setSuccessCalls(success);
        dto.setFailedCalls(failed);
        dto.setAvgLatencyMs(avgLatency);
        dto.setP95LatencyMs(avgLatency); // Phase1 简化，后续可改为真实分位
        dto.setSuccessRate(total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(success * 100.0 / total).setScale(2, RoundingMode.HALF_UP));
        return dto;
    }

    @Override
    public List<Map<String, Object>> getCallCountTrend(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId) {
        LambdaQueryWrapper<AiCallAggMinute> wrapper = aggWrapper(startTime, endTime, modelNames, agentId);
        wrapper.orderByAsc(AiCallAggMinute::getBucketTime);
        List<AiCallAggMinute> rows = aggMinuteMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (AiCallAggMinute row : rows) {
            Map<String, Object> m = new HashMap<>();
            m.put("time", row.getBucketTime());
            int count;
            if ("success".equalsIgnoreCase(status)) count = row.getSuccessCalls() == null ? 0 : row.getSuccessCalls();
            else if ("failed".equalsIgnoreCase(status)) count = row.getFailedCalls() == null ? 0 : row.getFailedCalls();
            else count = row.getTotalCalls() == null ? 0 : row.getTotalCalls();
            m.put("count", count);
            result.add(m);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getLatencyTrend(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId) {
        LambdaQueryWrapper<AiCallAggMinute> wrapper = aggWrapper(startTime, endTime, modelNames, agentId);
        wrapper.orderByAsc(AiCallAggMinute::getBucketTime);
        List<AiCallAggMinute> rows = aggMinuteMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (AiCallAggMinute row : rows) {
            Map<String, Object> m = new HashMap<>();
            m.put("time", row.getBucketTime());
            m.put("avgLatencyMs", row.getAvgLatencyMs());
            m.put("p95LatencyMs", row.getP95LatencyMs());
            result.add(m);
        }
        return result;
    }

    @Override
    public PageResult<AiCallLog> getLogs(int page, int pageSize, LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId, String keyword) {
        LambdaQueryWrapper<AiCallLog> wrapper = buildWrapper(startTime, endTime, modelNames, status, agentId, keyword);
        wrapper.orderByDesc(AiCallLog::getStartTime);

        Page<AiCallLog> mpPage = aiCallLogMapper.selectPage(new Page<>(page, pageSize), wrapper);
        PageResult<AiCallLog> result = new PageResult<>();
        result.setRecords(mpPage.getRecords());
        result.setTotal(mpPage.getTotal());
        result.setPage(page);
        result.setPageSize(pageSize);
        return result;
    }

    private LambdaQueryWrapper<AiCallLog> buildWrapper(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String status, String agentId, String keyword) {
        LambdaQueryWrapper<AiCallLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(startTime != null, AiCallLog::getStartTime, startTime)
                .le(endTime != null, AiCallLog::getStartTime, endTime)
                .in(modelNames != null && !modelNames.isEmpty(), AiCallLog::getModelName, modelNames)
                .eq(status != null && !status.isBlank() && !"all".equalsIgnoreCase(status), AiCallLog::getStatus, status)
                .eq(agentId != null && !agentId.isBlank(), AiCallLog::getAgentId, agentId)
                .and(keyword != null && !keyword.isBlank(), w -> w.like(AiCallLog::getRequestId, keyword).or().like(AiCallLog::getErrorMessage, keyword));
        return wrapper;
    }

    private LambdaQueryWrapper<AiCallAggMinute> aggWrapper(LocalDateTime startTime, LocalDateTime endTime, List<String> modelNames, String agentId) {
        LambdaQueryWrapper<AiCallAggMinute> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(startTime != null, AiCallAggMinute::getBucketTime, startTime)
                .le(endTime != null, AiCallAggMinute::getBucketTime, endTime)
                .in(modelNames != null && !modelNames.isEmpty(), AiCallAggMinute::getModelName, modelNames)
                .eq(agentId != null && !agentId.isBlank(), AiCallAggMinute::getAgentId, agentId);
        return wrapper;
    }
}
