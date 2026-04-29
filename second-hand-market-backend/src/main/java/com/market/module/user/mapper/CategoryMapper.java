package com.market.module.user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface CategoryMapper {
    @Select("SELECT id, name, parent_id as parentId, level, sort_order as sortOrder, icon FROM category WHERE deleted = 0 AND status = 1 ORDER BY parent_id, sort_order")
    List<Map<String, Object>> selectAllCategories();
}
