package com.ecommerce.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 验证工具类
 * 提供常用的数据验证功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class ValidationUtils {
    
    private static final Logger log = LoggerFactory.getLogger(ValidationUtils.class);
    
    // ==================== 常量定义 ====================
    
    /** 邮箱正则表达式 */
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    
    /** 手机号正则表达式（中国大陆） */
    private static final String MOBILE_REGEX = "^1[3-9]\\d{9}$";
    
    /** 固定电话正则表达式 */
    private static final String PHONE_REGEX = "^0\\d{2,3}-?\\d{7,8}$";
    
    /** 身份证号正则表达式（18位） */
    private static final String ID_CARD_REGEX = "^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";
    
    /** 银行卡号正则表达式 */
    private static final String BANK_CARD_REGEX = "^[1-9]\\d{12,19}$";
    
    /** 中文姓名正则表达式 */
    private static final String CHINESE_NAME_REGEX = "^[\\u4e00-\\u9fa5]{2,10}$";
    
    /** 英文姓名正则表达式 */
    private static final String ENGLISH_NAME_REGEX = "^[a-zA-Z\\s]{2,50}$";
    
    /** 用户名正则表达式（字母、数字、下划线） */
    private static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{3,20}$";
    
    /** 密码正则表达式（至少8位，包含字母和数字） */
    private static final String PASSWORD_REGEX = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$";
    
    /** 强密码正则表达式（至少8位，包含大小写字母、数字和特殊字符） */
    private static final String STRONG_PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
    
    /** URL正则表达式 */
    private static final String URL_REGEX = "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$";
    
    /** IP地址正则表达式 */
    private static final String IP_REGEX = "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$";
    
    /** 邮政编码正则表达式（中国） */
    private static final String POSTAL_CODE_REGEX = "^[1-9]\\d{5}$";
    
    /** QQ号正则表达式 */
    private static final String QQ_REGEX = "^[1-9]\\d{4,10}$";
    
    /** 微信号正则表达式 */
    private static final String WECHAT_REGEX = "^[a-zA-Z][a-zA-Z0-9_-]{5,19}$";
    
    /** 车牌号正则表达式 */
    private static final String LICENSE_PLATE_REGEX = "^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{4}[A-Z0-9挂学警港澳]$";
    
    /** 统一社会信用代码正则表达式 */
    private static final String SOCIAL_CREDIT_CODE_REGEX = "^[0-9A-HJ-NPQRTUWXY]{2}\\d{6}[0-9A-HJ-NPQRTUWXY]{10}$";
    
    /** 身份证号校验位 */
    private static final char[] ID_CARD_CHECK_CODES = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
    
    /** 身份证号权重 */
    private static final int[] ID_CARD_WEIGHTS = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    
    // ==================== 正则模式缓存 ====================
    
    /** 正则模式缓存 */
    private static final Map<String, Pattern> PATTERN_CACHE = new ConcurrentHashMap<>();
    
    // ==================== 内部类 ====================
    
    /**
     * 验证结果
     */
    public static class ValidationResult {
        /** 是否有效 */
        private final boolean valid;
        /** 错误信息 */
        private final String message;
        /** 错误代码 */
        private final String code;
        
        public ValidationResult(boolean valid, String message, String code) {
            this.valid = valid;
            this.message = message;
            this.code = code;
        }
        
        public static ValidationResult success() {
            return new ValidationResult(true, null, null);
        }
        
        public static ValidationResult failure(String message) {
            return new ValidationResult(false, message, null);
        }
        
        public static ValidationResult failure(String message, String code) {
            return new ValidationResult(false, message, code);
        }
        
        // getter方法
        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
        public String getCode() { return code; }
    }
    
    /**
     * 密码强度等级
     */
    public enum PasswordStrength {
        WEAK("弱", 1),
        MEDIUM("中等", 2),
        STRONG("强", 3),
        VERY_STRONG("很强", 4);
        
        private final String description;
        private final int level;
        
        PasswordStrength(String description, int level) {
            this.description = description;
            this.level = level;
        }
        
        public String getDescription() { return description; }
        public int getLevel() { return level; }
    }
    
    /**
     * 密码强度结果
     */
    public static class PasswordStrengthResult {
        /** 强度等级 */
        private final PasswordStrength strength;
        /** 得分 */
        private final int score;
        /** 建议 */
        private final List<String> suggestions;
        
        public PasswordStrengthResult(PasswordStrength strength, int score, List<String> suggestions) {
            this.strength = strength;
            this.score = score;
            this.suggestions = suggestions;
        }
        
        // getter方法
        public PasswordStrength getStrength() { return strength; }
        public int getScore() { return score; }
        public List<String> getSuggestions() { return suggestions; }
    }
    
    // ==================== 基础验证方法 ====================
    
    /**
     * 验证是否为空
     * 
     * @param value 值
     * @return 是否为空
     */
    public static boolean isEmpty(Object value) {
        if (value == null) {
            return true;
        }
        
        if (value instanceof String) {
            return StringUtils.isEmpty((String) value);
        }
        
        if (value instanceof Collection) {
            return ((Collection<?>) value).isEmpty();
        }
        
        if (value instanceof Map) {
            return ((Map<?, ?>) value).isEmpty();
        }
        
        if (value.getClass().isArray()) {
            return ((Object[]) value).length == 0;
        }
        
        return false;
    }
    
    /**
     * 验证是否不为空
     * 
     * @param value 值
     * @return 是否不为空
     */
    public static boolean isNotEmpty(Object value) {
        return !isEmpty(value);
    }
    
    /**
     * 验证是否为空白
     * 
     * @param value 值
     * @return 是否为空白
     */
    public static boolean isBlank(String value) {
        return StringUtils.isBlank(value);
    }
    
    /**
     * 验证是否不为空白
     * 
     * @param value 值
     * @return 是否不为空白
     */
    public static boolean isNotBlank(String value) {
        return StringUtils.isNotBlank(value);
    }
    
    // ==================== 正则验证方法 ====================
    
    /**
     * 正则表达式验证
     * 
     * @param value 值
     * @param regex 正则表达式
     * @return 是否匹配
     */
    public static boolean matches(String value, String regex) {
        if (StringUtils.isEmpty(value) || StringUtils.isEmpty(regex)) {
            return false;
        }
        
        try {
            Pattern pattern = PATTERN_CACHE.computeIfAbsent(regex, Pattern::compile);
            return pattern.matcher(value).matches();
        } catch (Exception e) {
            log.error("正则表达式验证失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    // ==================== 邮箱验证 ====================
    
    /**
     * 验证邮箱格式
     * 
     * @param email 邮箱
     * @return 是否有效
     */
    public static boolean isValidEmail(String email) {
        return matches(email, EMAIL_REGEX);
    }
    
    /**
     * 验证邮箱格式（详细结果）
     * 
     * @param email 邮箱
     * @return 验证结果
     */
    public static ValidationResult validateEmail(String email) {
        if (StringUtils.isEmpty(email)) {
            return ValidationResult.failure("邮箱不能为空", "EMAIL_EMPTY");
        }
        
        if (!isValidEmail(email)) {
            return ValidationResult.failure("邮箱格式不正确", "EMAIL_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    // ==================== 手机号验证 ====================
    
    /**
     * 验证手机号格式
     * 
     * @param mobile 手机号
     * @return 是否有效
     */
    public static boolean isValidMobile(String mobile) {
        return matches(mobile, MOBILE_REGEX);
    }
    
    /**
     * 验证手机号格式（详细结果）
     * 
     * @param mobile 手机号
     * @return 验证结果
     */
    public static ValidationResult validateMobile(String mobile) {
        if (StringUtils.isEmpty(mobile)) {
            return ValidationResult.failure("手机号不能为空", "MOBILE_EMPTY");
        }
        
        if (!isValidMobile(mobile)) {
            return ValidationResult.failure("手机号格式不正确", "MOBILE_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 验证固定电话格式
     * 
     * @param phone 固定电话
     * @return 是否有效
     */
    public static boolean isValidPhone(String phone) {
        return matches(phone, PHONE_REGEX);
    }
    
    // ==================== 身份证验证 ====================
    
    /**
     * 验证身份证号格式
     * 
     * @param idCard 身份证号
     * @return 是否有效
     */
    public static boolean isValidIdCard(String idCard) {
        if (!matches(idCard, ID_CARD_REGEX)) {
            return false;
        }
        
        // 验证校验位
        return validateIdCardChecksum(idCard);
    }
    
    /**
     * 验证身份证号格式（详细结果）
     * 
     * @param idCard 身份证号
     * @return 验证结果
     */
    public static ValidationResult validateIdCard(String idCard) {
        if (StringUtils.isEmpty(idCard)) {
            return ValidationResult.failure("身份证号不能为空", "ID_CARD_EMPTY");
        }
        
        if (!matches(idCard, ID_CARD_REGEX)) {
            return ValidationResult.failure("身份证号格式不正确", "ID_CARD_FORMAT_INVALID");
        }
        
        if (!validateIdCardChecksum(idCard)) {
            return ValidationResult.failure("身份证号校验位不正确", "ID_CARD_CHECKSUM_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 验证身份证号校验位
     * 
     * @param idCard 身份证号
     * @return 是否有效
     */
    private static boolean validateIdCardChecksum(String idCard) {
        if (idCard.length() != 18) {
            return false;
        }
        
        try {
            int sum = 0;
            for (int i = 0; i < 17; i++) {
                sum += Character.getNumericValue(idCard.charAt(i)) * ID_CARD_WEIGHTS[i];
            }
            
            char checkCode = ID_CARD_CHECK_CODES[sum % 11];
            char lastChar = Character.toUpperCase(idCard.charAt(17));
            
            return checkCode == lastChar;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 从身份证号获取出生日期
     * 
     * @param idCard 身份证号
     * @return 出生日期
     */
    public static LocalDate getBirthDateFromIdCard(String idCard) {
        if (!isValidIdCard(idCard)) {
            return null;
        }
        
        try {
            String birthStr = idCard.substring(6, 14);
            return LocalDate.parse(birthStr, DateTimeFormatter.ofPattern("yyyyMMdd"));
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 从身份证号获取性别
     * 
     * @param idCard 身份证号
     * @return 性别（1-男，0-女）
     */
    public static Integer getGenderFromIdCard(String idCard) {
        if (!isValidIdCard(idCard)) {
            return null;
        }
        
        try {
            int genderCode = Character.getNumericValue(idCard.charAt(16));
            return genderCode % 2; // 奇数为男，偶数为女
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 从身份证号获取年龄
     * 
     * @param idCard 身份证号
     * @return 年龄
     */
    public static Integer getAgeFromIdCard(String idCard) {
        LocalDate birthDate = getBirthDateFromIdCard(idCard);
        if (birthDate == null) {
            return null;
        }
        
        return DateTimeUtils.calculateAge(birthDate);
    }
    
    // ==================== 银行卡验证 ====================
    
    /**
     * 验证银行卡号格式
     * 
     * @param bankCard 银行卡号
     * @return 是否有效
     */
    public static boolean isValidBankCard(String bankCard) {
        if (!matches(bankCard, BANK_CARD_REGEX)) {
            return false;
        }
        
        // Luhn算法验证
        return validateBankCardLuhn(bankCard);
    }
    
    /**
     * 验证银行卡号格式（详细结果）
     * 
     * @param bankCard 银行卡号
     * @return 验证结果
     */
    public static ValidationResult validateBankCard(String bankCard) {
        if (StringUtils.isEmpty(bankCard)) {
            return ValidationResult.failure("银行卡号不能为空", "BANK_CARD_EMPTY");
        }
        
        if (!matches(bankCard, BANK_CARD_REGEX)) {
            return ValidationResult.failure("银行卡号格式不正确", "BANK_CARD_FORMAT_INVALID");
        }
        
        if (!validateBankCardLuhn(bankCard)) {
            return ValidationResult.failure("银行卡号校验失败", "BANK_CARD_LUHN_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Luhn算法验证银行卡号
     * 
     * @param bankCard 银行卡号
     * @return 是否有效
     */
    private static boolean validateBankCardLuhn(String bankCard) {
        try {
            int sum = 0;
            boolean alternate = false;
            
            for (int i = bankCard.length() - 1; i >= 0; i--) {
                int digit = Character.getNumericValue(bankCard.charAt(i));
                
                if (alternate) {
                    digit *= 2;
                    if (digit > 9) {
                        digit = (digit % 10) + 1;
                    }
                }
                
                sum += digit;
                alternate = !alternate;
            }
            
            return sum % 10 == 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    // ==================== 姓名验证 ====================
    
    /**
     * 验证中文姓名
     * 
     * @param name 姓名
     * @return 是否有效
     */
    public static boolean isValidChineseName(String name) {
        return matches(name, CHINESE_NAME_REGEX);
    }
    
    /**
     * 验证英文姓名
     * 
     * @param name 姓名
     * @return 是否有效
     */
    public static boolean isValidEnglishName(String name) {
        return matches(name, ENGLISH_NAME_REGEX);
    }
    
    /**
     * 验证姓名格式（详细结果）
     * 
     * @param name 姓名
     * @return 验证结果
     */
    public static ValidationResult validateName(String name) {
        if (StringUtils.isEmpty(name)) {
            return ValidationResult.failure("姓名不能为空", "NAME_EMPTY");
        }
        
        if (isValidChineseName(name) || isValidEnglishName(name)) {
            return ValidationResult.success();
        }
        
        return ValidationResult.failure("姓名格式不正确", "NAME_INVALID");
    }
    
    // ==================== 用户名验证 ====================
    
    /**
     * 验证用户名格式
     * 
     * @param username 用户名
     * @return 是否有效
     */
    public static boolean isValidUsername(String username) {
        return matches(username, USERNAME_REGEX);
    }
    
    /**
     * 验证用户名格式（详细结果）
     * 
     * @param username 用户名
     * @return 验证结果
     */
    public static ValidationResult validateUsername(String username) {
        if (StringUtils.isEmpty(username)) {
            return ValidationResult.failure("用户名不能为空", "USERNAME_EMPTY");
        }
        
        if (username.length() < 3) {
            return ValidationResult.failure("用户名长度不能少于3位", "USERNAME_TOO_SHORT");
        }
        
        if (username.length() > 20) {
            return ValidationResult.failure("用户名长度不能超过20位", "USERNAME_TOO_LONG");
        }
        
        if (!isValidUsername(username)) {
            return ValidationResult.failure("用户名只能包含字母、数字和下划线", "USERNAME_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    // ==================== 密码验证 ====================
    
    /**
     * 验证密码格式
     * 
     * @param password 密码
     * @return 是否有效
     */
    public static boolean isValidPassword(String password) {
        return matches(password, PASSWORD_REGEX);
    }
    
    /**
     * 验证强密码格式
     * 
     * @param password 密码
     * @return 是否有效
     */
    public static boolean isValidStrongPassword(String password) {
        return matches(password, STRONG_PASSWORD_REGEX);
    }
    
    /**
     * 验证密码格式（详细结果）
     * 
     * @param password 密码
     * @return 验证结果
     */
    public static ValidationResult validatePassword(String password) {
        if (StringUtils.isEmpty(password)) {
            return ValidationResult.failure("密码不能为空", "PASSWORD_EMPTY");
        }
        
        if (password.length() < 8) {
            return ValidationResult.failure("密码长度不能少于8位", "PASSWORD_TOO_SHORT");
        }
        
        if (!isValidPassword(password)) {
            return ValidationResult.failure("密码必须包含字母和数字", "PASSWORD_WEAK");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 检查密码强度
     * 
     * @param password 密码
     * @return 密码强度结果
     */
    public static PasswordStrengthResult checkPasswordStrength(String password) {
        if (StringUtils.isEmpty(password)) {
            return new PasswordStrengthResult(PasswordStrength.WEAK, 0, 
                Arrays.asList("密码不能为空"));
        }
        
        int score = 0;
        List<String> suggestions = new ArrayList<>();
        
        // 长度检查
        if (password.length() >= 8) {
            score += 20;
        } else {
            suggestions.add("密码长度至少8位");
        }
        
        if (password.length() >= 12) {
            score += 10;
        }
        
        // 包含小写字母
        if (password.matches(".*[a-z].*")) {
            score += 15;
        } else {
            suggestions.add("包含小写字母");
        }
        
        // 包含大写字母
        if (password.matches(".*[A-Z].*")) {
            score += 15;
        } else {
            suggestions.add("包含大写字母");
        }
        
        // 包含数字
        if (password.matches(".*\\d.*")) {
            score += 15;
        } else {
            suggestions.add("包含数字");
        }
        
        // 包含特殊字符
        if (password.matches(".*[@$!%*?&].*")) {
            score += 15;
        } else {
            suggestions.add("包含特殊字符(@$!%*?&)");
        }
        
        // 无重复字符
        if (!hasRepeatingCharacters(password)) {
            score += 10;
        } else {
            suggestions.add("避免重复字符");
        }
        
        // 确定强度等级
        PasswordStrength strength;
        if (score >= 80) {
            strength = PasswordStrength.VERY_STRONG;
        } else if (score >= 60) {
            strength = PasswordStrength.STRONG;
        } else if (score >= 40) {
            strength = PasswordStrength.MEDIUM;
        } else {
            strength = PasswordStrength.WEAK;
        }
        
        return new PasswordStrengthResult(strength, score, suggestions);
    }
    
    /**
     * 检查密码是否有重复字符
     * 
     * @param password 密码
     * @return 是否有重复字符
     */
    private static boolean hasRepeatingCharacters(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) && 
                password.charAt(i) == password.charAt(i + 2)) {
                return true;
            }
        }
        return false;
    }
    
    // ==================== 网络相关验证 ====================
    
    /**
     * 验证URL格式
     * 
     * @param url URL
     * @return 是否有效
     */
    public static boolean isValidUrl(String url) {
        return matches(url, URL_REGEX);
    }
    
    /**
     * 验证IP地址格式
     * 
     * @param ip IP地址
     * @return 是否有效
     */
    public static boolean isValidIp(String ip) {
        return matches(ip, IP_REGEX);
    }
    
    // ==================== 其他验证 ====================
    
    /**
     * 验证邮政编码
     * 
     * @param postalCode 邮政编码
     * @return 是否有效
     */
    public static boolean isValidPostalCode(String postalCode) {
        return matches(postalCode, POSTAL_CODE_REGEX);
    }
    
    /**
     * 验证QQ号
     * 
     * @param qq QQ号
     * @return 是否有效
     */
    public static boolean isValidQQ(String qq) {
        return matches(qq, QQ_REGEX);
    }
    
    /**
     * 验证微信号
     * 
     * @param wechat 微信号
     * @return 是否有效
     */
    public static boolean isValidWechat(String wechat) {
        return matches(wechat, WECHAT_REGEX);
    }
    
    /**
     * 验证车牌号
     * 
     * @param licensePlate 车牌号
     * @return 是否有效
     */
    public static boolean isValidLicensePlate(String licensePlate) {
        return matches(licensePlate, LICENSE_PLATE_REGEX);
    }
    
    /**
     * 验证统一社会信用代码
     * 
     * @param socialCreditCode 统一社会信用代码
     * @return 是否有效
     */
    public static boolean isValidSocialCreditCode(String socialCreditCode) {
        return matches(socialCreditCode, SOCIAL_CREDIT_CODE_REGEX);
    }
    
    // ==================== 数值验证 ====================
    
    /**
     * 验证是否为正整数
     * 
     * @param value 值
     * @return 是否为正整数
     */
    public static boolean isPositiveInteger(Object value) {
        if (value == null) {
            return false;
        }
        
        try {
            if (value instanceof Number) {
                Number number = (Number) value;
                return number.intValue() > 0 && number.doubleValue() == number.intValue();
            }
            
            if (value instanceof String) {
                int intValue = Integer.parseInt((String) value);
                return intValue > 0;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        
        return false;
    }
    
    /**
     * 验证是否为非负整数
     * 
     * @param value 值
     * @return 是否为非负整数
     */
    public static boolean isNonNegativeInteger(Object value) {
        if (value == null) {
            return false;
        }
        
        try {
            if (value instanceof Number) {
                Number number = (Number) value;
                return number.intValue() >= 0 && number.doubleValue() == number.intValue();
            }
            
            if (value instanceof String) {
                int intValue = Integer.parseInt((String) value);
                return intValue >= 0;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        
        return false;
    }
    
    /**
     * 验证数值范围
     * 
     * @param value 值
     * @param min   最小值
     * @param max   最大值
     * @return 是否在范围内
     */
    public static boolean isInRange(Number value, Number min, Number max) {
        if (value == null) {
            return false;
        }
        
        double doubleValue = value.doubleValue();
        double minValue = min != null ? min.doubleValue() : Double.MIN_VALUE;
        double maxValue = max != null ? max.doubleValue() : Double.MAX_VALUE;
        
        return doubleValue >= minValue && doubleValue <= maxValue;
    }
    
    /**
     * 验证字符串长度范围
     * 
     * @param value     值
     * @param minLength 最小长度
     * @param maxLength 最大长度
     * @return 是否在范围内
     */
    public static boolean isLengthInRange(String value, int minLength, int maxLength) {
        if (value == null) {
            return false;
        }
        
        int length = value.length();
        return length >= minLength && length <= maxLength;
    }
    
    // ==================== 日期验证 ====================
    
    /**
     * 验证日期格式
     * 
     * @param dateStr 日期字符串
     * @param pattern 日期格式
     * @return 是否有效
     */
    public static boolean isValidDate(String dateStr, String pattern) {
        if (StringUtils.isEmpty(dateStr) || StringUtils.isEmpty(pattern)) {
            return false;
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 验证日期时间格式
     * 
     * @param dateTimeStr 日期时间字符串
     * @param pattern     日期时间格式
     * @return 是否有效
     */
    public static boolean isValidDateTime(String dateTimeStr, String pattern) {
        if (StringUtils.isEmpty(dateTimeStr) || StringUtils.isEmpty(pattern)) {
            return false;
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            LocalDateTime.parse(dateTimeStr, formatter);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 验证年龄范围
     * 
     * @param age    年龄
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 是否在范围内
     */
    public static boolean isValidAge(int age, int minAge, int maxAge) {
        return age >= minAge && age <= maxAge;
    }
    
    // ==================== 业务验证方法 ====================
    
    /**
     * 验证商品价格
     * 
     * @param price 价格
     * @return 验证结果
     */
    public static ValidationResult validateProductPrice(BigDecimal price) {
        if (price == null) {
            return ValidationResult.failure("商品价格不能为空", "PRICE_EMPTY");
        }
        
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            return ValidationResult.failure("商品价格必须大于0", "PRICE_INVALID");
        }
        
        if (price.scale() > 2) {
            return ValidationResult.failure("商品价格最多保留2位小数", "PRICE_SCALE_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 验证商品库存
     * 
     * @param stock 库存
     * @return 验证结果
     */
    public static ValidationResult validateProductStock(Integer stock) {
        if (stock == null) {
            return ValidationResult.failure("商品库存不能为空", "STOCK_EMPTY");
        }
        
        if (stock < 0) {
            return ValidationResult.failure("商品库存不能为负数", "STOCK_NEGATIVE");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 验证订单金额
     * 
     * @param amount 订单金额
     * @return 验证结果
     */
    public static ValidationResult validateOrderAmount(BigDecimal amount) {
        if (amount == null) {
            return ValidationResult.failure("订单金额不能为空", "AMOUNT_EMPTY");
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ValidationResult.failure("订单金额必须大于0", "AMOUNT_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 验证优惠券代码
     * 
     * @param couponCode 优惠券代码
     * @return 验证结果
     */
    public static ValidationResult validateCouponCode(String couponCode) {
        if (StringUtils.isEmpty(couponCode)) {
            return ValidationResult.failure("优惠券代码不能为空", "COUPON_CODE_EMPTY");
        }
        
        if (!couponCode.matches("^[A-Z0-9]{6,20}$")) {
            return ValidationResult.failure("优惠券代码格式不正确", "COUPON_CODE_INVALID");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 验证收货地址
     * 
     * @param address 收货地址
     * @return 验证结果
     */
    public static ValidationResult validateAddress(String address) {
        if (StringUtils.isEmpty(address)) {
            return ValidationResult.failure("收货地址不能为空", "ADDRESS_EMPTY");
        }
        
        if (address.length() < 5) {
            return ValidationResult.failure("收货地址长度不能少于5位", "ADDRESS_TOO_SHORT");
        }
        
        if (address.length() > 200) {
            return ValidationResult.failure("收货地址长度不能超过200位", "ADDRESS_TOO_LONG");
        }
        
        return ValidationResult.success();
    }
    
    // ==================== 工具方法 ====================
    
    /**
     * 清理正则模式缓存
     */
    public static void clearPatternCache() {
        PATTERN_CACHE.clear();
        log.info("正则模式缓存已清理");
    }
    
    /**
     * 获取缓存统计信息
     * 
     * @return 缓存统计信息
     */
    public static String getCacheInfo() {
        return String.format("正则模式缓存: %d个模式", PATTERN_CACHE.size());
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        log.info("ValidationUtils工具类初始化完成");
    }
    
    // ==================== 私有构造方法 ====================
    
    /**
     * 私有构造方法，防止实例化
     */
    private ValidationUtils() {
        throw new UnsupportedOperationException("ValidationUtils是工具类，不能被实例化");
    }
}