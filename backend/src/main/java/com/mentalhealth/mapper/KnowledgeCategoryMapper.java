package com.mentalhealth.mapper;

import com.mentalhealth.entity.KnowledgeCategory;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * KnowledgeCategoryMapper Mapper 接口
 */
@Mapper
public interface KnowledgeCategoryMapper {


    List<KnowledgeCategory> selectAll();

    KnowledgeCategory selectById(Long id);

    int insert(KnowledgeCategory category);

    int update(KnowledgeCategory category);

    int deleteById(Long id);
}
