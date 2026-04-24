package com.aicreative.platform.service.impl;

import com.aicreative.platform.dto.PageResult;
import com.aicreative.platform.entity.Novel;
import com.aicreative.platform.entity.NovelChapter;
import com.aicreative.platform.entity.NovelChapterVersion;
import com.aicreative.platform.entity.NovelOutline;
import com.aicreative.platform.mapper.NovelChapterMapper;
import com.aicreative.platform.mapper.NovelChapterVersionMapper;
import com.aicreative.platform.mapper.NovelMapper;
import com.aicreative.platform.mapper.NovelOutlineMapper;
import com.aicreative.platform.service.NovelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NovelServiceImpl implements NovelService {

    private final NovelMapper novelMapper;
    private final NovelChapterMapper chapterMapper;
    private final NovelOutlineMapper outlineMapper;
    private final NovelChapterVersionMapper versionMapper;

    public NovelServiceImpl(NovelMapper novelMapper,
                            NovelChapterMapper chapterMapper,
                            NovelOutlineMapper outlineMapper,
                            NovelChapterVersionMapper versionMapper) {
        this.novelMapper = novelMapper;
        this.chapterMapper = chapterMapper;
        this.outlineMapper = outlineMapper;
        this.versionMapper = versionMapper;
    }

    @Override
    public PageResult<Novel> listNovels(int page, int pageSize, String keyword, String status) {
        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(keyword != null && !keyword.isBlank(), Novel::getTitle, keyword)
                .eq(status != null && !status.isBlank(), Novel::getStatus, status)
                .orderByDesc(Novel::getUpdatedAt);

        Page<Novel> mpPage = novelMapper.selectPage(new Page<>(page, pageSize), wrapper);
        PageResult<Novel> result = new PageResult<>();
        result.setRecords(mpPage.getRecords());
        result.setTotal(mpPage.getTotal());
        result.setPage(page);
        result.setPageSize(pageSize);
        return result;
    }

    @Override
    public Novel getNovelById(Long id) {
        return novelMapper.selectById(id);
    }

    @Override
    public Novel createNovel(Novel novel) {
        novel.setSource(novel.getSource() == null ? "mo_bai" : novel.getSource());
        novel.setStatus(novel.getStatus() == null ? "draft" : novel.getStatus());
        novel.setCreatedAt(LocalDateTime.now());
        novel.setUpdatedAt(LocalDateTime.now());
        novelMapper.insert(novel);
        return novel;
    }

    @Override
    public Novel updateNovel(Long id, Novel novel) {
        novel.setId(id);
        novel.setUpdatedAt(LocalDateTime.now());
        novelMapper.updateById(novel);
        return novelMapper.selectById(id);
    }

    @Override
    public NovelOutline getOutline(Long novelId) {
        LambdaQueryWrapper<NovelOutline> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NovelOutline::getNovelId, novelId).last("LIMIT 1");
        return outlineMapper.selectOne(wrapper);
    }

    @Override
    public NovelOutline saveOutline(Long novelId, NovelOutline outline) {
        NovelOutline db = getOutline(novelId);
        if (db == null) {
            outline.setNovelId(novelId);
            outline.setCreatedAt(LocalDateTime.now());
            outline.setUpdatedAt(LocalDateTime.now());
            outlineMapper.insert(outline);
            return outline;
        }
        outline.setId(db.getId());
        outline.setNovelId(novelId);
        outline.setUpdatedAt(LocalDateTime.now());
        outlineMapper.updateById(outline);
        return outlineMapper.selectById(db.getId());
    }

    @Override
    public List<NovelChapter> listChapters(Long novelId) {
        LambdaQueryWrapper<NovelChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NovelChapter::getNovelId, novelId).orderByAsc(NovelChapter::getChapterNo);
        return chapterMapper.selectList(wrapper);
    }

    @Override
    public NovelChapter createChapter(Long novelId, NovelChapter chapter) {
        chapter.setNovelId(novelId);
        chapter.setWordCount(chapter.getContent() == null ? 0 : chapter.getContent().length());
        chapter.setStatus(chapter.getStatus() == null ? "draft" : chapter.getStatus());
        chapter.setCreatedAt(LocalDateTime.now());
        chapter.setUpdatedAt(LocalDateTime.now());
        chapterMapper.insert(chapter);

        snapshotVersion(chapter, "init");
        return chapter;
    }

    @Override
    public NovelChapter updateChapter(Long chapterId, NovelChapter chapter) {
        chapter.setId(chapterId);
        chapter.setWordCount(chapter.getContent() == null ? 0 : chapter.getContent().length());
        chapter.setUpdatedAt(LocalDateTime.now());
        chapterMapper.updateById(chapter);

        NovelChapter db = chapterMapper.selectById(chapterId);
        snapshotVersion(db, "update");
        return db;
    }

    @Override
    public void deleteChapter(Long chapterId) {
        chapterMapper.deleteById(chapterId);
    }

    @Override
    public List<NovelChapterVersion> listChapterVersions(Long chapterId) {
        LambdaQueryWrapper<NovelChapterVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NovelChapterVersion::getChapterId, chapterId)
                .orderByDesc(NovelChapterVersion::getVersionNo);
        return versionMapper.selectList(wrapper);
    }

    @Override
    public NovelChapter rollbackVersion(Long chapterId, Integer versionNo) {
        LambdaQueryWrapper<NovelChapterVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NovelChapterVersion::getChapterId, chapterId)
                .eq(NovelChapterVersion::getVersionNo, versionNo)
                .last("LIMIT 1");
        NovelChapterVersion version = versionMapper.selectOne(wrapper);
        if (version == null) {
            throw new IllegalArgumentException("Version not found");
        }

        NovelChapter chapter = new NovelChapter();
        chapter.setId(chapterId);
        chapter.setTitle(version.getTitle());
        chapter.setContent(version.getContent());
        chapter.setWordCount(version.getWordCount());
        chapter.setUpdatedAt(LocalDateTime.now());
        chapterMapper.updateById(chapter);

        NovelChapter db = chapterMapper.selectById(chapterId);
        snapshotVersion(db, "rollback");
        return db;
    }

    private void snapshotVersion(NovelChapter chapter, String note) {
        Integer nextVersion = 1;
        LambdaQueryWrapper<NovelChapterVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NovelChapterVersion::getChapterId, chapter.getId())
                .orderByDesc(NovelChapterVersion::getVersionNo)
                .last("LIMIT 1");
        NovelChapterVersion last = versionMapper.selectOne(wrapper);
        if (last != null) nextVersion = last.getVersionNo() + 1;

        NovelChapterVersion version = new NovelChapterVersion();
        version.setChapterId(chapter.getId());
        version.setVersionNo(nextVersion);
        version.setTitle(chapter.getTitle());
        version.setContent(chapter.getContent());
        version.setWordCount(chapter.getWordCount() == null ? 0 : chapter.getWordCount());
        version.setChangeNote(note);
        version.setCreatedAt(LocalDateTime.now());
        versionMapper.insert(version);
    }
}
