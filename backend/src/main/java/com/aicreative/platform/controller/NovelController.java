package com.aicreative.platform.controller;

import com.aicreative.platform.dto.ApiResponse;
import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.Novel;
import com.aicreative.platform.entity.NovelChapter;
import com.aicreative.platform.entity.NovelChapterVersion;
import com.aicreative.platform.entity.NovelOutline;
import com.aicreative.platform.service.NovelService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NovelController {

    private final NovelService novelService;

    public NovelController(NovelService novelService) {
        this.novelService = novelService;
    }

    @GetMapping("/novels")
    public ApiResponse<PageResult<Novel>> listNovels(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok(novelService.listNovels(page, pageSize, keyword, status));
    }

    @PostMapping("/novels")
    public ApiResponse<Novel> createNovel(@RequestBody Novel novel) {
        return ApiResponse.ok(novelService.createNovel(novel));
    }

    @GetMapping("/novels/{id}")
    public ApiResponse<Novel> getNovel(@PathVariable Long id) {
        return ApiResponse.ok(novelService.getNovelById(id));
    }

    @PutMapping("/novels/{id}")
    public ApiResponse<Novel> updateNovel(@PathVariable Long id, @RequestBody Novel novel) {
        return ApiResponse.ok(novelService.updateNovel(id, novel));
    }

    @GetMapping("/novels/{id}/outline")
    public ApiResponse<NovelOutline> getOutline(@PathVariable Long id) {
        return ApiResponse.ok(novelService.getOutline(id));
    }

    @PutMapping("/novels/{id}/outline")
    public ApiResponse<NovelOutline> saveOutline(@PathVariable Long id, @RequestBody NovelOutline outline) {
        return ApiResponse.ok(novelService.saveOutline(id, outline));
    }

    @GetMapping("/novels/{id}/chapters")
    public ApiResponse<List<NovelChapter>> listChapters(@PathVariable Long id) {
        return ApiResponse.ok(novelService.listChapters(id));
    }

    @PostMapping("/novels/{id}/chapters")
    public ApiResponse<NovelChapter> createChapter(@PathVariable Long id, @RequestBody NovelChapter chapter) {
        return ApiResponse.ok(novelService.createChapter(id, chapter));
    }

    @PutMapping("/chapters/{chapterId}")
    public ApiResponse<NovelChapter> updateChapter(@PathVariable Long chapterId, @RequestBody NovelChapter chapter) {
        return ApiResponse.ok(novelService.updateChapter(chapterId, chapter));
    }

    @DeleteMapping("/chapters/{chapterId}")
    public ApiResponse<Boolean> deleteChapter(@PathVariable Long chapterId) {
        novelService.deleteChapter(chapterId);
        return ApiResponse.ok(true);
    }

    @GetMapping("/chapters/{chapterId}/versions")
    public ApiResponse<List<NovelChapterVersion>> listVersions(@PathVariable Long chapterId) {
        return ApiResponse.ok(novelService.listChapterVersions(chapterId));
    }

    @PostMapping("/chapters/{chapterId}/versions/{versionNo}/rollback")
    public ApiResponse<NovelChapter> rollback(@PathVariable Long chapterId, @PathVariable Integer versionNo) {
        return ApiResponse.ok(novelService.rollbackVersion(chapterId, versionNo));
    }
}
