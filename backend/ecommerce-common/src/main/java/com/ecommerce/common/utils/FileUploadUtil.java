package com.ecommerce.common.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * 文件上传工具类
 * 提供文件上传相关功能
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
public class FileUploadUtil {

    private static final Logger log = LoggerFactory.getLogger(FileUploadUtil.class);
    
    /** 默认上传路径 */
    private static final String DEFAULT_UPLOAD_PATH = "/uploads";
    
    /** 允许的图片文件扩展名 */
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );
    
    /** 允许的文档文件扩展名 */
    private static final List<String> ALLOWED_DOCUMENT_EXTENSIONS = Arrays.asList(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt"
    );
    
    /** 最大文件大小（10MB） */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    
    /**
     * 上传文件
     * 
     * @param file 上传的文件
     * @param uploadPath 上传路径
     * @return 文件访问URL
     */
    public static String uploadFile(MultipartFile file, String uploadPath) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        
        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过10MB");
        }
        
        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename)) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        
        // 获取文件扩展名
        String extension = FileUtil.extName(originalFilename).toLowerCase();
        
        // 生成新文件名
        String newFileName = generateFileName(extension);
        
        // 构建完整的上传路径
        String fullUploadPath = buildUploadPath(uploadPath);
        
        try {
            // 确保上传目录存在
            File uploadDir = new File(fullUploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 保存文件
            File targetFile = new File(uploadDir, newFileName);
            file.transferTo(targetFile);
            
            log.info("文件上传成功：{}", targetFile.getAbsolutePath());
            
            // 返回文件访问URL
            return buildFileUrl(uploadPath, newFileName);
            
        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传图片文件
     * 
     * @param file 上传的图片文件
     * @return 图片访问URL
     */
    public static String uploadImage(MultipartFile file) {
        return uploadImage(file, "/images");
    }
    
    /**
     * 上传图片文件
     * 
     * @param file 上传的图片文件
     * @param uploadPath 上传路径
     * @return 图片访问URL
     */
    public static String uploadImage(MultipartFile file, String uploadPath) {
        // 检查文件类型
        String extension = FileUtil.extName(file.getOriginalFilename()).toLowerCase();
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("不支持的图片格式，支持的格式：" + ALLOWED_IMAGE_EXTENSIONS);
        }
        
        return uploadFile(file, uploadPath);
    }
    
    /**
     * 上传文档文件
     * 
     * @param file 上传的文档文件
     * @return 文档访问URL
     */
    public static String uploadDocument(MultipartFile file) {
        return uploadDocument(file, "/documents");
    }
    
    /**
     * 上传文档文件
     * 
     * @param file 上传的文档文件
     * @param uploadPath 上传路径
     * @return 文档访问URL
     */
    public static String uploadDocument(MultipartFile file, String uploadPath) {
        // 检查文件类型
        String extension = FileUtil.extName(file.getOriginalFilename()).toLowerCase();
        if (!ALLOWED_DOCUMENT_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("不支持的文档格式，支持的格式：" + ALLOWED_DOCUMENT_EXTENSIONS);
        }
        
        return uploadFile(file, uploadPath);
    }
    
    /**
     * 删除文件
     * 
     * @param fileUrl 文件URL
     * @return 是否删除成功
     */
    public static boolean deleteFile(String fileUrl) {
        if (StrUtil.isBlank(fileUrl)) {
            return false;
        }
        
        try {
            // 从URL中提取文件路径
            String filePath = extractFilePathFromUrl(fileUrl);
            File file = new File(filePath);
            
            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                log.info("文件删除{}：{}", deleted ? "成功" : "失败", filePath);
                return deleted;
            }
            
            return false;
            
        } catch (Exception e) {
            log.error("删除文件失败：{}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 生成文件名
     * 
     * @param extension 文件扩展名
     * @return 新文件名
     */
    private static String generateFileName(String extension) {
        String uuid = IdUtil.simpleUUID();
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return date + "_" + uuid + "." + extension;
    }
    
    /**
     * 构建上传路径
     * 
     * @param uploadPath 上传路径
     * @return 完整的上传路径
     */
    private static String buildUploadPath(String uploadPath) {
        if (StrUtil.isBlank(uploadPath)) {
            uploadPath = DEFAULT_UPLOAD_PATH;
        }
        
        // 添加日期子目录
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        
        return System.getProperty("user.dir") + "/uploads" + uploadPath + "/" + dateDir;
    }
    
    /**
     * 构建文件访问URL
     * 
     * @param uploadPath 上传路径
     * @param fileName 文件名
     * @return 文件访问URL
     */
    private static String buildFileUrl(String uploadPath, String fileName) {
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return "/api/files" + uploadPath + "/" + dateDir + "/" + fileName;
    }
    
    /**
     * 从URL中提取文件路径
     * 
     * @param fileUrl 文件URL
     * @return 文件路径
     */
    private static String extractFilePathFromUrl(String fileUrl) {
        // 简单实现，实际项目中可能需要更复杂的逻辑
        String relativePath = fileUrl.replace("/api/files", "");
        return System.getProperty("user.dir") + "/uploads" + relativePath;
    }
    
    /**
     * 检查文件类型是否允许
     * 
     * @param filename 文件名
     * @param allowedExtensions 允许的扩展名列表
     * @return 是否允许
     */
    public static boolean isAllowedFileType(String filename, List<String> allowedExtensions) {
        if (StrUtil.isBlank(filename) || allowedExtensions == null || allowedExtensions.isEmpty()) {
            return false;
        }
        
        String extension = FileUtil.extName(filename).toLowerCase();
        return allowedExtensions.contains(extension);
    }
    
    /**
     * 格式化文件大小
     * 
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小
     */
    public static String formatFileSize(long size) {
        if (size <= 0) {
            return "0 B";
        }
        
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format("%.1f %s", size / Math.pow(1024, digitGroups), 
                new String[]{"B", "KB", "MB", "GB", "TB"}[digitGroups]);
    }
}