package com.ecommerce.common.utils;

import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 字符串工具类
 * 提供常用的字符串处理功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class StringUtils {

    private static final Logger log = LoggerFactory.getLogger(StringUtils.class);

    // ==================== 常量定义 ====================

    /** 空字符串 */
    public static final String EMPTY = "";
    
    /** 空格 */
    public static final String SPACE = " ";
    
    /** 制表符 */
    public static final String TAB = "\t";
    
    /** 换行符 */
    public static final String LF = "\n";
    
    /** 回车符 */
    public static final String CR = "\r";
    
    /** 回车换行符 */
    public static final String CRLF = "\r\n";
    
    /** 逗号 */
    public static final String COMMA = ",";
    
    /** 分号 */
    public static final String SEMICOLON = ";";
    
    /** 冒号 */
    public static final String COLON = ":";
    
    /** 点号 */
    public static final String DOT = ".";
    
    /** 下划线 */
    public static final String UNDERSCORE = "_";
    
    /** 连字符 */
    public static final String HYPHEN = "-";
    
    /** 斜杠 */
    public static final String SLASH = "/";
    
    /** 反斜杠 */
    public static final String BACKSLASH = "\\";
    
    /** 数字字符 */
    public static final String DIGITS = "0123456789";
    
    /** 小写字母 */
    public static final String LOWERCASE_LETTERS = "abcdefghijklmnopqrstuvwxyz";
    
    /** 大写字母 */
    public static final String UPPERCASE_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    
    /** 字母 */
    public static final String LETTERS = LOWERCASE_LETTERS + UPPERCASE_LETTERS;
    
    /** 字母和数字 */
    public static final String ALPHANUMERIC = LETTERS + DIGITS;
    
    /** 特殊字符 */
    public static final String SPECIAL_CHARS = "!@#$%^&*()_+-=[]{}|;':,.<>?";
    
    /** 默认分隔符 */
    public static final String DEFAULT_DELIMITER = COMMA;
    
    /** 默认截断后缀 */
    public static final String DEFAULT_TRUNCATE_SUFFIX = "...";
    
    /** 默认掩码字符 */
    public static final String DEFAULT_MASK_CHAR = "*";
    
    /** 正则表达式缓存 */
    private static final ConcurrentMap<String, Pattern> PATTERN_CACHE = new ConcurrentHashMap<>();
    
    /** 随机数生成器 */
    private static final SecureRandom RANDOM = new SecureRandom();
    
    // ==================== 内部类 ====================
    
    /**
     * 字符串统计信息
     */
    public static class StringStatistics {
        private int totalLength;
        private int characterCount;
        private int digitCount;
        private int letterCount;
        private int uppercaseCount;
        private int lowercaseCount;
        private int spaceCount;
        private int specialCharCount;
        private int lineCount;
        private int wordCount;
        
        // 构造方法
        public StringStatistics() {}
        
        public StringStatistics(String text) {
            analyze(text);
        }
        
        /**
         * 分析字符串
         */
        private void analyze(String text) {
            if (text == null) {
                return;
            }
            
            this.totalLength = text.length();
            this.characterCount = text.length();
            this.lineCount = text.split("\n").length;
            this.wordCount = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
            
            for (char c : text.toCharArray()) {
                if (Character.isDigit(c)) {
                    digitCount++;
                } else if (Character.isLetter(c)) {
                    letterCount++;
                    if (Character.isUpperCase(c)) {
                        uppercaseCount++;
                    } else {
                        lowercaseCount++;
                    }
                } else if (Character.isWhitespace(c)) {
                    spaceCount++;
                } else {
                    specialCharCount++;
                }
            }
        }
        
        // Getter和Setter方法
        public int getTotalLength() { return totalLength; }
        public void setTotalLength(int totalLength) { this.totalLength = totalLength; }
        
        public int getCharacterCount() { return characterCount; }
        public void setCharacterCount(int characterCount) { this.characterCount = characterCount; }
        
        public int getDigitCount() { return digitCount; }
        public void setDigitCount(int digitCount) { this.digitCount = digitCount; }
        
        public int getLetterCount() { return letterCount; }
        public void setLetterCount(int letterCount) { this.letterCount = letterCount; }
        
        public int getUppercaseCount() { return uppercaseCount; }
        public void setUppercaseCount(int uppercaseCount) { this.uppercaseCount = uppercaseCount; }
        
        public int getLowercaseCount() { return lowercaseCount; }
        public void setLowercaseCount(int lowercaseCount) { this.lowercaseCount = lowercaseCount; }
        
        public int getSpaceCount() { return spaceCount; }
        public void setSpaceCount(int spaceCount) { this.spaceCount = spaceCount; }
        
        public int getSpecialCharCount() { return specialCharCount; }
        public void setSpecialCharCount(int specialCharCount) { this.specialCharCount = specialCharCount; }
        
        public int getLineCount() { return lineCount; }
        public void setLineCount(int lineCount) { this.lineCount = lineCount; }
        
        public int getWordCount() { return wordCount; }
        public void setWordCount(int wordCount) { this.wordCount = wordCount; }
        
        @Override
        public String toString() {
            return String.format("总长度: %d, 字符数: %d, 数字: %d, 字母: %d, 大写: %d, 小写: %d, 空格: %d, 特殊字符: %d, 行数: %d, 单词数: %d",
                totalLength, characterCount, digitCount, letterCount, uppercaseCount, lowercaseCount, 
                spaceCount, specialCharCount, lineCount, wordCount);
        }
    }
    
    /**
     * 字符串相似度结果
     */
    public static class SimilarityResult {
        private double similarity;
        private int editDistance;
        private String description;
        
        // 构造方法
        public SimilarityResult() {}
        
        public SimilarityResult(double similarity, int editDistance) {
            this.similarity = similarity;
            this.editDistance = editDistance;
            generateDescription();
        }
        
        private void generateDescription() {
            if (similarity >= 0.9) {
                description = "非常相似";
            } else if (similarity >= 0.7) {
                description = "相似";
            } else if (similarity >= 0.5) {
                description = "部分相似";
            } else if (similarity >= 0.3) {
                description = "略微相似";
            } else {
                description = "不相似";
            }
        }
        
        // Getter和Setter方法
        public double getSimilarity() { return similarity; }
        public void setSimilarity(double similarity) { 
            this.similarity = similarity;
            generateDescription();
        }
        
        public int getEditDistance() { return editDistance; }
        public void setEditDistance(int editDistance) { this.editDistance = editDistance; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        @Override
        public String toString() {
            return String.format("相似度: %.2f%%, 编辑距离: %d, 描述: %s", 
                similarity * 100, editDistance, description);
        }
    }
    
    // ==================== 基础判断方法 ====================
    
    /**
     * 判断字符串是否为空
     * 
     * @param str 字符串
     * @return 是否为空
     */
    public static boolean isEmpty(String str) {
        return str == null || str.length() == 0;
    }
    
    /**
     * 判断字符串是否不为空
     * 
     * @param str 字符串
     * @return 是否不为空
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    /**
     * 判断字符串是否为空白
     * 
     * @param str 字符串
     * @return 是否为空白
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().length() == 0;
    }
    
    /**
     * 判断字符串是否不为空白
     * 
     * @param str 字符串
     * @return 是否不为空白
     */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }
    
    /**
     * 判断所有字符串是否都为空
     * 
     * @param strs 字符串数组
     * @return 是否都为空
     */
    public static boolean isAllEmpty(String... strs) {
        if (strs == null || strs.length == 0) {
            return true;
        }
        for (String str : strs) {
            if (isNotEmpty(str)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 判断是否有任何字符串为空
     * 
     * @param strs 字符串数组
     * @return 是否有任何字符串为空
     */
    public static boolean isAnyEmpty(String... strs) {
        if (strs == null || strs.length == 0) {
            return true;
        }
        for (String str : strs) {
            if (isEmpty(str)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 判断所有字符串是否都不为空
     * 
     * @param strs 字符串数组
     * @return 是否都不为空
     */
    public static boolean isAllNotEmpty(String... strs) {
        return !isAnyEmpty(strs);
    }
    
    /**
     * 判断所有字符串是否都为空白
     * 
     * @param strs 字符串数组
     * @return 是否都为空白
     */
    public static boolean isAllBlank(String... strs) {
        if (strs == null || strs.length == 0) {
            return true;
        }
        for (String str : strs) {
            if (isNotBlank(str)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 判断是否有任何字符串为空白
     * 
     * @param strs 字符串数组
     * @return 是否有任何字符串为空白
     */
    public static boolean isAnyBlank(String... strs) {
        if (strs == null || strs.length == 0) {
            return true;
        }
        for (String str : strs) {
            if (isBlank(str)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 判断所有字符串是否都不为空白
     * 
     * @param strs 字符串数组
     * @return 是否都不为空白
     */
    public static boolean isAllNotBlank(String... strs) {
        return !isAnyBlank(strs);
    }
    
    // ==================== 默认值处理 ====================
    
    /**
     * 如果字符串为空则返回默认值
     * 
     * @param str          字符串
     * @param defaultValue 默认值
     * @return 处理后的字符串
     */
    public static String defaultIfEmpty(String str, String defaultValue) {
        return isEmpty(str) ? defaultValue : str;
    }
    
    /**
     * 如果字符串为空白则返回默认值
     * 
     * @param str          字符串
     * @param defaultValue 默认值
     * @return 处理后的字符串
     */
    public static String defaultIfBlank(String str, String defaultValue) {
        return isBlank(str) ? defaultValue : str;
    }
    
    /**
     * 返回第一个不为空的字符串
     * 
     * @param strs 字符串数组
     * @return 第一个不为空的字符串
     */
    public static String firstNotEmpty(String... strs) {
        if (strs != null) {
            for (String str : strs) {
                if (isNotEmpty(str)) {
                    return str;
                }
            }
        }
        return null;
    }
    
    /**
     * 返回第一个不为空白的字符串
     * 
     * @param strs 字符串数组
     * @return 第一个不为空白的字符串
     */
    public static String firstNotBlank(String... strs) {
        if (strs != null) {
            for (String str : strs) {
                if (isNotBlank(str)) {
                    return str;
                }
            }
        }
        return null;
    }
    
    // ==================== 字符串清理 ====================
    
    /**
     * 安全的trim操作
     * 
     * @param str 字符串
     * @return trim后的字符串
     */
    public static String trim(String str) {
        return str == null ? null : str.trim();
    }
    
    /**
     * trim并转换为空字符串（如果为null）
     * 
     * @param str 字符串
     * @return trim后的字符串
     */
    public static String trimToEmpty(String str) {
        return str == null ? EMPTY : str.trim();
    }
    
    /**
     * trim并转换为null（如果为空白）
     * 
     * @param str 字符串
     * @return trim后的字符串
     */
    public static String trimToNull(String str) {
        String trimmed = trim(str);
        return isEmpty(trimmed) ? null : trimmed;
    }
    
    /**
     * 移除字符串开头的指定字符
     * 
     * @param str    字符串
     * @param prefix 要移除的前缀
     * @return 处理后的字符串
     */
    public static String removeStart(String str, String prefix) {
        if (isEmpty(str) || isEmpty(prefix)) {
            return str;
        }
        if (str.startsWith(prefix)) {
            return str.substring(prefix.length());
        }
        return str;
    }
    
    /**
     * 移除字符串结尾的指定字符
     * 
     * @param str    字符串
     * @param suffix 要移除的后缀
     * @return 处理后的字符串
     */
    public static String removeEnd(String str, String suffix) {
        if (isEmpty(str) || isEmpty(suffix)) {
            return str;
        }
        if (str.endsWith(suffix)) {
            return str.substring(0, str.length() - suffix.length());
        }
        return str;
    }
    
    /**
     * 移除字符串中的所有空白字符
     * 
     * @param str 字符串
     * @return 处理后的字符串
     */
    public static String removeWhitespace(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return str.replaceAll("\\s+", EMPTY);
    }
    
    /**
     * 移除字符串中的指定字符
     * 
     * @param str    字符串
     * @param remove 要移除的字符
     * @return 处理后的字符串
     */
    public static String remove(String str, String remove) {
        if (isEmpty(str) || isEmpty(remove)) {
            return str;
        }
        return str.replace(remove, EMPTY);
    }
    
    /**
     * 移除字符串中的指定字符（忽略大小写）
     * 
     * @param str    字符串
     * @param remove 要移除的字符
     * @return 处理后的字符串
     */
    public static String removeIgnoreCase(String str, String remove) {
        if (isEmpty(str) || isEmpty(remove)) {
            return str;
        }
        return str.replaceAll("(?i)" + Pattern.quote(remove), EMPTY);
    }
    
    // ==================== 字符串截取 ====================
    
    /**
     * 安全的substring操作
     * 
     * @param str   字符串
     * @param start 开始位置
     * @return 截取后的字符串
     */
    public static String substring(String str, int start) {
        if (str == null) {
            return null;
        }
        if (start < 0) {
            start = 0;
        }
        if (start > str.length()) {
            return EMPTY;
        }
        return str.substring(start);
    }
    
    /**
     * 安全的substring操作
     * 
     * @param str   字符串
     * @param start 开始位置
     * @param end   结束位置
     * @return 截取后的字符串
     */
    public static String substring(String str, int start, int end) {
        if (str == null) {
            return null;
        }
        if (start < 0) {
            start = 0;
        }
        if (end > str.length()) {
            end = str.length();
        }
        if (start > end) {
            return EMPTY;
        }
        return str.substring(start, end);
    }
    
    /**
     * 获取字符串左边指定长度的子串
     * 
     * @param str 字符串
     * @param len 长度
     * @return 子串
     */
    public static String left(String str, int len) {
        if (str == null) {
            return null;
        }
        if (len < 0) {
            return EMPTY;
        }
        if (str.length() <= len) {
            return str;
        }
        return str.substring(0, len);
    }
    
    /**
     * 获取字符串右边指定长度的子串
     * 
     * @param str 字符串
     * @param len 长度
     * @return 子串
     */
    public static String right(String str, int len) {
        if (str == null) {
            return null;
        }
        if (len < 0) {
            return EMPTY;
        }
        if (str.length() <= len) {
            return str;
        }
        return str.substring(str.length() - len);
    }
    
    /**
     * 获取字符串中间指定长度的子串
     * 
     * @param str 字符串
     * @param pos 起始位置
     * @param len 长度
     * @return 子串
     */
    public static String mid(String str, int pos, int len) {
        if (str == null) {
            return null;
        }
        if (len < 0 || pos > str.length()) {
            return EMPTY;
        }
        if (pos < 0) {
            pos = 0;
        }
        if (str.length() <= pos + len) {
            return str.substring(pos);
        }
        return str.substring(pos, pos + len);
    }
    
    // ==================== 字符串截断 ====================
    
    /**
     * 截断字符串到指定长度
     * 
     * @param str       字符串
     * @param maxLength 最大长度
     * @return 截断后的字符串
     */
    public static String truncate(String str, int maxLength) {
        return truncate(str, maxLength, DEFAULT_TRUNCATE_SUFFIX);
    }
    
    /**
     * 截断字符串到指定长度
     * 
     * @param str       字符串
     * @param maxLength 最大长度
     * @param suffix    后缀
     * @return 截断后的字符串
     */
    public static String truncate(String str, int maxLength, String suffix) {
        if (isEmpty(str) || maxLength <= 0) {
            return str;
        }
        
        if (str.length() <= maxLength) {
            return str;
        }
        
        if (isEmpty(suffix)) {
            return str.substring(0, maxLength);
        }
        
        if (suffix.length() >= maxLength) {
            return suffix.substring(0, maxLength);
        }
        
        return str.substring(0, maxLength - suffix.length()) + suffix;
    }
    
    /**
     * 按字节截断字符串
     * 
     * @param str       字符串
     * @param maxBytes  最大字节数
     * @return 截断后的字符串
     */
    public static String truncateByBytes(String str, int maxBytes) {
        return truncateByBytes(str, maxBytes, DEFAULT_TRUNCATE_SUFFIX);
    }
    
    /**
     * 按字节截断字符串
     * 
     * @param str       字符串
     * @param maxBytes  最大字节数
     * @param suffix    后缀
     * @return 截断后的字符串
     */
    public static String truncateByBytes(String str, int maxBytes, String suffix) {
        if (isEmpty(str) || maxBytes <= 0) {
            return str;
        }
        
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        if (bytes.length <= maxBytes) {
            return str;
        }
        
        if (isNotEmpty(suffix)) {
            byte[] suffixBytes = suffix.getBytes(StandardCharsets.UTF_8);
            if (suffixBytes.length >= maxBytes) {
                return new String(suffixBytes, 0, maxBytes, StandardCharsets.UTF_8);
            }
            maxBytes -= suffixBytes.length;
        }
        
        // 确保不会截断UTF-8字符
        int length = 0;
        for (int i = 0; i < str.length(); i++) {
            int charBytes = str.substring(i, i + 1).getBytes(StandardCharsets.UTF_8).length;
            if (length + charBytes > maxBytes) {
                break;
            }
            length += charBytes;
        }
        
        String result = new String(bytes, 0, length, StandardCharsets.UTF_8);
        return isNotEmpty(suffix) ? result + suffix : result;
    }
    
    // ==================== 字符串填充 ====================
    
    /**
     * 左填充字符串到指定长度
     * 
     * @param str     字符串
     * @param size    目标长度
     * @param padChar 填充字符
     * @return 填充后的字符串
     */
    public static String leftPad(String str, int size, char padChar) {
        if (str == null) {
            return null;
        }
        int pads = size - str.length();
        if (pads <= 0) {
            return str;
        }
        return repeat(String.valueOf(padChar), pads) + str;
    }
    
    /**
     * 左填充字符串到指定长度（使用空格）
     * 
     * @param str  字符串
     * @param size 目标长度
     * @return 填充后的字符串
     */
    public static String leftPad(String str, int size) {
        return leftPad(str, size, ' ');
    }
    
    /**
     * 右填充字符串到指定长度
     * 
     * @param str     字符串
     * @param size    目标长度
     * @param padChar 填充字符
     * @return 填充后的字符串
     */
    public static String rightPad(String str, int size, char padChar) {
        if (str == null) {
            return null;
        }
        int pads = size - str.length();
        if (pads <= 0) {
            return str;
        }
        return str + repeat(String.valueOf(padChar), pads);
    }
    
    /**
     * 右填充字符串到指定长度（使用空格）
     * 
     * @param str  字符串
     * @param size 目标长度
     * @return 填充后的字符串
     */
    public static String rightPad(String str, int size) {
        return rightPad(str, size, ' ');
    }
    
    /**
     * 居中填充字符串到指定长度
     * 
     * @param str     字符串
     * @param size    目标长度
     * @param padChar 填充字符
     * @return 填充后的字符串
     */
    public static String center(String str, int size, char padChar) {
        if (str == null || size <= 0) {
            return str;
        }
        int strLen = str.length();
        int pads = size - strLen;
        if (pads <= 0) {
            return str;
        }
        str = leftPad(str, strLen + pads / 2, padChar);
        str = rightPad(str, size, padChar);
        return str;
    }
    
    /**
     * 居中填充字符串到指定长度（使用空格）
     * 
     * @param str  字符串
     * @param size 目标长度
     * @return 填充后的字符串
     */
    public static String center(String str, int size) {
        return center(str, size, ' ');
    }
    
    // ==================== 字符串重复 ====================
    
    /**
     * 重复字符串指定次数
     * 
     * @param str    字符串
     * @param repeat 重复次数
     * @return 重复后的字符串
     */
    public static String repeat(String str, int repeat) {
        if (str == null || repeat <= 0) {
            return EMPTY;
        }
        if (repeat == 1) {
            return str;
        }
        
        StringBuilder sb = new StringBuilder(str.length() * repeat);
        for (int i = 0; i < repeat; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    /**
     * 重复字符指定次数
     * 
     * @param ch     字符
     * @param repeat 重复次数
     * @return 重复后的字符串
     */
    public static String repeat(char ch, int repeat) {
        if (repeat <= 0) {
            return EMPTY;
        }
        
        char[] chars = new char[repeat];
        Arrays.fill(chars, ch);
        return new String(chars);
    }
    
    // ==================== 字符串连接 ====================
    
    /**
     * 连接字符串数组
     * 
     * @param strs 字符串数组
     * @return 连接后的字符串
     */
    public static String join(String... strs) {
        return join(strs, EMPTY);
    }
    
    /**
     * 使用分隔符连接字符串数组
     * 
     * @param strs      字符串数组
     * @param separator 分隔符
     * @return 连接后的字符串
     */
    public static String join(String[] strs, String separator) {
        if (strs == null || strs.length == 0) {
            return EMPTY;
        }
        if (separator == null) {
            separator = EMPTY;
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < strs.length; i++) {
            if (i > 0) {
                sb.append(separator);
            }
            if (strs[i] != null) {
                sb.append(strs[i]);
            }
        }
        return sb.toString();
    }
    
    /**
     * 使用分隔符连接集合
     * 
     * @param collection 集合
     * @param separator  分隔符
     * @return 连接后的字符串
     */
    public static String join(Collection<?> collection, String separator) {
        if (collection == null || collection.isEmpty()) {
            return EMPTY;
        }
        if (separator == null) {
            separator = EMPTY;
        }
        
        return collection.stream()
            .map(obj -> obj == null ? EMPTY : obj.toString())
            .collect(Collectors.joining(separator));
    }
    
    /**
     * 连接非空字符串
     * 
     * @param separator 分隔符
     * @param strs      字符串数组
     * @return 连接后的字符串
     */
    public static String joinNonEmpty(String separator, String... strs) {
        if (strs == null || strs.length == 0) {
            return EMPTY;
        }
        
        List<String> nonEmptyStrs = Arrays.stream(strs)
            .filter(StringUtils::isNotEmpty)
            .collect(Collectors.toList());
            
        return join(nonEmptyStrs, separator);
    }
    
    /**
     * 连接非空白字符串
     * 
     * @param separator 分隔符
     * @param strs      字符串数组
     * @return 连接后的字符串
     */
    public static String joinNonBlank(String separator, String... strs) {
        if (strs == null || strs.length == 0) {
            return EMPTY;
        }
        
        List<String> nonBlankStrs = Arrays.stream(strs)
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.toList());
            
        return join(nonBlankStrs, separator);
    }
    
    // ==================== 字符串分割 ====================
    
    /**
     * 分割字符串
     * 
     * @param str       字符串
     * @param separator 分隔符
     * @return 分割后的数组
     */
    public static String[] split(String str, String separator) {
        if (isEmpty(str)) {
            return new String[0];
        }
        if (separator == null) {
            return new String[]{str};
        }
        return str.split(Pattern.quote(separator));
    }
    
    /**
     * 分割字符串并限制结果数量
     * 
     * @param str       字符串
     * @param separator 分隔符
     * @param limit     限制数量
     * @return 分割后的数组
     */
    public static String[] split(String str, String separator, int limit) {
        if (isEmpty(str)) {
            return new String[0];
        }
        if (separator == null) {
            return new String[]{str};
        }
        return str.split(Pattern.quote(separator), limit);
    }
    
    /**
     * 按行分割字符串
     * 
     * @param str 字符串
     * @return 分割后的数组
     */
    public static String[] splitLines(String str) {
        if (isEmpty(str)) {
            return new String[0];
        }
        return str.split("\r?\n");
    }
    
    /**
     * 分割字符串并去除空白
     * 
     * @param str       字符串
     * @param separator 分隔符
     * @return 分割后的列表
     */
    public static List<String> splitAndTrim(String str, String separator) {
        if (isEmpty(str)) {
            return new ArrayList<>();
        }
        
        return Arrays.stream(split(str, separator))
            .map(String::trim)
            .filter(StringUtils::isNotEmpty)
            .collect(Collectors.toList());
    }
    
    // ==================== 字符串替换 ====================
    
    /**
     * 替换字符串中的所有匹配项
     * 
     * @param str         字符串
     * @param searchStr   搜索字符串
     * @param replacement 替换字符串
     * @return 替换后的字符串
     */
    public static String replace(String str, String searchStr, String replacement) {
        if (isEmpty(str) || isEmpty(searchStr)) {
            return str;
        }
        if (replacement == null) {
            replacement = EMPTY;
        }
        return str.replace(searchStr, replacement);
    }
    
    /**
     * 替换字符串中的所有匹配项（忽略大小写）
     * 
     * @param str         字符串
     * @param searchStr   搜索字符串
     * @param replacement 替换字符串
     * @return 替换后的字符串
     */
    public static String replaceIgnoreCase(String str, String searchStr, String replacement) {
        if (isEmpty(str) || isEmpty(searchStr)) {
            return str;
        }
        if (replacement == null) {
            replacement = EMPTY;
        }
        return str.replaceAll("(?i)" + Pattern.quote(searchStr), replacement);
    }
    
    /**
     * 替换字符串中的第一个匹配项
     * 
     * @param str         字符串
     * @param searchStr   搜索字符串
     * @param replacement 替换字符串
     * @return 替换后的字符串
     */
    public static String replaceFirst(String str, String searchStr, String replacement) {
        if (isEmpty(str) || isEmpty(searchStr)) {
            return str;
        }
        if (replacement == null) {
            replacement = EMPTY;
        }
        
        int index = str.indexOf(searchStr);
        if (index == -1) {
            return str;
        }
        
        return str.substring(0, index) + replacement + str.substring(index + searchStr.length());
    }
    
    /**
     * 替换字符串中的最后一个匹配项
     * 
     * @param str         字符串
     * @param searchStr   搜索字符串
     * @param replacement 替换字符串
     * @return 替换后的字符串
     */
    public static String replaceLast(String str, String searchStr, String replacement) {
        if (isEmpty(str) || isEmpty(searchStr)) {
            return str;
        }
        if (replacement == null) {
            replacement = EMPTY;
        }
        
        int index = str.lastIndexOf(searchStr);
        if (index == -1) {
            return str;
        }
        
        return str.substring(0, index) + replacement + str.substring(index + searchStr.length());
    }
    
    // ==================== 字符串查找 ====================
    
    /**
     * 查找字符串中指定子串的位置
     * 
     * @param str       字符串
     * @param searchStr 搜索字符串
     * @return 位置索引，未找到返回-1
     */
    public static int indexOf(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return -1;
        }
        return str.indexOf(searchStr);
    }
    
    /**
     * 查找字符串中指定子串的位置（从指定位置开始）
     * 
     * @param str       字符串
     * @param searchStr 搜索字符串
     * @param startPos  开始位置
     * @return 位置索引，未找到返回-1
     */
    public static int indexOf(String str, String searchStr, int startPos) {
        if (str == null || searchStr == null) {
            return -1;
        }
        return str.indexOf(searchStr, startPos);
    }
    
    /**
     * 查找字符串中指定子串的位置（忽略大小写）
     * 
     * @param str       字符串
     * @param searchStr 搜索字符串
     * @return 位置索引，未找到返回-1
     */
    public static int indexOfIgnoreCase(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return -1;
        }
        return str.toLowerCase().indexOf(searchStr.toLowerCase());
    }
    
    /**
     * 查找字符串中指定子串最后出现的位置
     * 
     * @param str       字符串
     * @param searchStr 搜索字符串
     * @return 位置索引，未找到返回-1
     */
    public static int lastIndexOf(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return -1;
        }
        return str.lastIndexOf(searchStr);
    }
    
    /**
     * 统计子串在字符串中出现的次数
     * 
     * @param str    字符串
     * @param subStr 子串
     * @return 出现次数
     */
    public static int countMatches(String str, String subStr) {
        if (isEmpty(str) || isEmpty(subStr)) {
            return 0;
        }
        
        int count = 0;
        int index = 0;
        while ((index = str.indexOf(subStr, index)) != -1) {
            count++;
            index += subStr.length();
        }
        return count;
    }
    
    // ==================== 字符串包含判断 ====================
    
    /**
     * 判断字符串是否包含指定子串
     * 
     * @param str       字符串
     * @param searchStr 搜索字符串
     * @return 是否包含
     */
    public static boolean contains(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return false;
        }
        return str.contains(searchStr);
    }
    
    /**
     * 判断字符串是否包含指定子串（忽略大小写）
     * 
     * @param str       字符串
     * @param searchStr 搜索字符串
     * @return 是否包含
     */
    public static boolean containsIgnoreCase(String str, String searchStr) {
        if (str == null || searchStr == null) {
            return false;
        }
        return str.toLowerCase().contains(searchStr.toLowerCase());
    }
    
    /**
     * 判断字符串是否包含任意一个子串
     * 
     * @param str        字符串
     * @param searchStrs 搜索字符串数组
     * @return 是否包含任意一个
     */
    public static boolean containsAny(String str, String... searchStrs) {
        if (isEmpty(str) || searchStrs == null || searchStrs.length == 0) {
            return false;
        }
        
        for (String searchStr : searchStrs) {
            if (contains(str, searchStr)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 判断字符串是否包含所有子串
     * 
     * @param str        字符串
     * @param searchStrs 搜索字符串数组
     * @return 是否包含所有
     */
    public static boolean containsAll(String str, String... searchStrs) {
        if (isEmpty(str) || searchStrs == null || searchStrs.length == 0) {
            return false;
        }
        
        for (String searchStr : searchStrs) {
            if (!contains(str, searchStr)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 判断字符串是否只包含数字
     * 
     * @param str 字符串
     * @return 是否只包含数字
     */
    public static boolean isNumeric(String str) {
        if (isEmpty(str)) {
            return false;
        }
        return str.chars().allMatch(Character::isDigit);
    }
    
    /**
     * 判断字符串是否只包含字母
     * 
     * @param str 字符串
     * @return 是否只包含字母
     */
    public static boolean isAlpha(String str) {
        if (isEmpty(str)) {
            return false;
        }
        return str.chars().allMatch(Character::isLetter);
    }
    
    /**
     * 判断字符串是否只包含字母和数字
     * 
     * @param str 字符串
     * @return 是否只包含字母和数字
     */
    public static boolean isAlphanumeric(String str) {
        if (isEmpty(str)) {
            return false;
        }
        return str.chars().allMatch(Character::isLetterOrDigit);
    }
    
    /**
     * 判断字符串是否只包含空白字符
     * 
     * @param str 字符串
     * @return 是否只包含空白字符
     */
    public static boolean isWhitespace(String str) {
        if (isEmpty(str)) {
            return false;
        }
        return str.chars().allMatch(Character::isWhitespace);
    }
    
    // ==================== 字符串比较 ====================
    
    /**
     * 安全的字符串比较
     * 
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 比较结果
     */
    public static int compare(String str1, String str2) {
        if (str1 == str2) {
            return 0;
        }
        if (str1 == null) {
            return -1;
        }
        if (str2 == null) {
            return 1;
        }
        return str1.compareTo(str2);
    }
    
    /**
     * 安全的字符串比较（忽略大小写）
     * 
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 比较结果
     */
    public static int compareIgnoreCase(String str1, String str2) {
        if (str1 == str2) {
            return 0;
        }
        if (str1 == null) {
            return -1;
        }
        if (str2 == null) {
            return 1;
        }
        return str1.compareToIgnoreCase(str2);
    }
    
    /**
     * 判断两个字符串是否相等
     * 
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 是否相等
     */
    public static boolean equals(String str1, String str2) {
        return Objects.equals(str1, str2);
    }
    
    /**
     * 判断两个字符串是否相等（忽略大小写）
     * 
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 是否相等
     */
    public static boolean equalsIgnoreCase(String str1, String str2) {
        if (str1 == str2) {
            return true;
        }
        if (str1 == null || str2 == null) {
            return false;
        }
        return str1.equalsIgnoreCase(str2);
    }
    
    /**
     * 判断字符串是否以指定前缀开始
     * 
     * @param str    字符串
     * @param prefix 前缀
     * @return 是否以指定前缀开始
     */
    public static boolean startsWith(String str, String prefix) {
        if (str == null || prefix == null) {
            return false;
        }
        return str.startsWith(prefix);
    }
    
    /**
     * 判断字符串是否以指定前缀开始（忽略大小写）
     * 
     * @param str    字符串
     * @param prefix 前缀
     * @return 是否以指定前缀开始
     */
    public static boolean startsWithIgnoreCase(String str, String prefix) {
        if (str == null || prefix == null) {
            return false;
        }
        return str.toLowerCase().startsWith(prefix.toLowerCase());
    }
    
    /**
     * 判断字符串是否以指定后缀结束
     * 
     * @param str    字符串
     * @param suffix 后缀
     * @return 是否以指定后缀结束
     */
    public static boolean endsWith(String str, String suffix) {
        if (str == null || suffix == null) {
            return false;
        }
        return str.endsWith(suffix);
    }
    
    /**
     * 判断字符串是否以指定后缀结束（忽略大小写）
     * 
     * @param str    字符串
     * @param suffix 后缀
     * @return 是否以指定后缀结束
     */
    public static boolean endsWithIgnoreCase(String str, String suffix) {
        if (str == null || suffix == null) {
            return false;
        }
        return str.toLowerCase().endsWith(suffix.toLowerCase());
    }
    
    // ==================== 字符串转换 ====================
    
    /**
     * 转换为大写
     * 
     * @param str 字符串
     * @return 大写字符串
     */
    public static String upperCase(String str) {
        if (str == null) {
            return null;
        }
        return str.toUpperCase();
    }
    
    /**
     * 转换为小写
     * 
     * @param str 字符串
     * @return 小写字符串
     */
    public static String lowerCase(String str) {
        if (str == null) {
            return null;
        }
        return str.toLowerCase();
    }
    
    /**
     * 首字母大写
     * 
     * @param str 字符串
     * @return 首字母大写的字符串
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
    
    /**
     * 首字母小写
     * 
     * @param str 字符串
     * @return 首字母小写的字符串
     */
    public static String uncapitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return Character.toLowerCase(str.charAt(0)) + str.substring(1);
    }
    
    /**
     * 交换大小写
     * 
     * @param str 字符串
     * @return 交换大小写后的字符串
     */
    public static String swapCase(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        StringBuilder sb = new StringBuilder(str.length());
        for (char c : str.toCharArray()) {
            if (Character.isUpperCase(c)) {
                sb.append(Character.toLowerCase(c));
            } else if (Character.isLowerCase(c)) {
                sb.append(Character.toUpperCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
    
    /**
     * 转换为驼峰命名
     * 
     * @param str       字符串
     * @param delimiter 分隔符
     * @return 驼峰命名字符串
     */
    public static String toCamelCase(String str, String delimiter) {
        if (isEmpty(str)) {
            return str;
        }
        
        String[] words = split(str.toLowerCase(), delimiter);
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < words.length; i++) {
            if (i == 0) {
                sb.append(words[i]);
            } else {
                sb.append(capitalize(words[i]));
            }
        }
        
        return sb.toString();
    }
    
    /**
     * 转换为帕斯卡命名
     * 
     * @param str       字符串
     * @param delimiter 分隔符
     * @return 帕斯卡命名字符串
     */
    public static String toPascalCase(String str, String delimiter) {
        if (isEmpty(str)) {
            return str;
        }
        
        String[] words = split(str.toLowerCase(), delimiter);
        StringBuilder sb = new StringBuilder();
        
        for (String word : words) {
            sb.append(capitalize(word));
        }
        
        return sb.toString();
    }
    
    /**
     * 转换为蛇形命名
     * 
     * @param str 字符串
     * @return 蛇形命名字符串
     */
    public static String toSnakeCase(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        return str.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
    
    /**
     * 转换为短横线命名
     * 
     * @param str 字符串
     * @return 短横线命名字符串
     */
    public static String toKebabCase(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        return str.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase();
    }
    
    // ==================== 字符串反转 ====================
    
    /**
     * 反转字符串
     * 
     * @param str 字符串
     * @return 反转后的字符串
     */
    public static String reverse(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return new StringBuilder(str).reverse().toString();
    }
    
    /**
     * 反转字符串中的单词顺序
     * 
     * @param str 字符串
     * @return 反转单词顺序后的字符串
     */
    public static String reverseWords(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        String[] words = str.trim().split("\\s+");
        Collections.reverse(Arrays.asList(words));
        return join(words, SPACE);
    }
    
    // ==================== 字符串掩码 ====================
    
    /**
     * 掩码字符串
     * 
     * @param str        字符串
     * @param start      开始位置
     * @param end        结束位置
     * @param maskChar   掩码字符
     * @return 掩码后的字符串
     */
    public static String mask(String str, int start, int end, String maskChar) {
        if (isEmpty(str) || start < 0 || end > str.length() || start >= end) {
            return str;
        }
        
        if (maskChar == null) {
            maskChar = DEFAULT_MASK_CHAR;
        }
        
        StringBuilder sb = new StringBuilder(str);
        for (int i = start; i < end; i++) {
            sb.setCharAt(i, maskChar.charAt(0));
        }
        
        return sb.toString();
    }
    
    /**
     * 掩码手机号
     * 
     * @param mobile 手机号
     * @return 掩码后的手机号
     */
    public static String maskMobile(String mobile) {
        if (isEmpty(mobile) || mobile.length() != 11) {
            return mobile;
        }
        return mask(mobile, 3, 7, DEFAULT_MASK_CHAR);
    }
    
    /**
     * 掩码邮箱
     * 
     * @param email 邮箱
     * @return 掩码后的邮箱
     */
    public static String maskEmail(String email) {
        if (isEmpty(email) || !email.contains("@")) {
            return email;
        }
        
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        
        String username = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        
        if (username.length() <= 2) {
            return email;
        }
        
        String maskedUsername = username.charAt(0) + 
            repeat(DEFAULT_MASK_CHAR, username.length() - 2) + 
            username.charAt(username.length() - 1);
        
        return maskedUsername + domain;
    }
    
    /**
     * 掩码身份证号
     * 
     * @param idCard 身份证号
     * @return 掩码后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (isEmpty(idCard) || idCard.length() < 8) {
            return idCard;
        }
        return mask(idCard, 4, idCard.length() - 4, DEFAULT_MASK_CHAR);
    }
    
    /**
     * 掩码银行卡号
     * 
     * @param bankCard 银行卡号
     * @return 掩码后的银行卡号
     */
    public static String maskBankCard(String bankCard) {
        if (isEmpty(bankCard) || bankCard.length() < 8) {
            return bankCard;
        }
        return mask(bankCard, 4, bankCard.length() - 4, DEFAULT_MASK_CHAR);
    }
    
    // ==================== 字符串统计 ====================
    
    /**
     * 获取字符串统计信息
     * 
     * @param str 字符串
     * @return 统计信息
     */
    public static StringStatistics getStatistics(String str) {
        return new StringStatistics(str);
    }
    
    /**
     * 获取字符串长度（安全）
     * 
     * @param str 字符串
     * @return 长度
     */
    public static int length(String str) {
        return str == null ? 0 : str.length();
    }
    
    /**
     * 获取字符串字节长度
     * 
     * @param str 字符串
     * @return 字节长度
     */
    public static int byteLength(String str) {
        if (str == null) {
            return 0;
        }
        return str.getBytes(StandardCharsets.UTF_8).length;
    }
    
    /**
     * 计算字符串显示宽度（中文字符算2个宽度）
     * 
     * @param str 字符串
     * @return 显示宽度
     */
    public static int displayWidth(String str) {
        if (isEmpty(str)) {
            return 0;
        }
        
        int width = 0;
        for (char c : str.toCharArray()) {
            if (isChinese(c)) {
                width += 2;
            } else {
                width += 1;
            }
        }
        return width;
    }
    
    /**
     * 判断字符是否为中文字符
     * 
     * @param c 字符
     * @return 是否为中文字符
     */
    public static boolean isChinese(char c) {
        return c >= 0x4E00 && c <= 0x9FFF;
    }
    
    /**
     * 判断字符串是否包含中文字符
     * 
     * @param str 字符串
     * @return 是否包含中文字符
     */
    public static boolean containsChinese(String str) {
        if (isEmpty(str)) {
            return false;
        }
        return str.chars().anyMatch(c -> isChinese((char) c));
    }
    
    // ==================== 字符串相似度 ====================
    
    /**
     * 计算两个字符串的编辑距离（Levenshtein距离）
     * 
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 编辑距离
     */
    public static int editDistance(String str1, String str2) {
        if (str1 == null) str1 = EMPTY;
        if (str2 == null) str2 = EMPTY;
        
        int len1 = str1.length();
        int len2 = str2.length();
        
        int[][] dp = new int[len1 + 1][len2 + 1];
        
        for (int i = 0; i <= len1; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= len2; j++) {
            dp[0][j] = j;
        }
        
        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]), dp[i - 1][j - 1]) + 1;
                }
            }
        }
        
        return dp[len1][len2];
    }
    
    /**
     * 计算两个字符串的相似度
     * 
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 相似度结果
     */
    public static SimilarityResult similarity(String str1, String str2) {
        if (str1 == null) str1 = EMPTY;
        if (str2 == null) str2 = EMPTY;
        
        if (str1.equals(str2)) {
            return new SimilarityResult(1.0, 0);
        }
        
        int maxLen = Math.max(str1.length(), str2.length());
        if (maxLen == 0) {
            return new SimilarityResult(1.0, 0);
        }
        
        int editDist = editDistance(str1, str2);
        double similarity = 1.0 - (double) editDist / maxLen;
        
        return new SimilarityResult(similarity, editDist);
    }
    
    // ==================== 正则表达式工具 ====================
    
    /**
     * 获取编译后的正则表达式模式（带缓存）
     * 
     * @param regex 正则表达式
     * @return 编译后的模式
     */
    public static Pattern getPattern(String regex) {
        return PATTERN_CACHE.computeIfAbsent(regex, Pattern::compile);
    }
    
    /**
     * 判断字符串是否匹配正则表达式
     * 
     * @param str   字符串
     * @param regex 正则表达式
     * @return 是否匹配
     */
    public static boolean matches(String str, String regex) {
        if (str == null || regex == null) {
            return false;
        }
        return getPattern(regex).matcher(str).matches();
    }
    
    /**
     * 查找字符串中匹配正则表达式的部分
     * 
     * @param str   字符串
     * @param regex 正则表达式
     * @return 匹配的字符串列表
     */
    public static List<String> findAll(String str, String regex) {
        if (isEmpty(str) || isEmpty(regex)) {
            return new ArrayList<>();
        }
        
        List<String> matches = new ArrayList<>();
        Matcher matcher = getPattern(regex).matcher(str);
        while (matcher.find()) {
            matches.add(matcher.group());
        }
        return matches;
    }
    
    /**
     * 使用正则表达式替换字符串
     * 
     * @param str         字符串
     * @param regex       正则表达式
     * @param replacement 替换字符串
     * @return 替换后的字符串
     */
    public static String replaceByRegex(String str, String regex, String replacement) {
        if (isEmpty(str) || isEmpty(regex)) {
            return str;
        }
        if (replacement == null) {
            replacement = EMPTY;
        }
        return getPattern(regex).matcher(str).replaceAll(replacement);
    }
    
    // ==================== 随机字符串生成 ====================
    
    /**
     * 生成随机字符串
     * 
     * @param length 长度
     * @param chars  字符集
     * @return 随机字符串
     */
    public static String random(int length, String chars) {
        if (length <= 0 || isEmpty(chars)) {
            return EMPTY;
        }
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 生成随机数字字符串
     * 
     * @param length 长度
     * @return 随机数字字符串
     */
    public static String randomNumeric(int length) {
        return random(length, DIGITS);
    }
    
    /**
     * 生成随机字母字符串
     * 
     * @param length 长度
     * @return 随机字母字符串
     */
    public static String randomAlpha(int length) {
        return random(length, LETTERS);
    }
    
    /**
     * 生成随机字母数字字符串
     * 
     * @param length 长度
     * @return 随机字母数字字符串
     */
    public static String randomAlphanumeric(int length) {
        return random(length, ALPHANUMERIC);
    }
    
    // ==================== 字符串编码处理 ====================
    
    /**
     * 字符串标准化（去除重音符号等）
     * 
     * @param str 字符串
     * @return 标准化后的字符串
     */
    public static String normalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return Normalizer.normalize(str, Normalizer.Form.NFD)
            .replaceAll("[^\\p{ASCII}]", EMPTY);
    }
    
    /**
     * 转义HTML特殊字符
     * 
     * @param str 字符串
     * @return 转义后的字符串
     */
    public static String escapeHtml(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return str.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
    
    /**
     * 反转义HTML特殊字符
     * 
     * @param str 字符串
     * @return 反转义后的字符串
     */
    public static String unescapeHtml(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return str.replace("&amp;", "&")
                  .replace("&lt;", "<")
                  .replace("&gt;", ">")
                  .replace("&quot;", "\"")
                  .replace("&#39;", "'");
    }
    
    /**
     * 转义SQL特殊字符
     * 
     * @param str 字符串
     * @return 转义后的字符串
     */
    public static String escapeSql(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return str.replace("'", "''");
    }
    
    // ==================== 业务相关方法 ====================
    
    /**
     * 生成商品编码
     * 
     * @param categoryCode 分类编码
     * @param sequence     序号
     * @return 商品编码
     */
    public static String generateProductCode(String categoryCode, long sequence) {
        return String.format("%s%08d", defaultIfEmpty(categoryCode, "PRD"), sequence);
    }
    
    /**
     * 生成订单号
     * 
     * @param prefix   前缀
     * @param sequence 序号
     * @return 订单号
     */
    public static String generateOrderNo(String prefix, long sequence) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        return String.format("%s%s%06d", defaultIfEmpty(prefix, "ORD"), timestamp, sequence % 1000000);
    }
    
    /**
     * 生成用户编号
     * 
     * @param sequence 序号
     * @return 用户编号
     */
    public static String generateUserNo(long sequence) {
        return String.format("U%010d", sequence);
    }
    
    /**
     * 生成优惠券代码
     * 
     * @param type     类型
     * @param sequence 序号
     * @return 优惠券代码
     */
    public static String generateCouponCode(String type, long sequence) {
        String randomPart = randomAlphanumeric(6).toUpperCase();
        return String.format("%s%s%04d", defaultIfEmpty(type, "CPN"), randomPart, sequence % 10000);
    }
    
    /**
     * 格式化金额显示
     * 
     * @param amount 金额（分）
     * @return 格式化后的金额字符串
     */
    public static String formatAmount(Long amount) {
        if (amount == null) {
            return "0.00";
        }
        return String.format("%.2f", amount / 100.0);
    }
    
    /**
     * 格式化文件大小
     * 
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小字符串
     */
    public static String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024 * 1024));
        }
    }
    
    /**
     * 清理缓存
     */
    public static void clearCache() {
        PATTERN_CACHE.clear();
        log.info("StringUtils缓存已清理");
    }
    
    /**
     * 获取缓存统计信息
     * 
     * @return 缓存统计信息
     */
    public static String getCacheInfo() {
        return String.format("正则表达式缓存: %d个模式", PATTERN_CACHE.size());
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        log.info("StringUtils工具类初始化完成");
    }
    
    // ==================== 私有构造方法 ====================
    
    /**
     * 私有构造方法，防止实例化
     */
    private StringUtils() {
        throw new UnsupportedOperationException("StringUtils是工具类，不能被实例化");
    }
}