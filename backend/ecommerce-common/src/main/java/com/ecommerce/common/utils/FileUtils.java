package com.ecommerce.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 文件工具类
 * 提供文件操作相关功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class FileUtils {
    
    private static final Logger log = LoggerFactory.getLogger(FileUtils.class);
    
    // ==================== 常量定义 ====================
    
    /** 默认缓冲区大小 */
    private static final int DEFAULT_BUFFER_SIZE = 8192;
    
    /** 文件大小单位 */
    private static final String[] SIZE_UNITS = {"B", "KB", "MB", "GB", "TB", "PB"};
    
    /** 默认字符编码 */
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
    
    /** 临时文件前缀 */
    private static final String TEMP_FILE_PREFIX = "ecommerce_temp_";
    
    /** 临时文件后缀 */
    private static final String TEMP_FILE_SUFFIX = ".tmp";
    
    /** 文件分隔符 */
    private static final String FILE_SEPARATOR = File.separator;
    
    /** 路径分隔符 */
    private static final String PATH_SEPARATOR = File.pathSeparator;
    
    /** 换行符 */
    private static final String LINE_SEPARATOR = System.lineSeparator();
    
    // ==================== 文件类型映射 ====================
    
    /** 文件扩展名与MIME类型映射 */
    private static final Map<String, String> MIME_TYPE_MAP = new ConcurrentHashMap<>();
    
    /** 图片文件扩展名 */
    private static final Set<String> IMAGE_EXTENSIONS = new HashSet<>(Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "ico", "tiff", "tif"
    ));
    
    /** 视频文件扩展名 */
    private static final Set<String> VIDEO_EXTENSIONS = new HashSet<>(Arrays.asList(
        "mp4", "avi", "mov", "wmv", "flv", "mkv", "webm", "m4v", "3gp", "rmvb"
    ));
    
    /** 音频文件扩展名 */
    private static final Set<String> AUDIO_EXTENSIONS = new HashSet<>(Arrays.asList(
        "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a", "ape", "ac3", "dts"
    ));
    
    /** 文档文件扩展名 */
    private static final Set<String> DOCUMENT_EXTENSIONS = new HashSet<>(Arrays.asList(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "odt"
    ));
    
    /** 压缩文件扩展名 */
    private static final Set<String> ARCHIVE_EXTENSIONS = new HashSet<>(Arrays.asList(
        "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "jar", "war", "ear"
    ));
    
    // ==================== 内部类 ====================
    
    /**
     * 文件信息
     */
    public static class FileInfo {
        /** 文件名 */
        private final String name;
        /** 文件路径 */
        private final String path;
        /** 文件大小 */
        private final long size;
        /** 文件扩展名 */
        private final String extension;
        /** MIME类型 */
        private final String mimeType;
        /** 是否为目录 */
        private final boolean directory;
        /** 创建时间 */
        private final LocalDateTime createTime;
        /** 修改时间 */
        private final LocalDateTime modifyTime;
        /** 文件哈希值 */
        private String hash;
        
        public FileInfo(String name, String path, long size, String extension, 
                       String mimeType, boolean directory, LocalDateTime createTime, 
                       LocalDateTime modifyTime) {
            this.name = name;
            this.path = path;
            this.size = size;
            this.extension = extension;
            this.mimeType = mimeType;
            this.directory = directory;
            this.createTime = createTime;
            this.modifyTime = modifyTime;
        }
        
        // getter和setter方法
        public String getName() { return name; }
        public String getPath() { return path; }
        public long getSize() { return size; }
        public String getExtension() { return extension; }
        public String getMimeType() { return mimeType; }
        public boolean isDirectory() { return directory; }
        public LocalDateTime getCreateTime() { return createTime; }
        public LocalDateTime getModifyTime() { return modifyTime; }
        public String getHash() { return hash; }
        public void setHash(String hash) { this.hash = hash; }
        
        /**
         * 获取格式化的文件大小
         * 
         * @return 格式化的文件大小
         */
        public String getFormattedSize() {
            return formatFileSize(size);
        }
    }
    
    /**
     * 文件操作结果
     */
    public static class FileResult {
        /** 是否成功 */
        private final boolean success;
        /** 结果消息 */
        private final String message;
        /** 文件信息 */
        private final FileInfo fileInfo;
        /** 异常信息 */
        private final Exception exception;
        
        public FileResult(boolean success, String message, FileInfo fileInfo, Exception exception) {
            this.success = success;
            this.message = message;
            this.fileInfo = fileInfo;
            this.exception = exception;
        }
        
        public static FileResult success(String message, FileInfo fileInfo) {
            return new FileResult(true, message, fileInfo, null);
        }
        
        public static FileResult failure(String message, Exception exception) {
            return new FileResult(false, message, null, exception);
        }
        
        // getter方法
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public FileInfo getFileInfo() { return fileInfo; }
        public Exception getException() { return exception; }
    }
    
    /**
     * 文件搜索条件
     */
    public static class SearchCriteria {
        /** 文件名模式 */
        private String namePattern;
        /** 文件扩展名 */
        private Set<String> extensions;
        /** 最小文件大小 */
        private Long minSize;
        /** 最大文件大小 */
        private Long maxSize;
        /** 创建时间范围 */
        private LocalDateTime createTimeStart;
        private LocalDateTime createTimeEnd;
        /** 修改时间范围 */
        private LocalDateTime modifyTimeStart;
        private LocalDateTime modifyTimeEnd;
        /** 是否包含子目录 */
        private boolean includeSubdirectories = true;
        /** 是否包含隐藏文件 */
        private boolean includeHidden = false;
        
        // getter和setter方法
        public String getNamePattern() { return namePattern; }
        public void setNamePattern(String namePattern) { this.namePattern = namePattern; }
        public Set<String> getExtensions() { return extensions; }
        public void setExtensions(Set<String> extensions) { this.extensions = extensions; }
        public Long getMinSize() { return minSize; }
        public void setMinSize(Long minSize) { this.minSize = minSize; }
        public Long getMaxSize() { return maxSize; }
        public void setMaxSize(Long maxSize) { this.maxSize = maxSize; }
        public LocalDateTime getCreateTimeStart() { return createTimeStart; }
        public void setCreateTimeStart(LocalDateTime createTimeStart) { this.createTimeStart = createTimeStart; }
        public LocalDateTime getCreateTimeEnd() { return createTimeEnd; }
        public void setCreateTimeEnd(LocalDateTime createTimeEnd) { this.createTimeEnd = createTimeEnd; }
        public LocalDateTime getModifyTimeStart() { return modifyTimeStart; }
        public void setModifyTimeStart(LocalDateTime modifyTimeStart) { this.modifyTimeStart = modifyTimeStart; }
        public LocalDateTime getModifyTimeEnd() { return modifyTimeEnd; }
        public void setModifyTimeEnd(LocalDateTime modifyTimeEnd) { this.modifyTimeEnd = modifyTimeEnd; }
        public boolean isIncludeSubdirectories() { return includeSubdirectories; }
        public void setIncludeSubdirectories(boolean includeSubdirectories) { this.includeSubdirectories = includeSubdirectories; }
        public boolean isIncludeHidden() { return includeHidden; }
        public void setIncludeHidden(boolean includeHidden) { this.includeHidden = includeHidden; }
    }
    
    // ==================== 基础文件操作 ====================
    
    /**
     * 检查文件是否存在
     * 
     * @param filePath 文件路径
     * @return 是否存在
     */
    public static boolean exists(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        return Files.exists(Paths.get(filePath));
    }
    
    /**
     * 检查是否为文件
     * 
     * @param filePath 文件路径
     * @return 是否为文件
     */
    public static boolean isFile(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        return Files.isRegularFile(Paths.get(filePath));
    }
    
    /**
     * 检查是否为目录
     * 
     * @param filePath 文件路径
     * @return 是否为目录
     */
    public static boolean isDirectory(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        return Files.isDirectory(Paths.get(filePath));
    }
    
    /**
     * 检查文件是否可读
     * 
     * @param filePath 文件路径
     * @return 是否可读
     */
    public static boolean isReadable(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        return Files.isReadable(Paths.get(filePath));
    }
    
    /**
     * 检查文件是否可写
     * 
     * @param filePath 文件路径
     * @return 是否可写
     */
    public static boolean isWritable(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        return Files.isWritable(Paths.get(filePath));
    }
    
    /**
     * 检查文件是否可执行
     * 
     * @param filePath 文件路径
     * @return 是否可执行
     */
    public static boolean isExecutable(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        return Files.isExecutable(Paths.get(filePath));
    }
    
    /**
     * 获取文件大小
     * 
     * @param filePath 文件路径
     * @return 文件大小（字节）
     */
    public static long getFileSize(String filePath) {
        if (!isFile(filePath)) {
            return -1;
        }
        
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            log.error("获取文件大小失败: {}", e.getMessage(), e);
            return -1;
        }
    }
    
    /**
     * 获取目录大小
     * 
     * @param dirPath 目录路径
     * @return 目录大小（字节）
     */
    public static long getDirectorySize(String dirPath) {
        if (!isDirectory(dirPath)) {
            return -1;
        }
        
        try {
            return Files.walk(Paths.get(dirPath))
                    .filter(Files::isRegularFile)
                    .mapToLong(path -> {
                        try {
                            return Files.size(path);
                        } catch (IOException e) {
                            return 0;
                        }
                    })
                    .sum();
        } catch (IOException e) {
            log.error("获取目录大小失败: {}", e.getMessage(), e);
            return -1;
        }
    }
    
    /**
     * 格式化文件大小
     * 
     * @param size 文件大小（字节）
     * @return 格式化的文件大小
     */
    public static String formatFileSize(long size) {
        if (size < 0) {
            return "未知";
        }
        
        if (size == 0) {
            return "0 B";
        }
        
        int unitIndex = (int) (Math.log(size) / Math.log(1024));
        if (unitIndex >= SIZE_UNITS.length) {
            unitIndex = SIZE_UNITS.length - 1;
        }
        
        double value = size / Math.pow(1024, unitIndex);
        DecimalFormat df = new DecimalFormat("#.##");
        
        return df.format(value) + " " + SIZE_UNITS[unitIndex];
    }
    
    /**
     * 解析文件大小
     * 
     * @param sizeStr 文件大小字符串（如："1.5 MB"）
     * @return 文件大小（字节）
     */
    public static long parseFileSize(String sizeStr) {
        if (StringUtils.isEmpty(sizeStr)) {
            return -1;
        }
        
        try {
            sizeStr = sizeStr.trim().toUpperCase();
            
            for (int i = SIZE_UNITS.length - 1; i >= 0; i--) {
                String unit = SIZE_UNITS[i];
                if (sizeStr.endsWith(unit)) {
                    String numberStr = sizeStr.substring(0, sizeStr.length() - unit.length()).trim();
                    double number = Double.parseDouble(numberStr);
                    return (long) (number * Math.pow(1024, i));
                }
            }
            
            // 如果没有单位，默认为字节
            return Long.parseLong(sizeStr);
        } catch (Exception e) {
            log.error("解析文件大小失败: {}", e.getMessage(), e);
            return -1;
        }
    }
    
    // ==================== 文件路径操作 ====================
    
    /**
     * 获取文件名（包含扩展名）
     * 
     * @param filePath 文件路径
     * @return 文件名
     */
    public static String getFileName(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return "";
        }
        
        Path path = Paths.get(filePath);
        Path fileName = path.getFileName();
        return fileName != null ? fileName.toString() : "";
    }
    
    /**
     * 获取文件名（不包含扩展名）
     * 
     * @param filePath 文件路径
     * @return 文件名
     */
    public static String getFileNameWithoutExtension(String filePath) {
        String fileName = getFileName(filePath);
        if (StringUtils.isEmpty(fileName)) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(0, lastDotIndex);
        }
        
        return fileName;
    }
    
    /**
     * 获取文件扩展名
     * 
     * @param filePath 文件路径
     * @return 文件扩展名（小写，不包含点）
     */
    public static String getFileExtension(String filePath) {
        String fileName = getFileName(filePath);
        if (StringUtils.isEmpty(fileName)) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toLowerCase();
        }
        
        return "";
    }
    
    /**
     * 获取父目录路径
     * 
     * @param filePath 文件路径
     * @return 父目录路径
     */
    public static String getParentPath(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return "";
        }
        
        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        return parent != null ? parent.toString() : "";
    }
    
    /**
     * 获取绝对路径
     * 
     * @param filePath 文件路径
     * @return 绝对路径
     */
    public static String getAbsolutePath(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return "";
        }
        
        try {
            return Paths.get(filePath).toAbsolutePath().toString();
        } catch (Exception e) {
            log.error("获取绝对路径失败: {}", e.getMessage(), e);
            return filePath;
        }
    }
    
    /**
     * 规范化路径
     * 
     * @param filePath 文件路径
     * @return 规范化的路径
     */
    public static String normalizePath(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return "";
        }
        
        try {
            return Paths.get(filePath).normalize().toString();
        } catch (Exception e) {
            log.error("规范化路径失败: {}", e.getMessage(), e);
            return filePath;
        }
    }
    
    /**
     * 连接路径
     * 
     * @param basePath 基础路径
     * @param paths    要连接的路径
     * @return 连接后的路径
     */
    public static String joinPath(String basePath, String... paths) {
        if (StringUtils.isEmpty(basePath)) {
            return "";
        }
        
        try {
            Path path = Paths.get(basePath);
            for (String p : paths) {
                if (StringUtils.isNotEmpty(p)) {
                    path = path.resolve(p);
                }
            }
            return path.toString();
        } catch (Exception e) {
            log.error("连接路径失败: {}", e.getMessage(), e);
            return basePath;
        }
    }
    
    /**
     * 获取相对路径
     * 
     * @param basePath   基础路径
     * @param targetPath 目标路径
     * @return 相对路径
     */
    public static String getRelativePath(String basePath, String targetPath) {
        if (StringUtils.isEmpty(basePath) || StringUtils.isEmpty(targetPath)) {
            return "";
        }
        
        try {
            Path base = Paths.get(basePath);
            Path target = Paths.get(targetPath);
            return base.relativize(target).toString();
        } catch (Exception e) {
            log.error("获取相对路径失败: {}", e.getMessage(), e);
            return targetPath;
        }
    }
    
    // ==================== 文件类型判断 ====================
    
    /**
     * 判断是否为图片文件
     * 
     * @param filePath 文件路径
     * @return 是否为图片文件
     */
    public static boolean isImageFile(String filePath) {
        String extension = getFileExtension(filePath);
        return IMAGE_EXTENSIONS.contains(extension);
    }
    
    /**
     * 判断是否为视频文件
     * 
     * @param filePath 文件路径
     * @return 是否为视频文件
     */
    public static boolean isVideoFile(String filePath) {
        String extension = getFileExtension(filePath);
        return VIDEO_EXTENSIONS.contains(extension);
    }
    
    /**
     * 判断是否为音频文件
     * 
     * @param filePath 文件路径
     * @return 是否为音频文件
     */
    public static boolean isAudioFile(String filePath) {
        String extension = getFileExtension(filePath);
        return AUDIO_EXTENSIONS.contains(extension);
    }
    
    /**
     * 判断是否为文档文件
     * 
     * @param filePath 文件路径
     * @return 是否为文档文件
     */
    public static boolean isDocumentFile(String filePath) {
        String extension = getFileExtension(filePath);
        return DOCUMENT_EXTENSIONS.contains(extension);
    }
    
    /**
     * 判断是否为压缩文件
     * 
     * @param filePath 文件路径
     * @return 是否为压缩文件
     */
    public static boolean isArchiveFile(String filePath) {
        String extension = getFileExtension(filePath);
        return ARCHIVE_EXTENSIONS.contains(extension);
    }
    
    /**
     * 获取MIME类型
     * 
     * @param filePath 文件路径
     * @return MIME类型
     */
    public static String getMimeType(String filePath) {
        String extension = getFileExtension(filePath);
        if (StringUtils.isEmpty(extension)) {
            return "application/octet-stream";
        }
        
        return MIME_TYPE_MAP.getOrDefault(extension, "application/octet-stream");
    }
    
    // ==================== 文件创建和删除 ====================
    
    /**
     * 创建文件
     * 
     * @param filePath 文件路径
     * @return 操作结果
     */
    public static FileResult createFile(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return FileResult.failure("文件路径不能为空", null);
        }
        
        try {
            Path path = Paths.get(filePath);
            
            // 创建父目录
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            
            // 创建文件
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
            
            FileInfo fileInfo = getFileInfo(filePath);
            return FileResult.success("文件创建成功", fileInfo);
        } catch (Exception e) {
            log.error("创建文件失败: {}", e.getMessage(), e);
            return FileResult.failure("创建文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 创建目录
     * 
     * @param dirPath 目录路径
     * @return 操作结果
     */
    public static FileResult createDirectory(String dirPath) {
        if (StringUtils.isEmpty(dirPath)) {
            return FileResult.failure("目录路径不能为空", null);
        }
        
        try {
            Path path = Paths.get(dirPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            
            FileInfo fileInfo = getFileInfo(dirPath);
            return FileResult.success("目录创建成功", fileInfo);
        } catch (Exception e) {
            log.error("创建目录失败: {}", e.getMessage(), e);
            return FileResult.failure("创建目录失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 删除文件或目录
     * 
     * @param filePath 文件路径
     * @return 操作结果
     */
    public static FileResult delete(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return FileResult.failure("文件路径不能为空", null);
        }
        
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                return FileResult.failure("文件不存在", null);
            }
            
            if (Files.isDirectory(path)) {
                // 递归删除目录
                Files.walk(path)
                        .sorted(Comparator.reverseOrder())
                        .map(Path::toFile)
                        .forEach(File::delete);
            } else {
                Files.delete(path);
            }
            
            return FileResult.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除文件失败: {}", e.getMessage(), e);
            return FileResult.failure("删除文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 创建临时文件
     * 
     * @return 临时文件路径
     */
    public static String createTempFile() {
        return createTempFile(TEMP_FILE_PREFIX, TEMP_FILE_SUFFIX);
    }
    
    /**
     * 创建临时文件
     * 
     * @param prefix 文件名前缀
     * @param suffix 文件名后缀
     * @return 临时文件路径
     */
    public static String createTempFile(String prefix, String suffix) {
        try {
            Path tempFile = Files.createTempFile(prefix, suffix);
            return tempFile.toString();
        } catch (IOException e) {
            log.error("创建临时文件失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 创建临时目录
     * 
     * @return 临时目录路径
     */
    public static String createTempDirectory() {
        return createTempDirectory(TEMP_FILE_PREFIX);
    }
    
    /**
     * 创建临时目录
     * 
     * @param prefix 目录名前缀
     * @return 临时目录路径
     */
    public static String createTempDirectory(String prefix) {
        try {
            Path tempDir = Files.createTempDirectory(prefix);
            return tempDir.toString();
        } catch (IOException e) {
            log.error("创建临时目录失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    // ==================== 文件复制和移动 ====================
    
    /**
     * 复制文件
     * 
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @return 操作结果
     */
    public static FileResult copyFile(String sourcePath, String targetPath) {
        return copyFile(sourcePath, targetPath, false);
    }
    
    /**
     * 复制文件
     * 
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @param overwrite  是否覆盖
     * @return 操作结果
     */
    public static FileResult copyFile(String sourcePath, String targetPath, boolean overwrite) {
        if (StringUtils.isEmpty(sourcePath) || StringUtils.isEmpty(targetPath)) {
            return FileResult.failure("文件路径不能为空", null);
        }
        
        try {
            Path source = Paths.get(sourcePath);
            Path target = Paths.get(targetPath);
            
            if (!Files.exists(source)) {
                return FileResult.failure("源文件不存在", null);
            }
            
            // 创建目标目录
            Path targetParent = target.getParent();
            if (targetParent != null && !Files.exists(targetParent)) {
                Files.createDirectories(targetParent);
            }
            
            // 复制文件
            if (overwrite) {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.copy(source, target);
            }
            
            FileInfo fileInfo = getFileInfo(targetPath);
            return FileResult.success("文件复制成功", fileInfo);
        } catch (Exception e) {
            log.error("复制文件失败: {}", e.getMessage(), e);
            return FileResult.failure("复制文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 移动文件
     * 
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @return 操作结果
     */
    public static FileResult moveFile(String sourcePath, String targetPath) {
        return moveFile(sourcePath, targetPath, false);
    }
    
    /**
     * 移动文件
     * 
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @param overwrite  是否覆盖
     * @return 操作结果
     */
    public static FileResult moveFile(String sourcePath, String targetPath, boolean overwrite) {
        if (StringUtils.isEmpty(sourcePath) || StringUtils.isEmpty(targetPath)) {
            return FileResult.failure("文件路径不能为空", null);
        }
        
        try {
            Path source = Paths.get(sourcePath);
            Path target = Paths.get(targetPath);
            
            if (!Files.exists(source)) {
                return FileResult.failure("源文件不存在", null);
            }
            
            // 创建目标目录
            Path targetParent = target.getParent();
            if (targetParent != null && !Files.exists(targetParent)) {
                Files.createDirectories(targetParent);
            }
            
            // 移动文件
            if (overwrite) {
                Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.move(source, target);
            }
            
            FileInfo fileInfo = getFileInfo(targetPath);
            return FileResult.success("文件移动成功", fileInfo);
        } catch (Exception e) {
            log.error("移动文件失败: {}", e.getMessage(), e);
            return FileResult.failure("移动文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 重命名文件
     * 
     * @param filePath 文件路径
     * @param newName  新文件名
     * @return 操作结果
     */
    public static FileResult renameFile(String filePath, String newName) {
        if (StringUtils.isEmpty(filePath) || StringUtils.isEmpty(newName)) {
            return FileResult.failure("文件路径和新文件名不能为空", null);
        }
        
        String parentPath = getParentPath(filePath);
        String newPath = joinPath(parentPath, newName);
        
        return moveFile(filePath, newPath);
    }
    
    // ==================== 文件读写操作 ====================
    
    /**
     * 读取文件内容（字符串）
     * 
     * @param filePath 文件路径
     * @return 文件内容
     */
    public static String readFileToString(String filePath) {
        return readFileToString(filePath, DEFAULT_CHARSET);
    }
    
    /**
     * 读取文件内容（字符串）
     * 
     * @param filePath 文件路径
     * @param charset  字符编码
     * @return 文件内容
     */
    public static String readFileToString(String filePath, Charset charset) {
        if (!isFile(filePath)) {
            return null;
        }
        
        try {
            return Files.readString(Paths.get(filePath), charset);
        } catch (IOException e) {
            log.error("读取文件失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 读取文件内容（行列表）
     * 
     * @param filePath 文件路径
     * @return 文件行列表
     */
    public static List<String> readFileToLines(String filePath) {
        return readFileToLines(filePath, DEFAULT_CHARSET);
    }
    
    /**
     * 读取文件内容（行列表）
     * 
     * @param filePath 文件路径
     * @param charset  字符编码
     * @return 文件行列表
     */
    public static List<String> readFileToLines(String filePath, Charset charset) {
        if (!isFile(filePath)) {
            return Collections.emptyList();
        }
        
        try {
            return Files.readAllLines(Paths.get(filePath), charset);
        } catch (IOException e) {
            log.error("读取文件失败: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * 读取文件内容（字节数组）
     * 
     * @param filePath 文件路径
     * @return 文件字节数组
     */
    public static byte[] readFileToBytes(String filePath) {
        if (!isFile(filePath)) {
            return null;
        }
        
        try {
            return Files.readAllBytes(Paths.get(filePath));
        } catch (IOException e) {
            log.error("读取文件失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 写入文件内容（字符串）
     * 
     * @param filePath 文件路径
     * @param content  文件内容
     * @return 操作结果
     */
    public static FileResult writeStringToFile(String filePath, String content) {
        return writeStringToFile(filePath, content, DEFAULT_CHARSET, false);
    }
    
    /**
     * 写入文件内容（字符串）
     * 
     * @param filePath 文件路径
     * @param content  文件内容
     * @param append   是否追加
     * @return 操作结果
     */
    public static FileResult writeStringToFile(String filePath, String content, boolean append) {
        return writeStringToFile(filePath, content, DEFAULT_CHARSET, append);
    }
    
    /**
     * 写入文件内容（字符串）
     * 
     * @param filePath 文件路径
     * @param content  文件内容
     * @param charset  字符编码
     * @param append   是否追加
     * @return 操作结果
     */
    public static FileResult writeStringToFile(String filePath, String content, Charset charset, boolean append) {
        if (StringUtils.isEmpty(filePath)) {
            return FileResult.failure("文件路径不能为空", null);
        }
        
        if (content == null) {
            content = "";
        }
        
        try {
            Path path = Paths.get(filePath);
            
            // 创建父目录
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            
            // 写入文件
            if (append) {
                Files.writeString(path, content, charset, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } else {
                Files.writeString(path, content, charset, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
            
            FileInfo fileInfo = getFileInfo(filePath);
            return FileResult.success("文件写入成功", fileInfo);
        } catch (Exception e) {
            log.error("写入文件失败: {}", e.getMessage(), e);
            return FileResult.failure("写入文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 写入文件内容（行列表）
     * 
     * @param filePath 文件路径
     * @param lines    文件行列表
     * @return 操作结果
     */
    public static FileResult writeLinesToFile(String filePath, List<String> lines) {
        return writeLinesToFile(filePath, lines, DEFAULT_CHARSET, false);
    }
    
    /**
     * 写入文件内容（行列表）
     * 
     * @param filePath 文件路径
     * @param lines    文件行列表
     * @param append   是否追加
     * @return 操作结果
     */
    public static FileResult writeLinesToFile(String filePath, List<String> lines, boolean append) {
        return writeLinesToFile(filePath, lines, DEFAULT_CHARSET, append);
    }
    
    /**
     * 写入文件内容（行列表）
     * 
     * @param filePath 文件路径
     * @param lines    文件行列表
     * @param charset  字符编码
     * @param append   是否追加
     * @return 操作结果
     */
    public static FileResult writeLinesToFile(String filePath, List<String> lines, Charset charset, boolean append) {
        if (StringUtils.isEmpty(filePath)) {
            return FileResult.failure("文件路径不能为空", null);
        }
        
        if (lines == null) {
            lines = Collections.emptyList();
        }
        
        try {
            Path path = Paths.get(filePath);
            
            // 创建父目录
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            
            // 写入文件
            if (append) {
                Files.write(path, lines, charset, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } else {
                Files.write(path, lines, charset, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
            
            FileInfo fileInfo = getFileInfo(filePath);
            return FileResult.success("文件写入成功", fileInfo);
        } catch (Exception e) {
            log.error("写入文件失败: {}", e.getMessage(), e);
            return FileResult.failure("写入文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 写入文件内容（字节数组）
     * 
     * @param filePath 文件路径
     * @param bytes    文件字节数组
     * @return 操作结果
     */
    public static FileResult writeBytesToFile(String filePath, byte[] bytes) {
        return writeBytesToFile(filePath, bytes, false);
    }
    
    /**
     * 写入文件内容（字节数组）
     * 
     * @param filePath 文件路径
     * @param bytes    文件字节数组
     * @param append   是否追加
     * @return 操作结果
     */
    public static FileResult writeBytesToFile(String filePath, byte[] bytes, boolean append) {
        if (StringUtils.isEmpty(filePath)) {
            return FileResult.failure("文件路径不能为空", null);
        }
        
        if (bytes == null) {
            bytes = new byte[0];
        }
        
        try {
            Path path = Paths.get(filePath);
            
            // 创建父目录
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            
            // 写入文件
            if (append) {
                Files.write(path, bytes, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } else {
                Files.write(path, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
            
            FileInfo fileInfo = getFileInfo(filePath);
            return FileResult.success("文件写入成功", fileInfo);
        } catch (Exception e) {
            log.error("写入文件失败: {}", e.getMessage(), e);
            return FileResult.failure("写入文件失败: " + e.getMessage(), e);
        }
    }
    
    // ==================== 文件信息获取 ====================
    
    /**
     * 获取文件信息
     * 
     * @param filePath 文件路径
     * @return 文件信息
     */
    public static FileInfo getFileInfo(String filePath) {
        if (!exists(filePath)) {
            return null;
        }
        
        try {
            Path path = Paths.get(filePath);
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            
            String name = getFileName(filePath);
            String absolutePath = getAbsolutePath(filePath);
            long size = attrs.size();
            String extension = getFileExtension(filePath);
            String mimeType = getMimeType(filePath);
            boolean directory = attrs.isDirectory();
            
            LocalDateTime createTime = DateTimeUtils.timestampToLocalDateTime(attrs.creationTime().toMillis());
            LocalDateTime modifyTime = DateTimeUtils.timestampToLocalDateTime(attrs.lastModifiedTime().toMillis());
            
            return new FileInfo(name, absolutePath, size, extension, mimeType, directory, createTime, modifyTime);
        } catch (Exception e) {
            log.error("获取文件信息失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 列出目录内容
     * 
     * @param dirPath 目录路径
     * @return 文件信息列表
     */
    public static List<FileInfo> listDirectory(String dirPath) {
        return listDirectory(dirPath, false);
    }
    
    /**
     * 列出目录内容
     * 
     * @param dirPath            目录路径
     * @param includeSubdirectories 是否包含子目录
     * @return 文件信息列表
     */
    public static List<FileInfo> listDirectory(String dirPath, boolean includeSubdirectories) {
        if (!isDirectory(dirPath)) {
            return Collections.emptyList();
        }
        
        try {
            Stream<Path> pathStream;
            if (includeSubdirectories) {
                pathStream = Files.walk(Paths.get(dirPath));
            } else {
                pathStream = Files.list(Paths.get(dirPath));
            }
            
            return pathStream
                    .filter(path -> !path.equals(Paths.get(dirPath))) // 排除根目录本身
                    .map(path -> getFileInfo(path.toString()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("列出目录内容失败: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    // ==================== 文件搜索 ====================
    
    /**
     * 搜索文件
     * 
     * @param dirPath  搜索目录
     * @param criteria 搜索条件
     * @return 文件信息列表
     */
    public static List<FileInfo> searchFiles(String dirPath, SearchCriteria criteria) {
        if (!isDirectory(dirPath) || criteria == null) {
            return Collections.emptyList();
        }
        
        try {
            Stream<Path> pathStream;
            if (criteria.isIncludeSubdirectories()) {
                pathStream = Files.walk(Paths.get(dirPath));
            } else {
                pathStream = Files.list(Paths.get(dirPath));
            }
            
            return pathStream
                    .filter(path -> !path.equals(Paths.get(dirPath))) // 排除根目录本身
                    .filter(path -> matchesCriteria(path, criteria))
                    .map(path -> getFileInfo(path.toString()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("搜索文件失败: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * 检查文件是否匹配搜索条件
     * 
     * @param path     文件路径
     * @param criteria 搜索条件
     * @return 是否匹配
     */
    private static boolean matchesCriteria(Path path, SearchCriteria criteria) {
        try {
            // 检查隐藏文件
            if (!criteria.isIncludeHidden() && Files.isHidden(path)) {
                return false;
            }
            
            String fileName = path.getFileName().toString();
            
            // 检查文件名模式
            if (StringUtils.isNotEmpty(criteria.getNamePattern())) {
                if (!fileName.matches(criteria.getNamePattern())) {
                    return false;
                }
            }
            
            // 检查文件扩展名
            if (criteria.getExtensions() != null && !criteria.getExtensions().isEmpty()) {
                String extension = getFileExtension(path.toString());
                if (!criteria.getExtensions().contains(extension)) {
                    return false;
                }
            }
            
            // 检查文件大小
            if (Files.isRegularFile(path)) {
                long size = Files.size(path);
                if (criteria.getMinSize() != null && size < criteria.getMinSize()) {
                    return false;
                }
                if (criteria.getMaxSize() != null && size > criteria.getMaxSize()) {
                    return false;
                }
            }
            
            // 检查时间范围
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            
            LocalDateTime createTime = DateTimeUtils.timestampToLocalDateTime(attrs.creationTime().toMillis());
            if (criteria.getCreateTimeStart() != null && createTime.isBefore(criteria.getCreateTimeStart())) {
                return false;
            }
            if (criteria.getCreateTimeEnd() != null && createTime.isAfter(criteria.getCreateTimeEnd())) {
                return false;
            }
            
            LocalDateTime modifyTime = DateTimeUtils.timestampToLocalDateTime(attrs.lastModifiedTime().toMillis());
            if (criteria.getModifyTimeStart() != null && modifyTime.isBefore(criteria.getModifyTimeStart())) {
                return false;
            }
            if (criteria.getModifyTimeEnd() != null && modifyTime.isAfter(criteria.getModifyTimeEnd())) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // ==================== 文件哈希计算 ====================
    
    /**
     * 计算文件哈希值
     * 
     * @param filePath 文件路径
     * @param algorithm 哈希算法（MD5、SHA1、SHA256等）
     * @return 哈希值
     */
    public static String calculateHash(String filePath, String algorithm) {
        if (!exists(filePath) || isDirectory(filePath)) {
            return null;
        }
        
        try {
            return CryptoUtils.hash(readFileToString(filePath), algorithm);
        } catch (Exception e) {
            log.error("计算文件哈希值失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 计算文件MD5哈希值
     * 
     * @param filePath 文件路径
     * @return MD5哈希值
     */
    public static String calculateMD5(String filePath) {
        return calculateHash(filePath, "MD5");
    }
    
    /**
     * 计算文件SHA256哈希值
     * 
     * @param filePath 文件路径
     * @return SHA256哈希值
     */
    public static String calculateSHA256(String filePath) {
        return calculateHash(filePath, "SHA256");
    }
}