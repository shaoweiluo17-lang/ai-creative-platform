package com.aicreative.platform.service.impl;

import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.SyncTask;
import com.aicreative.platform.mapper.SyncTaskMapper;
import com.aicreative.platform.service.SyncTaskService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SyncTaskServiceImpl implements SyncTaskService {

    private final SyncTaskMapper syncTaskMapper;

    public SyncTaskServiceImpl(SyncTaskMapper syncTaskMapper) {
        this.syncTaskMapper = syncTaskMapper;
    }

    @Override
    public PageResult<SyncTask> list(int page, int pageSize) {
        LambdaQueryWrapper<SyncTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SyncTask::getCreatedAt);
        Page<SyncTask> mp = syncTaskMapper.selectPage(new Page<>(page, pageSize), wrapper);

        PageResult<SyncTask> result = new PageResult<>();
        result.setRecords(mp.getRecords());
        result.setTotal(mp.getTotal());
        result.setPage(page);
        result.setPageSize(pageSize);
        return result;
    }

    @Override
    public SyncTask trigger(String source, String syncType) {
        SyncTask task = new SyncTask();
        task.setSource(source);
        task.setSyncType(syncType == null || syncType.isBlank() ? "incremental" : syncType);
        task.setStatus("success");
        task.setStartedAt(LocalDateTime.now());
        task.setEndedAt(LocalDateTime.now());
        task.setProcessedCount(0);
        task.setSuccessCount(0);
        task.setFailedCount(0);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        syncTaskMapper.insert(task);
        return task;
    }

    @Override
    public SyncTask detail(Long id) {
        return syncTaskMapper.selectById(id);
    }
}
