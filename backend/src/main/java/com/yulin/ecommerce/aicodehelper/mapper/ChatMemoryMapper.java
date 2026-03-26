package com.yulin.ecommerce.aicodehelper.mapper;

import com.yulin.ecommerce.aicodehelper.entity.ChatMemory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChatMemoryMapper {

    ChatMemory selectByMemoryId(@Param("memoryId") String memoryId);

    int insert(ChatMemory chatMemory);

    int update(ChatMemory chatMemory);

    int deleteByMemoryId(@Param("memoryId") String memoryId);
}
