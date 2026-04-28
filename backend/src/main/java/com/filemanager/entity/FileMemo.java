package com.filemanager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("file_memo")
public class FileMemo {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String fileName;
    
    private String originalName;
    
    private String fileType;
    
    private Long fileSize;
    
    private String fileUrl;
    
    private String description;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer deleted;
}