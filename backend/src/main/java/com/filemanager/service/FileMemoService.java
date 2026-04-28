package com.filemanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.filemanager.entity.FileMemo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileMemoService extends IService<FileMemo> {
    /**
     * 上传文件
     */
    FileMemo uploadFile(MultipartFile file, Long userId, String description);

    /**
     * 获取用户的文件列表
     */
    List<FileMemo> getUserFiles(Long userId);

    /**
     * 分页获取文件列表（管理员用）
     */
    Page<FileMemo> getFilePage(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 删除文件
     */
    boolean deleteFile(Long id);

    /**
     * 批量删除文件
     */
    boolean deleteFiles(List<Long> ids);
}