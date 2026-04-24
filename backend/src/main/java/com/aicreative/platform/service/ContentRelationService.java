package com.aicreative.platform.service;

import com.aicreative.platform.entity.ContentRelation;

import java.util.List;

public interface ContentRelationService {
    List<ContentRelation> listByChapterId(Long chapterId);
    ContentRelation bind(Long chapterId, ContentRelation relation);
    void unbind(Long relationId);
}
