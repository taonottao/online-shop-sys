package com.ecommerce.common.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 二维码工具类
 * 提供二维码生成、解析、自定义样式等功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class QrCodeUtils {

    private static final Logger log = LoggerFactory.getLogger(QrCodeUtils.class);

    // ==================== 常量定义 ====================

    /**
     * 默认二维码尺寸
     */
    public static final int DEFAULT_WIDTH = 300;
    public static final int DEFAULT_HEIGHT = 300;

    /**
     * 最小和最大尺寸
     */
    public static final int MIN_SIZE = 100;
    public static final int MAX_SIZE = 2000;

    /**
     * 默认边距
     */
    public static final int DEFAULT_MARGIN = 2;

    /**
     * 默认颜色
     */
    public static final Color DEFAULT_FOREGROUND_COLOR = Color.BLACK;
    public static final Color DEFAULT_BACKGROUND_COLOR = Color.WHITE;

    /**
     * 支持的图片格式
     */
    public static final String FORMAT_PNG = "PNG";
    public static final String FORMAT_JPG = "JPG";
    public static final String FORMAT_JPEG = "JPEG";
    public static final String FORMAT_GIF = "GIF";
    public static final String FORMAT_BMP = "BMP";

    /**
     * Logo最大尺寸比例
     */
    public static final double MAX_LOGO_RATIO = 0.3;

    // ==================== 内部类定义 ====================

    /**
     * 二维码配置
     */
    public static class QrCodeConfig {
        private int width;
        private int height;
        private int margin;
        private Color foregroundColor;
        private Color backgroundColor;
        private String format;
        private String charset;
        private String errorCorrectionLevel;
        private BufferedImage logo;
        private int logoWidth;
        private int logoHeight;
        private boolean logoRounded;
        private Color logoBorderColor;
        private int logoBorderWidth;
        private String text;
        private Font textFont;
        private Color textColor;
        private int textMargin;

        // 构造方法
        public QrCodeConfig() {
            this.width = DEFAULT_WIDTH;
            this.height = DEFAULT_HEIGHT;
            this.margin = DEFAULT_MARGIN;
            this.foregroundColor = DEFAULT_FOREGROUND_COLOR;
            this.backgroundColor = DEFAULT_BACKGROUND_COLOR;
            this.format = FORMAT_PNG;
            this.charset = "UTF-8";
            this.errorCorrectionLevel = "M";
            this.logoRounded = true;
            this.logoBorderColor = Color.WHITE;
            this.logoBorderWidth = 2;
            this.textFont = new Font("微软雅黑", Font.PLAIN, 16);
            this.textColor = Color.BLACK;
            this.textMargin = 10;
        }

        // Getters and Setters
        public int getWidth() { return width; }
        public QrCodeConfig setWidth(int width) { this.width = Math.max(MIN_SIZE, Math.min(MAX_SIZE, width)); return this; }
        public int getHeight() { return height; }
        public QrCodeConfig setHeight(int height) { this.height = Math.max(MIN_SIZE, Math.min(MAX_SIZE, height)); return this; }
        public QrCodeConfig setSize(int size) { return setWidth(size).setHeight(size); }
        public int getMargin() { return margin; }
        public QrCodeConfig setMargin(int margin) { this.margin = Math.max(0, margin); return this; }
        public Color getForegroundColor() { return foregroundColor; }
        public QrCodeConfig setForegroundColor(Color foregroundColor) { this.foregroundColor = foregroundColor; return this; }
        public Color getBackgroundColor() { return backgroundColor; }
        public QrCodeConfig setBackgroundColor(Color backgroundColor) { this.backgroundColor = backgroundColor; return this; }
        public String getFormat() { return format; }
        public QrCodeConfig setFormat(String format) { this.format = format; return this; }
        public String getCharset() { return charset; }
        public QrCodeConfig setCharset(String charset) { this.charset = charset; return this; }
        public String getErrorCorrectionLevel() { return errorCorrectionLevel; }
        public QrCodeConfig setErrorCorrectionLevel(String errorCorrectionLevel) { this.errorCorrectionLevel = errorCorrectionLevel; return this; }
        public BufferedImage getLogo() { return logo; }
        public QrCodeConfig setLogo(BufferedImage logo) { this.logo = logo; return this; }
        public QrCodeConfig setLogo(String logoPath) {
            try {
                this.logo = ImageIO.read(new File(logoPath));
            } catch (IOException e) {
                log.error("加载Logo失败: {}", logoPath, e);
            }
            return this;
        }
        public int getLogoWidth() { return logoWidth; }
        public QrCodeConfig setLogoWidth(int logoWidth) { this.logoWidth = logoWidth; return this; }
        public int getLogoHeight() { return logoHeight; }
        public QrCodeConfig setLogoHeight(int logoHeight) { this.logoHeight = logoHeight; return this; }
        public QrCodeConfig setLogoSize(int size) { return setLogoWidth(size).setLogoHeight(size); }
        public boolean isLogoRounded() { return logoRounded; }
        public QrCodeConfig setLogoRounded(boolean logoRounded) { this.logoRounded = logoRounded; return this; }
        public Color getLogoBorderColor() { return logoBorderColor; }
        public QrCodeConfig setLogoBorderColor(Color logoBorderColor) { this.logoBorderColor = logoBorderColor; return this; }
        public int getLogoBorderWidth() { return logoBorderWidth; }
        public QrCodeConfig setLogoBorderWidth(int logoBorderWidth) { this.logoBorderWidth = logoBorderWidth; return this; }
        public String getText() { return text; }
        public QrCodeConfig setText(String text) { this.text = text; return this; }
        public Font getTextFont() { return textFont; }
        public QrCodeConfig setTextFont(Font textFont) { this.textFont = textFont; return this; }
        public Color getTextColor() { return textColor; }
        public QrCodeConfig setTextColor(Color textColor) { this.textColor = textColor; return this; }
        public int getTextMargin() { return textMargin; }
        public QrCodeConfig setTextMargin(int textMargin) { this.textMargin = textMargin; return this; }
    }

    /**
     * 二维码生成结果
     */
    public static class QrCodeResult {
        private boolean success;
        private String message;
        private BufferedImage image;
        private byte[] imageBytes;
        private String base64;
        private String filePath;
        private long fileSize;
        private String format;

        // 构造方法
        public QrCodeResult() {}

        // 静态工厂方法
        public static QrCodeResult success(BufferedImage image) {
            QrCodeResult result = new QrCodeResult();
            result.success = true;
            result.image = image;
            result.message = "生成成功";
            return result;
        }

        public static QrCodeResult failed(String message) {
            QrCodeResult result = new QrCodeResult();
            result.success = false;
            result.message = message;
            return result;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public QrCodeResult setSuccess(boolean success) { this.success = success; return this; }
        public String getMessage() { return message; }
        public QrCodeResult setMessage(String message) { this.message = message; return this; }
        public BufferedImage getImage() { return image; }
        public QrCodeResult setImage(BufferedImage image) { this.image = image; return this; }
        public byte[] getImageBytes() { return imageBytes; }
        public QrCodeResult setImageBytes(byte[] imageBytes) { this.imageBytes = imageBytes; return this; }
        public String getBase64() { return base64; }
        public QrCodeResult setBase64(String base64) { this.base64 = base64; return this; }
        public String getFilePath() { return filePath; }
        public QrCodeResult setFilePath(String filePath) { this.filePath = filePath; return this; }
        public long getFileSize() { return fileSize; }
        public QrCodeResult setFileSize(long fileSize) { this.fileSize = fileSize; return this; }
        public String getFormat() { return format; }
        public QrCodeResult setFormat(String format) { this.format = format; return this; }
    }

    /**
     * 二维码解析结果
     */
    public static class QrCodeDecodeResult {
        private boolean success;
        private String message;
        private String content;
        private String format;
        private Map<String, Object> metadata;

        // 构造方法
        public QrCodeDecodeResult() {
            this.metadata = new HashMap<>();
        }

        // 静态工厂方法
        public static QrCodeDecodeResult success(String content) {
            QrCodeDecodeResult result = new QrCodeDecodeResult();
            result.success = true;
            result.content = content;
            result.message = "解析成功";
            return result;
        }

        public static QrCodeDecodeResult failed(String message) {
            QrCodeDecodeResult result = new QrCodeDecodeResult();
            result.success = false;
            result.message = message;
            return result;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public QrCodeDecodeResult setSuccess(boolean success) { this.success = success; return this; }
        public String getMessage() { return message; }
        public QrCodeDecodeResult setMessage(String message) { this.message = message; return this; }
        public String getContent() { return content; }
        public QrCodeDecodeResult setContent(String content) { this.content = content; return this; }
        public String getFormat() { return format; }
        public QrCodeDecodeResult setFormat(String format) { this.format = format; return this; }
        public Map<String, Object> getMetadata() { return metadata; }
        public QrCodeDecodeResult setMetadata(Map<String, Object> metadata) { this.metadata = metadata; return this; }
        public QrCodeDecodeResult addMetadata(String key, Object value) { this.metadata.put(key, value); return this; }
    }

    // ==================== 基础生成方法 ====================

    /**
     * 生成简单二维码
     * 
     * @param content 二维码内容
     * @return 二维码图片
     */
    public static BufferedImage generate(String content) {
        return generate(content, new QrCodeConfig());
    }

    /**
     * 生成指定尺寸的二维码
     * 
     * @param content 二维码内容
     * @param size    尺寸
     * @return 二维码图片
     */
    public static BufferedImage generate(String content, int size) {
        return generate(content, new QrCodeConfig().setSize(size));
    }

    /**
     * 生成指定尺寸和颜色的二维码
     * 
     * @param content         二维码内容
     * @param size            尺寸
     * @param foregroundColor 前景色
     * @param backgroundColor 背景色
     * @return 二维码图片
     */
    public static BufferedImage generate(String content, int size, Color foregroundColor, Color backgroundColor) {
        return generate(content, new QrCodeConfig()
                .setSize(size)
                .setForegroundColor(foregroundColor)
                .setBackgroundColor(backgroundColor));
    }

    /**
     * 生成自定义配置的二维码
     * 
     * @param content 二维码内容
     * @param config  配置
     * @return 二维码图片
     */
    public static BufferedImage generate(String content, QrCodeConfig config) {
        try {
            if (StrUtil.isBlank(content)) {
                throw new IllegalArgumentException("二维码内容不能为空");
            }

            // 创建Hutool的QrConfig
            QrConfig qrConfig = new QrConfig(config.getWidth(), config.getHeight());
            qrConfig.setMargin(config.getMargin());
            qrConfig.setForeColor(config.getForegroundColor());
            qrConfig.setBackColor(config.getBackgroundColor());
            qrConfig.setCharset(java.nio.charset.Charset.forName(config.getCharset()));

            // 设置纠错级别
            switch (config.getErrorCorrectionLevel().toUpperCase()) {
                case "L":
                    qrConfig.setErrorCorrection(com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.L);
                    break;
                case "M":
                    qrConfig.setErrorCorrection(com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M);
                    break;
                case "Q":
                    qrConfig.setErrorCorrection(com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.Q);
                    break;
                case "H":
                    qrConfig.setErrorCorrection(com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H);
                    break;
                default:
                    qrConfig.setErrorCorrection(com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M);
            }

            // 生成基础二维码
            BufferedImage qrImage = QrCodeUtil.generate(content, qrConfig);

            // 添加Logo
            if (config.getLogo() != null) {
                qrImage = addLogo(qrImage, config);
            }

            // 添加文字
            if (StrUtil.isNotBlank(config.getText())) {
                qrImage = addText(qrImage, config);
            }

            return qrImage;

        } catch (Exception e) {
            log.error("生成二维码失败: content={}", content, e);
            throw new RuntimeException("生成二维码失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成二维码并返回结果对象
     * 
     * @param content 二维码内容
     * @param config  配置
     * @return 生成结果
     */
    public static QrCodeResult generateWithResult(String content, QrCodeConfig config) {
        try {
            BufferedImage image = generate(content, config);
            return QrCodeResult.success(image).setFormat(config.getFormat());
        } catch (Exception e) {
            log.error("生成二维码失败", e);
            return QrCodeResult.failed(e.getMessage());
        }
    }

    // ==================== 文件操作方法 ====================

    /**
     * 生成二维码并保存到文件
     * 
     * @param content  二维码内容
     * @param filePath 文件路径
     * @return 生成结果
     */
    public static QrCodeResult generateToFile(String content, String filePath) {
        return generateToFile(content, filePath, new QrCodeConfig());
    }

    /**
     * 生成二维码并保存到文件
     * 
     * @param content  二维码内容
     * @param filePath 文件路径
     * @param config   配置
     * @return 生成结果
     */
    public static QrCodeResult generateToFile(String content, String filePath, QrCodeConfig config) {
        try {
            BufferedImage image = generate(content, config);
            
            // 确保目录存在
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());
            
            // 获取文件格式
            String format = config.getFormat();
            if (StrUtil.isBlank(format)) {
                format = getFileFormat(filePath);
            }
            
            // 保存文件
            File file = new File(filePath);
            ImageIO.write(image, format, file);
            
            return QrCodeResult.success(image)
                    .setFilePath(filePath)
                    .setFileSize(file.length())
                    .setFormat(format);
                    
        } catch (Exception e) {
            log.error("保存二维码文件失败: filePath={}", filePath, e);
            return QrCodeResult.failed("保存文件失败: " + e.getMessage());
        }
    }

    /**
     * 生成二维码并转换为字节数组
     * 
     * @param content 二维码内容
     * @param config  配置
     * @return 生成结果
     */
    public static QrCodeResult generateToBytes(String content, QrCodeConfig config) {
        try {
            BufferedImage image = generate(content, config);
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, config.getFormat(), baos);
            byte[] bytes = baos.toByteArray();
            
            return QrCodeResult.success(image)
                    .setImageBytes(bytes)
                    .setFormat(config.getFormat())
                    .setFileSize(bytes.length);
                    
        } catch (Exception e) {
            log.error("生成二维码字节数组失败", e);
            return QrCodeResult.failed("生成字节数组失败: " + e.getMessage());
        }
    }

    /**
     * 生成二维码并转换为Base64字符串
     * 
     * @param content 二维码内容
     * @param config  配置
     * @return 生成结果
     */
    public static QrCodeResult generateToBase64(String content, QrCodeConfig config) {
        try {
            QrCodeResult result = generateToBytes(content, config);
            if (result.isSuccess()) {
                String base64 = Base64.encode(result.getImageBytes());
                result.setBase64(base64);
            }
            return result;
        } catch (Exception e) {
            log.error("生成二维码Base64失败", e);
            return QrCodeResult.failed("生成Base64失败: " + e.getMessage());
        }
    }

    /**
     * 生成二维码并转换为Data URL
     * 
     * @param content 二维码内容
     * @param config  配置
     * @return Data URL字符串
     */
    public static String generateToDataUrl(String content, QrCodeConfig config) {
        QrCodeResult result = generateToBase64(content, config);
        if (result.isSuccess()) {
            return "data:image/" + config.getFormat().toLowerCase() + ";base64," + result.getBase64();
        }
        return null;
    }

    // ==================== 解析方法 ====================

    /**
     * 解析二维码图片
     * 
     * @param image 二维码图片
     * @return 解析结果
     */
    public static QrCodeDecodeResult decode(BufferedImage image) {
        try {
            String content = QrCodeUtil.decode(image);
            return QrCodeDecodeResult.success(content);
        } catch (Exception e) {
            log.error("解析二维码失败", e);
            return QrCodeDecodeResult.failed("解析失败: " + e.getMessage());
        }
    }

    /**
     * 解析二维码文件
     * 
     * @param filePath 文件路径
     * @return 解析结果
     */
    public static QrCodeDecodeResult decodeFromFile(String filePath) {
        try {
            String content = QrCodeUtil.decode(FileUtil.file(filePath));
            return QrCodeDecodeResult.success(content)
                    .setFormat(getFileFormat(filePath))
                    .addMetadata("filePath", filePath)
                    .addMetadata("fileSize", FileUtil.size(FileUtil.file(filePath)));
        } catch (Exception e) {
            log.error("解析二维码文件失败: filePath={}", filePath, e);
            return QrCodeDecodeResult.failed("解析文件失败: " + e.getMessage());
        }
    }

    /**
     * 解析二维码字节数组
     * 
     * @param bytes 图片字节数组
     * @return 解析结果
     */
    public static QrCodeDecodeResult decodeFromBytes(byte[] bytes) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            return decode(image)
                    .addMetadata("dataSize", bytes.length);
        } catch (Exception e) {
            log.error("解析二维码字节数组失败", e);
            return QrCodeDecodeResult.failed("解析字节数组失败: " + e.getMessage());
        }
    }

    /**
     * 解析Base64编码的二维码
     * 
     * @param base64 Base64字符串
     * @return 解析结果
     */
    public static QrCodeDecodeResult decodeFromBase64(String base64) {
        try {
            byte[] bytes = Base64.decode(base64);
            return decodeFromBytes(bytes)
                    .addMetadata("base64Length", base64.length());
        } catch (Exception e) {
            log.error("解析Base64二维码失败", e);
            return QrCodeDecodeResult.failed("解析Base64失败: " + e.getMessage());
        }
    }

    // ==================== 图片处理方法 ====================

    /**
     * 添加Logo到二维码
     * 
     * @param qrImage 二维码图片
     * @param config  配置
     * @return 添加Logo后的图片
     */
    private static BufferedImage addLogo(BufferedImage qrImage, QrCodeConfig config) {
        try {
            BufferedImage logo = config.getLogo();
            if (logo == null) {
                return qrImage;
            }

            int qrWidth = qrImage.getWidth();
            int qrHeight = qrImage.getHeight();

            // 计算Logo尺寸
            int logoWidth = config.getLogoWidth();
            int logoHeight = config.getLogoHeight();
            
            if (logoWidth <= 0 || logoHeight <= 0) {
                // 自动计算Logo尺寸（不超过二维码的30%）
                int maxLogoSize = (int) (Math.min(qrWidth, qrHeight) * MAX_LOGO_RATIO);
                logoWidth = logoHeight = maxLogoSize;
            }

            // 缩放Logo
            BufferedImage scaledLogo = new BufferedImage(logoWidth, logoHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = scaledLogo.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(logo, 0, 0, logoWidth, logoHeight, null);
            g2d.dispose();

            // 创建圆角Logo
            if (config.isLogoRounded()) {
                scaledLogo = createRoundedImage(scaledLogo, logoWidth / 4);
            }

            // 添加边框
            if (config.getLogoBorderWidth() > 0) {
                scaledLogo = addBorder(scaledLogo, config.getLogoBorderColor(), config.getLogoBorderWidth());
                logoWidth += config.getLogoBorderWidth() * 2;
                logoHeight += config.getLogoBorderWidth() * 2;
            }

            // 将Logo绘制到二维码中心
            Graphics2D qrG2d = qrImage.createGraphics();
            qrG2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            
            int x = (qrWidth - logoWidth) / 2;
            int y = (qrHeight - logoHeight) / 2;
            qrG2d.drawImage(scaledLogo, x, y, null);
            qrG2d.dispose();

            return qrImage;

        } catch (Exception e) {
            log.error("添加Logo失败", e);
            return qrImage;
        }
    }

    /**
     * 添加文字到二维码
     * 
     * @param qrImage 二维码图片
     * @param config  配置
     * @return 添加文字后的图片
     */
    private static BufferedImage addText(BufferedImage qrImage, QrCodeConfig config) {
        try {
            String text = config.getText();
            if (StrUtil.isBlank(text)) {
                return qrImage;
            }

            int qrWidth = qrImage.getWidth();
            int qrHeight = qrImage.getHeight();
            Font font = config.getTextFont();
            Color textColor = config.getTextColor();
            int textMargin = config.getTextMargin();

            // 创建临时Graphics来计算文字尺寸
            BufferedImage tempImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
            Graphics2D tempG2d = tempImage.createGraphics();
            tempG2d.setFont(font);
            FontMetrics fm = tempG2d.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getHeight();
            tempG2d.dispose();

            // 创建新的图片（包含文字区域）
            int newHeight = qrHeight + textHeight + textMargin * 2;
            int newWidth = Math.max(qrWidth, textWidth + textMargin * 2);
            
            BufferedImage newImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = newImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // 填充背景
            g2d.setColor(config.getBackgroundColor());
            g2d.fillRect(0, 0, newWidth, newHeight);
            
            // 绘制二维码
            int qrX = (newWidth - qrWidth) / 2;
            g2d.drawImage(qrImage, qrX, 0, null);
            
            // 绘制文字
            g2d.setFont(font);
            g2d.setColor(textColor);
            int textX = (newWidth - textWidth) / 2;
            int textY = qrHeight + textMargin + fm.getAscent();
            g2d.drawString(text, textX, textY);
            
            g2d.dispose();
            return newImage;

        } catch (Exception e) {
            log.error("添加文字失败", e);
            return qrImage;
        }
    }

    /**
     * 创建圆角图片
     * 
     * @param image  原图片
     * @param radius 圆角半径
     * @return 圆角图片
     */
    private static BufferedImage createRoundedImage(BufferedImage image, int radius) {
        int width = image.getWidth();
        int height = image.getHeight();
        
        BufferedImage rounded = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = rounded.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 创建圆角矩形
        g2d.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, width, height, radius * 2, radius * 2));
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();
        
        return rounded;
    }

    /**
     * 添加边框
     * 
     * @param image       原图片
     * @param borderColor 边框颜色
     * @param borderWidth 边框宽度
     * @return 添加边框后的图片
     */
    private static BufferedImage addBorder(BufferedImage image, Color borderColor, int borderWidth) {
        int width = image.getWidth();
        int height = image.getHeight();
        int newWidth = width + borderWidth * 2;
        int newHeight = height + borderWidth * 2;
        
        BufferedImage bordered = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = bordered.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 绘制边框
        g2d.setColor(borderColor);
        g2d.fillRect(0, 0, newWidth, newHeight);
        
        // 绘制原图片
        g2d.drawImage(image, borderWidth, borderWidth, null);
        g2d.dispose();
        
        return bordered;
    }

    // ==================== 工具方法 ====================

    /**
     * 获取文件格式
     * 
     * @param filePath 文件路径
     * @return 文件格式
     */
    private static String getFileFormat(String filePath) {
        if (StrUtil.isBlank(filePath)) {
            return FORMAT_PNG;
        }
        
        String extension = FileUtil.extName(filePath).toUpperCase();
        switch (extension) {
            case "JPG":
            case "JPEG":
                return FORMAT_JPG;
            case "GIF":
                return FORMAT_GIF;
            case "BMP":
                return FORMAT_BMP;
            case "PNG":
            default:
                return FORMAT_PNG;
        }
    }

    /**
     * 验证二维码内容长度
     * 
     * @param content 内容
     * @return 是否有效
     */
    public static boolean isValidContent(String content) {
        if (StrUtil.isBlank(content)) {
            return false;
        }
        
        // 二维码最大容量约为4296个字符（取决于纠错级别和字符类型）
        return content.length() <= 4000;
    }

    /**
     * 估算二维码容量
     * 
     * @param errorCorrectionLevel 纠错级别
     * @param mode                 编码模式
     * @return 最大字符数
     */
    public static int estimateCapacity(String errorCorrectionLevel, String mode) {
        // 这里是简化的估算，实际容量取决于多个因素
        int baseCapacity = 4296; // 最大理论容量
        
        // 根据纠错级别调整
        switch (errorCorrectionLevel.toUpperCase()) {
            case "L": // 7%
                baseCapacity = (int) (baseCapacity * 0.93);
                break;
            case "M": // 15%
                baseCapacity = (int) (baseCapacity * 0.85);
                break;
            case "Q": // 25%
                baseCapacity = (int) (baseCapacity * 0.75);
                break;
            case "H": // 30%
                baseCapacity = (int) (baseCapacity * 0.70);
                break;
        }
        
        // 根据编码模式调整
        if ("NUMERIC".equalsIgnoreCase(mode)) {
            return baseCapacity;
        } else if ("ALPHANUMERIC".equalsIgnoreCase(mode)) {
            return (int) (baseCapacity * 0.6);
        } else {
            return (int) (baseCapacity * 0.4); // UTF-8等
        }
    }

    /**
     * 压缩图片
     * 
     * @param image   原图片
     * @param quality 质量（0.0-1.0）
     * @param format  格式
     * @return 压缩后的字节数组
     */
    public static byte[] compressImage(BufferedImage image, float quality, String format) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            
            if (FORMAT_JPG.equalsIgnoreCase(format) || FORMAT_JPEG.equalsIgnoreCase(format)) {
                // JPEG压缩
                javax.imageio.ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
                javax.imageio.ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
                
                javax.imageio.stream.ImageOutputStream ios = ImageIO.createImageOutputStream(baos);
                writer.setOutput(ios);
                writer.write(null, new javax.imageio.IIOImage(image, null, null), param);
                writer.dispose();
                ios.close();
            } else {
                // 其他格式直接写入
                ImageIO.write(image, format, baos);
            }
            
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("压缩图片失败", e);
            throw new RuntimeException("压缩图片失败", e);
        }
    }

    // ==================== 业务相关方法 ====================

    /**
     * 生成商品二维码
     * 
     * @param productId 商品ID
     * @param baseUrl   基础URL
     * @return 二维码图片
     */
    public static BufferedImage generateProductQrCode(String productId, String baseUrl) {
        String url = baseUrl + "/product/" + productId;
        return generate(url, new QrCodeConfig().setSize(200));
    }

    /**
     * 生成订单二维码
     * 
     * @param orderNo 订单号
     * @param baseUrl 基础URL
     * @return 二维码图片
     */
    public static BufferedImage generateOrderQrCode(String orderNo, String baseUrl) {
        String url = baseUrl + "/order/" + orderNo;
        return generate(url, new QrCodeConfig().setSize(200));
    }

    /**
     * 生成支付二维码
     * 
     * @param paymentUrl 支付链接
     * @param amount     金额
     * @return 二维码图片
     */
    public static BufferedImage generatePaymentQrCode(String paymentUrl, String amount) {
        QrCodeConfig config = new QrCodeConfig()
                .setSize(300)
                .setText("扫码支付 ¥" + amount)
                .setTextColor(Color.RED);
        return generate(paymentUrl, config);
    }

    /**
     * 生成用户分享二维码
     * 
     * @param userId  用户ID
     * @param baseUrl 基础URL
     * @return 二维码图片
     */
    public static BufferedImage generateUserShareQrCode(String userId, String baseUrl) {
        String url = baseUrl + "/share?userId=" + userId;
        QrCodeConfig config = new QrCodeConfig()
                .setSize(250)
                .setText("扫码关注")
                .setForegroundColor(new Color(0, 122, 255));
        return generate(url, config);
    }

    /**
     * 生成WiFi二维码
     * 
     * @param ssid     WiFi名称
     * @param password 密码
     * @param security 加密类型（WPA/WEP/nopass）
     * @return 二维码图片
     */
    public static BufferedImage generateWifiQrCode(String ssid, String password, String security) {
        String wifiString = String.format("WIFI:T:%s;S:%s;P:%s;;", security, ssid, password);
        return generate(wifiString, new QrCodeConfig().setSize(200));
    }

    /**
     * 生成联系人二维码
     * 
     * @param name  姓名
     * @param phone 电话
     * @param email 邮箱
     * @return 二维码图片
     */
    public static BufferedImage generateContactQrCode(String name, String phone, String email) {
        StringBuilder vcard = new StringBuilder();
        vcard.append("BEGIN:VCARD\n");
        vcard.append("VERSION:3.0\n");
        vcard.append("FN:").append(name).append("\n");
        if (StrUtil.isNotBlank(phone)) {
            vcard.append("TEL:").append(phone).append("\n");
        }
        if (StrUtil.isNotBlank(email)) {
            vcard.append("EMAIL:").append(email).append("\n");
        }
        vcard.append("END:VCARD");
        
        return generate(vcard.toString(), new QrCodeConfig().setSize(200));
    }

    /**
     * 批量生成商品二维码
     * 
     * @param productIds 商品ID列表
     * @param baseUrl    基础URL
     * @param outputDir  输出目录
     * @return 生成结果列表
     */
    public static Map<String, QrCodeResult> batchGenerateProductQrCodes(java.util.List<String> productIds, 
                                                                         String baseUrl, String outputDir) {
        Map<String, QrCodeResult> results = new HashMap<>();
        
        for (String productId : productIds) {
            try {
                String url = baseUrl + "/product/" + productId;
                String filePath = outputDir + "/product_" + productId + ".png";
                QrCodeResult result = generateToFile(url, filePath, new QrCodeConfig().setSize(200));
                results.put(productId, result);
            } catch (Exception e) {
                log.error("生成商品二维码失败: productId={}", productId, e);
                results.put(productId, QrCodeResult.failed(e.getMessage()));
            }
        }
        
        return results;
    }
}