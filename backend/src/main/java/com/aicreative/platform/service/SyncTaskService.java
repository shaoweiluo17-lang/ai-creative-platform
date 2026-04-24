package com.aicreative.platform.service;

import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.SyncTask;

public interface SyncTaskService {
    PageResult<SyncTask> list(int page, int pageSize);
    SyncTask trigger(String source, String syncType);
    SyncTask detail(Long id);
}
