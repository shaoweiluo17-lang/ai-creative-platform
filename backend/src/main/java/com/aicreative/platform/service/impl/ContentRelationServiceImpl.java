package com.aicreative.platform.service.impl;

import com.aicreative.platform.entity.ContentRelation;
import com.aicreative.platform.mapper.ContentRelationMapper;
import com.aicreative.platform.service.ContentRelationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContentRelationServiceImpl implements ContentRelationService {

    private final ContentRelationMapper relationMapper;

    public ContentRelationServiceImpl(ContentRelationMapper relationMapper) {
        this.relationMapper = relationMapper;
    }

    @Override
    public List<ContentRelation> listByChapterId(Long chapterId) {
        LambdaQueryWrapper<ContentRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContentRelation::getSourceType, "chapter")
                .eq(ContentRelation::getSourceId, chapterId)
                .orderByAsc(ContentRelation::getSortOrder);
        return relationMapper.selectList(wrapper);
    }

    @Override
    public ContentRelation bind(Long chapterId, ContentRelation relation) {
        relation.setSourceType("chapter");
        relation.setSourceId(chapterId);
        if (relation.getRelationType() == null) relation.setRelationType("reference");
        if (relation.getSortOrder() == null) relation.setSortOrder(0);
        relation.setCreatedAt(LocalDateTime.now());
        relationMapper.insert(relation);
        return relation;
    }

    @Override
    public void unbind(Long relationId) {
        relationMapper.deleteById(relationId);
    }
}
