package com.filemanager.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.filemanager.entity.FileMemo;
import com.filemanager.mapper.FileMemoMapper;
import com.filemanager.service.FileMemoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FileMemoServiceImpl extends ServiceImpl<FileMemoMapper, FileMemo> implements FileMemoService {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Override
    public FileMemo uploadFile(MultipartFile file, Long userId, String description) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // 获取原始文件名
        String originalName = file.getOriginalFilename();
        // 获取文件扩展名
        String suffix = FileUtil.extName(originalName);
        // 生成新的文件名（UUID）
        String fileName = IdUtil.simpleUUID() + "." + suffix;
        
        // 创建年月日目录
        LocalDateTime now = LocalDateTime.now();
        String datePath = now.getYear() + "/" + String.format("%02d", now.getMonthValue()) + "/" + String.format("%02d", now.getDayOfMonth()) + "/";
        String fullPath = uploadPath + datePath;
        
        // 确保目录存在
        File dir = new File(fullPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            // 保存文件
            File dest = new File(fullPath + fileName);
            file.transferTo(dest);

            // 保存文件信息到数据库
            FileMemo fileMemo = new FileMemo();
            fileMemo.setUserId(userId);
            fileMemo.setFileName(fileName);
            fileMemo.setOriginalName(originalName);
            fileMemo.setFileType(suffix);
            fileMemo.setFileSize(file.getSize());
            fileMemo.setFileUrl("/api/file/download/" + datePath + fileName);
            fileMemo.setDescription(description);
            fileMemo.setCreateTime(now);
            fileMemo.setUpdateTime(now);
            fileMemo.setDeleted(0);

            save(fileMemo);
            return fileMemo;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<FileMemo> getUserFiles(Long userId) {
        return list(new LambdaQueryWrapper<FileMemo>()
                .eq(FileMemo::getUserId, userId)
                .eq(FileMemo::getDeleted, 0)
                .orderByDesc(FileMemo::getCreateTime));
    }

    @Override
    public Page<FileMemo> getFilePage(Integer pageNum, Integer pageSize, String keyword) {
        Page<FileMemo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FileMemo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileMemo::getDeleted, 0);
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(FileMemo::getOriginalName, keyword)
                    .or()
                    .like(FileMemo::getDescription, keyword));
        }
        
        wrapper.orderByDesc(FileMemo::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public boolean deleteFile(Long id) {
        FileMemo fileMemo = getById(id);
        if (fileMemo == null) {
            return false;
        }

        // 逻辑删除
        fileMemo.setDeleted(1);
        fileMemo.setUpdateTime(LocalDateTime.now());
        return updateById(fileMemo);
    }

    @Override
    public boolean deleteFiles(List<Long> ids) {
        for (Long id : ids) {
            if (!deleteFile(id)) {
                return false;
            }
        }
        return true;
    }
}