package com.aicreative.platform.controller;

import com.aicreative.platform.dto.ApiResponse;
import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.SyncTask;
import com.aicreative.platform.service.SyncTaskService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sync/tasks")
public class SyncTaskController {

    private final SyncTaskService syncTaskService;

    public SyncTaskController(SyncTaskService syncTaskService) {
        this.syncTaskService = syncTaskService;
    }

    @GetMapping
    public ApiResponse<PageResult<SyncTask>> list(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "20") Integer pageSize) {
        return ApiResponse.ok(syncTaskService.list(page, pageSize));
    }

    @PostMapping("/trigger")
    public ApiResponse<SyncTask> trigger(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(syncTaskService.trigger(body.get("source"), body.get("syncType")));
    }

    @GetMapping("/{id}")
    public ApiResponse<SyncTask> detail(@PathVariable Long id) {
        return ApiResponse.ok(syncTaskService.detail(id));
    }
}
