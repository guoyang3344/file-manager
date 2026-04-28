package com.filemanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.filemanager.entity.FileMemo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FileMemoMapper extends BaseMapper<FileMemo> {
}