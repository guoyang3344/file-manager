package com.filemanager.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.filemanager.common.Result;
import com.filemanager.entity.FileMemo;
import com.filemanager.service.FileMemoService;
import com.filemanager.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileMemoService fileMemoService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<FileMemo> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            HttpServletRequest request) {
        
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            return Result.error(401, "未登录");
        }
        
        // 去掉Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            return Result.error(401, "登录已过期");
        }
        
        Long userId = jwtUtil.getUserId(token);
        FileMemo fileMemo = fileMemoService.uploadFile(file, userId, description);
        
        if (fileMemo == null) {
            return Result.error("文件上传失败");
        }
        
        return Result.success("上传成功", fileMemo);
    }

    /**
     * 获取当前用户的文件列表
     */
    @GetMapping("/list")
    public Result<List<FileMemo>> getUserFiles(HttpServletRequest request) {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            return Result.error(401, "未登录");
        }
        
        // 去掉Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            return Result.error(401, "登录已过期");
        }
        
        Long userId = jwtUtil.getUserId(token);
        List<FileMemo> files = fileMemoService.getUserFiles(userId);
        
        return Result.success(files);
    }

    /**
     * 管理员获取所有文件列表（分页）
     */
    @GetMapping("/page")
    public Result<Page<FileMemo>> getFilePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            return Result.error(401, "未登录");
        }
        
        // 去掉Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            return Result.error(401, "登录已过期");
        }
        
        // 检查是否是管理员
        Integer role = jwtUtil.getRole(token);
        if (role == null || role != 1) {
            return Result.error(403, "无权限");
        }
        
        Page<FileMemo> page = fileMemoService.getFilePage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            return Result.error(401, "未登录");
        }
        
        // 去掉Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            return Result.error(401, "登录已过期");
        }
        
        boolean success = fileMemoService.deleteFile(id);
        if (!success) {
            return Result.error("删除失败");
        }
        
        return Result.success();
    }

    /**
     * 批量删除文件
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids, HttpServletRequest request) {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            return Result.error(401, "未登录");
        }
        
        // 去掉Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            return Result.error(401, "登录已过期");
        }
        
        boolean success = fileMemoService.deleteFiles(ids);
        if (!success) {
            return Result.error("删除失败");
        }
        
        return Result.success();
    }

    /**
     * 下载文件
     */
    @GetMapping("/download/**")
    public void download(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 获取文件路径
        String path = (String) request.getAttribute(
                "org.springframework.web.servlet.HandlerMapping.pathWithinHandlerMapping");
        String filePath = path.replace("/download/", "");
        
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            response.setStatus(401);
            return;
        }
        
        // 去掉Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证token
        if (!jwtUtil.validateToken(token)) {
            response.setStatus(401);
            return;
        }
        
        File file = new File(uploadPath + filePath);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        
        // 设置响应头
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", 
                "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
        response.setContentLengthLong(file.length());
        
        // 写入响应流
        FileUtil.writeToStream(file, response.getOutputStream());
    }
}