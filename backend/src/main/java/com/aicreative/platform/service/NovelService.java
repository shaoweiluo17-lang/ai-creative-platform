package com.aicreative.platform.service;

import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.Novel;
import com.aicreative.platform.entity.NovelChapter;
import com.aicreative.platform.entity.NovelChapterVersion;
import com.aicreative.platform.entity.NovelOutline;

import java.util.List;

public interface NovelService {
    PageResult<Novel> listNovels(int page, int pageSize, String keyword, String status);
    Novel getNovelById(Long id);
    Novel createNovel(Novel novel);
    Novel updateNovel(Long id, Novel novel);

    NovelOutline getOutline(Long novelId);
    NovelOutline saveOutline(Long novelId, NovelOutline outline);

    List<NovelChapter> listChapters(Long novelId);
    NovelChapter createChapter(Long novelId, NovelChapter chapter);
    NovelChapter updateChapter(Long chapterId, NovelChapter chapter);
    void deleteChapter(Long chapterId);

    List<NovelChapterVersion> listChapterVersions(Long chapterId);
    NovelChapter rollbackVersion(Long chapterId, Integer versionNo);
}
