package com.aicreative.platform.controller;

import com.aicreative.platform.dto.ApiResponse;
import com.aicreative.platform.entity.ContentRelation;
import com.aicreative.platform.service.ContentRelationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ContentRelationController {

    private final ContentRelationService contentRelationService;

    public ContentRelationController(ContentRelationService contentRelationService) {
        this.contentRelationService = contentRelationService;
    }

    @GetMapping("/chapters/{chapterId}/relations")
    public ApiResponse<List<ContentRelation>> list(@PathVariable Long chapterId) {
        return ApiResponse.ok(contentRelationService.listByChapterId(chapterId));
    }

    @PostMapping("/chapters/{chapterId}/relations")
    public ApiResponse<ContentRelation> bind(@PathVariable Long chapterId, @RequestBody ContentRelation relation) {
        return ApiResponse.ok(contentRelationService.bind(chapterId, relation));
    }

    @DeleteMapping("/chapters/{chapterId}/relations/{relationId}")
    public ApiResponse<Boolean> unbind(@PathVariable Long chapterId, @PathVariable Long relationId) {
        contentRelationService.unbind(relationId);
        return ApiResponse.ok(true);
    }
}
