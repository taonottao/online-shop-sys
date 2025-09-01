package com.ecommerce.common.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.asymmetric.SignAlgorithm;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.crypto.symmetric.DES;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 加密工具类
 * 提供常用的加密解密、哈希、签名等安全功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class EncryptUtils {
    
    private static final Logger log = LoggerFactory.getLogger(EncryptUtils.class);

    // ==================== 常量定义 ====================

    /** 默认字符集 */
    private static final String DEFAULT_CHARSET = StandardCharsets.UTF_8.name();
    
    /** AES算法 */
    private static final String AES_ALGORITHM = "AES";
    
    /** AES/CBC/PKCS5Padding */
    private static final String AES_CBC_PKCS5 = "AES/CBC/PKCS5Padding";
    
    /** RSA算法 */
    private static final String RSA_ALGORITHM = "RSA";
    
    /** RSA密钥长度 */
    private static final int RSA_KEY_SIZE = 2048;
    
    /** AES密钥长度 */
    private static final int AES_KEY_SIZE = 256;
    
    /** DES密钥长度 */
    private static final int DES_KEY_SIZE = 56;
    
    /** 默认盐值长度 */
    private static final int DEFAULT_SALT_LENGTH = 16;
    
    /** 密钥缓存 */
    private static final Map<String, Object> KEY_CACHE = new ConcurrentHashMap<>();
    
    // ==================== 内部类 ====================
    
    /**
     * 加密结果
     */
    public static class EncryptResult {
        private String data;
        private String key;
        private String iv;
        private String salt;
        private String algorithm;
        private boolean success;
        private String errorMessage;
        private LocalDateTime createTime;
        
        // 构造方法
        public EncryptResult() {
            this.createTime = LocalDateTime.now();
        }
        
        public EncryptResult(String data) {
            this();
            this.data = data;
            this.success = true;
        }
        
        public static EncryptResult success(String data) {
            return new EncryptResult(data);
        }
        
        public static EncryptResult failure(String errorMessage) {
            EncryptResult result = new EncryptResult();
            result.setSuccess(false);
            result.setErrorMessage(errorMessage);
            return result;
        }
        
        // Getter和Setter方法
        public String getData() { return data; }
        public void setData(String data) { this.data = data; }
        
        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
        
        public String getIv() { return iv; }
        public void setIv(String iv) { this.iv = iv; }
        
        public String getSalt() { return salt; }
        public void setSalt(String salt) { this.salt = salt; }
        
        public String getAlgorithm() { return algorithm; }
        public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
        
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }
    
    /**
     * 密钥对
     */
    public static class KeyPairInfo {
        private String publicKey;
        private String privateKey;
        private String algorithm;
        private int keySize;
        private LocalDateTime createTime;
        
        // 构造方法
        public KeyPairInfo() {
            this.createTime = LocalDateTime.now();
        }
        
        public KeyPairInfo(String publicKey, String privateKey, String algorithm, int keySize) {
            this();
            this.publicKey = publicKey;
            this.privateKey = privateKey;
            this.algorithm = algorithm;
            this.keySize = keySize;
        }
        
        // Getter和Setter方法
        public String getPublicKey() { return publicKey; }
        public void setPublicKey(String publicKey) { this.publicKey = publicKey; }
        
        public String getPrivateKey() { return privateKey; }
        public void setPrivateKey(String privateKey) { this.privateKey = privateKey; }
        
        public String getAlgorithm() { return algorithm; }
        public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
        
        public int getKeySize() { return keySize; }
        public void setKeySize(int keySize) { this.keySize = keySize; }
        
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }
    
    /**
     * 哈希结果
     */
    public static class HashResult {
        private String hash;
        private String salt;
        private String algorithm;
        private int iterations;
        private LocalDateTime createTime;
        
        // 构造方法
        public HashResult() {
            this.createTime = LocalDateTime.now();
        }
        
        public HashResult(String hash, String algorithm) {
            this();
            this.hash = hash;
            this.algorithm = algorithm;
        }
        
        // Getter和Setter方法
        public String getHash() { return hash; }
        public void setHash(String hash) { this.hash = hash; }
        
        public String getSalt() { return salt; }
        public void setSalt(String salt) { this.salt = salt; }
        
        public String getAlgorithm() { return algorithm; }
        public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
        
        public int getIterations() { return iterations; }
        public void setIterations(int iterations) { this.iterations = iterations; }
        
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    }
    
    // ==================== MD5加密 ====================
    
    /**
     * MD5加密
     * 
     * @param data 原始数据
     * @return MD5值
     */
    public static String md5(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return DigestUtil.md5Hex(data);
    }
    
    /**
     * MD5加密（带盐值）
     * 
     * @param data 原始数据
     * @param salt 盐值
     * @return MD5值
     */
    public static String md5(String data, String salt) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return DigestUtil.md5Hex(data + salt);
    }
    
    /**
     * MD5加密（自动生成盐值）
     * 
     * @param data 原始数据
     * @return 哈希结果
     */
    public static HashResult md5WithSalt(String data) {
        if (StrUtil.isBlank(data)) {
            return new HashResult("", "MD5");
        }
        
        String salt = generateSalt();
        String hash = md5(data, salt);
        
        HashResult result = new HashResult(hash, "MD5");
        result.setSalt(salt);
        return result;
    }
    
    /**
     * 验证MD5
     * 
     * @param data 原始数据
     * @param hash 哈希值
     * @param salt 盐值
     * @return 是否匹配
     */
    public static boolean verifyMd5(String data, String hash, String salt) {
        if (StrUtil.hasBlank(data, hash)) {
            return false;
        }
        
        String computed = StrUtil.isBlank(salt) ? md5(data) : md5(data, salt);
        return hash.equals(computed);
    }
    
    // ==================== SHA加密 ====================
    
    /**
     * SHA1加密
     * 
     * @param data 原始数据
     * @return SHA1值
     */
    public static String sha1(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return DigestUtil.sha1Hex(data);
    }
    
    /**
     * SHA256加密
     * 
     * @param data 原始数据
     * @return SHA256值
     */
    public static String sha256(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return DigestUtil.sha256Hex(data);
    }
    
    /**
     * SHA512加密
     * 
     * @param data 原始数据
     * @return SHA512值
     */
    public static String sha512(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return DigestUtil.sha512Hex(data);
    }
    
    /**
     * SHA256加密（带盐值）
     * 
     * @param data 原始数据
     * @param salt 盐值
     * @return SHA256值
     */
    public static String sha256(String data, String salt) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return DigestUtil.sha256Hex(data + salt);
    }
    
    /**
     * SHA256加密（自动生成盐值）
     * 
     * @param data 原始数据
     * @return 哈希结果
     */
    public static HashResult sha256WithSalt(String data) {
        if (StrUtil.isBlank(data)) {
            return new HashResult("", "SHA256");
        }
        
        String salt = generateSalt();
        String hash = sha256(data, salt);
        
        HashResult result = new HashResult(hash, "SHA256");
        result.setSalt(salt);
        return result;
    }
    
    /**
     * 验证SHA256
     * 
     * @param data 原始数据
     * @param hash 哈希值
     * @param salt 盐值
     * @return 是否匹配
     */
    public static boolean verifySha256(String data, String hash, String salt) {
        if (StrUtil.hasBlank(data, hash)) {
            return false;
        }
        
        String computed = StrUtil.isBlank(salt) ? sha256(data) : sha256(data, salt);
        return hash.equals(computed);
    }
    
    // ==================== Base64编码 ====================
    
    /**
     * Base64编码
     * 
     * @param data 原始数据
     * @return Base64编码结果
     */
    public static String base64Encode(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return Base64.encode(data, DEFAULT_CHARSET);
    }
    
    /**
     * Base64编码
     * 
     * @param data 原始数据
     * @return Base64编码结果
     */
    public static String base64Encode(byte[] data) {
        if (data == null || data.length == 0) {
            return "";
        }
        return Base64.encode(data);
    }
    
    /**
     * Base64解码
     * 
     * @param data Base64编码数据
     * @return 原始数据
     */
    public static String base64Decode(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        try {
            return Base64.decodeStr(data, DEFAULT_CHARSET);
        } catch (Exception e) {
            log.error("Base64解码失败", e);
            return "";
        }
    }
    
    /**
     * Base64解码
     * 
     * @param data Base64编码数据
     * @return 原始数据
     */
    public static byte[] base64DecodeToBytes(String data) {
        if (StrUtil.isBlank(data)) {
            return new byte[0];
        }
        try {
            return Base64.decode(data);
        } catch (Exception e) {
            log.error("Base64解码失败", e);
            return new byte[0];
        }
    }
    
    // ==================== AES加密 ====================
    
    /**
     * 生成AES密钥
     * 
     * @return AES密钥
     */
    public static String generateAesKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(AES_ALGORITHM);
            keyGen.init(AES_KEY_SIZE);
            SecretKey secretKey = keyGen.generateKey();
            return Base64.encode(secretKey.getEncoded());
        } catch (Exception e) {
            log.error("生成AES密钥失败", e);
            return "";
        }
    }
    
    /**
     * AES加密
     * 
     * @param data 原始数据
     * @param key  密钥
     * @return 加密结果
     */
    public static EncryptResult aesEncrypt(String data, String key) {
        try {
            if (StrUtil.hasBlank(data, key)) {
                return EncryptResult.failure("数据或密钥不能为空");
            }
            
            AES aes = SecureUtil.aes(Base64.decode(key));
            String encrypted = aes.encryptHex(data);
            
            EncryptResult result = EncryptResult.success(encrypted);
            result.setKey(key);
            result.setAlgorithm("AES");
            return result;
            
        } catch (Exception e) {
            log.error("AES加密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    /**
     * AES解密
     * 
     * @param encryptedData 加密数据
     * @param key           密钥
     * @return 解密结果
     */
    public static EncryptResult aesDecrypt(String encryptedData, String key) {
        try {
            if (StrUtil.hasBlank(encryptedData, key)) {
                return EncryptResult.failure("加密数据或密钥不能为空");
            }
            
            AES aes = SecureUtil.aes(Base64.decode(key));
            String decrypted = aes.decryptStr(encryptedData);
            
            EncryptResult result = EncryptResult.success(decrypted);
            result.setKey(key);
            result.setAlgorithm("AES");
            return result;
            
        } catch (Exception e) {
            log.error("AES解密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    /**
     * AES加密（自动生成密钥）
     * 
     * @param data 原始数据
     * @return 加密结果
     */
    public static EncryptResult aesEncryptWithKey(String data) {
        String key = generateAesKey();
        EncryptResult result = aesEncrypt(data, key);
        if (result.isSuccess()) {
            result.setKey(key);
        }
        return result;
    }
    
    // ==================== DES加密 ====================
    
    /**
     * 生成DES密钥
     * 
     * @return DES密钥
     */
    public static String generateDesKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("DES");
            keyGen.init(DES_KEY_SIZE);
            SecretKey secretKey = keyGen.generateKey();
            return Base64.encode(secretKey.getEncoded());
        } catch (Exception e) {
            log.error("生成DES密钥失败", e);
            return "";
        }
    }
    
    /**
     * DES加密
     * 
     * @param data 原始数据
     * @param key  密钥
     * @return 加密结果
     */
    public static EncryptResult desEncrypt(String data, String key) {
        try {
            if (StrUtil.hasBlank(data, key)) {
                return EncryptResult.failure("数据或密钥不能为空");
            }
            
            DES des = SecureUtil.des(Base64.decode(key));
            String encrypted = des.encryptHex(data);
            
            EncryptResult result = EncryptResult.success(encrypted);
            result.setKey(key);
            result.setAlgorithm("DES");
            return result;
            
        } catch (Exception e) {
            log.error("DES加密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    /**
     * DES解密
     * 
     * @param encryptedData 加密数据
     * @param key           密钥
     * @return 解密结果
     */
    public static EncryptResult desDecrypt(String encryptedData, String key) {
        try {
            if (StrUtil.hasBlank(encryptedData, key)) {
                return EncryptResult.failure("加密数据或密钥不能为空");
            }
            
            DES des = SecureUtil.des(Base64.decode(key));
            String decrypted = des.decryptStr(encryptedData);
            
            EncryptResult result = EncryptResult.success(decrypted);
            result.setKey(key);
            result.setAlgorithm("DES");
            return result;
            
        } catch (Exception e) {
            log.error("DES解密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    // ==================== RSA加密 ====================
    
    /**
     * 生成RSA密钥对
     * 
     * @return 密钥对信息
     */
    public static KeyPairInfo generateRsaKeyPair() {
        try {
            RSA rsa = new RSA();
            String publicKey = rsa.getPublicKeyBase64();
            String privateKey = rsa.getPrivateKeyBase64();
            
            return new KeyPairInfo(publicKey, privateKey, "RSA", RSA_KEY_SIZE);
            
        } catch (Exception e) {
            log.error("生成RSA密钥对失败", e);
            return null;
        }
    }
    
    /**
     * RSA公钥加密
     * 
     * @param data      原始数据
     * @param publicKey 公钥
     * @return 加密结果
     */
    public static EncryptResult rsaEncryptByPublicKey(String data, String publicKey) {
        try {
            if (StrUtil.hasBlank(data, publicKey)) {
                return EncryptResult.failure("数据或公钥不能为空");
            }
            
            RSA rsa = new RSA(null, publicKey);
            String encrypted = rsa.encryptBase64(data, KeyType.PublicKey);
            
            EncryptResult result = EncryptResult.success(encrypted);
            result.setKey(publicKey);
            result.setAlgorithm("RSA");
            return result;
            
        } catch (Exception e) {
            log.error("RSA公钥加密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    /**
     * RSA私钥解密
     * 
     * @param encryptedData 加密数据
     * @param privateKey    私钥
     * @return 解密结果
     */
    public static EncryptResult rsaDecryptByPrivateKey(String encryptedData, String privateKey) {
        try {
            if (StrUtil.hasBlank(encryptedData, privateKey)) {
                return EncryptResult.failure("加密数据或私钥不能为空");
            }
            
            RSA rsa = new RSA(privateKey, null);
            String decrypted = rsa.decryptStr(encryptedData, KeyType.PrivateKey);
            
            EncryptResult result = EncryptResult.success(decrypted);
            result.setKey(privateKey);
            result.setAlgorithm("RSA");
            return result;
            
        } catch (Exception e) {
            log.error("RSA私钥解密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    /**
     * RSA私钥加密
     * 
     * @param data       原始数据
     * @param privateKey 私钥
     * @return 加密结果
     */
    public static EncryptResult rsaEncryptByPrivateKey(String data, String privateKey) {
        try {
            if (StrUtil.hasBlank(data, privateKey)) {
                return EncryptResult.failure("数据或私钥不能为空");
            }
            
            RSA rsa = new RSA(privateKey, null);
            String encrypted = rsa.encryptBase64(data, KeyType.PrivateKey);
            
            EncryptResult result = EncryptResult.success(encrypted);
            result.setKey(privateKey);
            result.setAlgorithm("RSA");
            return result;
            
        } catch (Exception e) {
            log.error("RSA私钥加密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    /**
     * RSA公钥解密
     * 
     * @param encryptedData 加密数据
     * @param publicKey     公钥
     * @return 解密结果
     */
    public static EncryptResult rsaDecryptByPublicKey(String encryptedData, String publicKey) {
        try {
            if (StrUtil.hasBlank(encryptedData, publicKey)) {
                return EncryptResult.failure("加密数据或公钥不能为空");
            }
            
            RSA rsa = new RSA(null, publicKey);
            String decrypted = rsa.decryptStr(encryptedData, KeyType.PublicKey);
            
            EncryptResult result = EncryptResult.success(decrypted);
            result.setKey(publicKey);
            result.setAlgorithm("RSA");
            return result;
            
        } catch (Exception e) {
            log.error("RSA公钥解密失败", e);
            return EncryptResult.failure(e.getMessage());
        }
    }
    
    // ==================== 数字签名 ====================
    
    /**
     * RSA签名
     * 
     * @param data       原始数据
     * @param privateKey 私钥
     * @return 签名结果
     */
    public static String rsaSign(String data, String privateKey) {
        try {
            if (StrUtil.hasBlank(data, privateKey)) {
                return "";
            }
            
            RSA rsa = new RSA(privateKey, null);
            byte[] encryptedBytes = rsa.encrypt(data.getBytes(StandardCharsets.UTF_8), KeyType.PrivateKey);
            return Base64.encode(encryptedBytes);
            
        } catch (Exception e) {
            log.error("RSA签名失败", e);
            return "";
        }
    }
    
    /**
     * RSA验签
     * 
     * @param data      原始数据
     * @param signature 签名
     * @param publicKey 公钥
     * @return 是否验证通过
     */
    public static boolean rsaVerify(String data, String signature, String publicKey) {
        try {
            if (StrUtil.hasBlank(data, signature, publicKey)) {
                return false;
            }
            
            RSA rsa = new RSA(null, publicKey);
            byte[] signBytes = Base64.decode(signature);
            byte[] decryptedBytes = rsa.decrypt(signBytes, KeyType.PublicKey);
            return Arrays.equals(data.getBytes(StandardCharsets.UTF_8), decryptedBytes);
            
        } catch (Exception e) {
            log.error("RSA验签失败", e);
            return false;
        }
    }
    
    // ==================== 工具方法 ====================
    
    /**
     * 生成随机盐值
     * 
     * @return 盐值
     */
    public static String generateSalt() {
        return generateSalt(DEFAULT_SALT_LENGTH);
    }
    
    /**
     * 生成随机盐值
     * 
     * @param length 长度
     * @return 盐值
     */
    public static String generateSalt(int length) {
        return RandomUtil.randomString(length);
    }
    
    /**
     * 生成随机密码
     * 
     * @param length 长度
     * @return 随机密码
     */
    public static String generatePassword(int length) {
        return RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*", length);
    }
    
    /**
     * 生成UUID
     * 
     * @return UUID
     */
    public static String generateUuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 生成随机字符串
     * 
     * @param length 长度
     * @return 随机字符串
     */
    public static String generateRandomString(int length) {
        return RandomUtil.randomString(length);
    }
    
    /**
     * 生成随机数字字符串
     * 
     * @param length 长度
     * @return 随机数字字符串
     */
    public static String generateRandomNumbers(int length) {
        return RandomUtil.randomNumbers(length);
    }
    
    /**
     * 十六进制编码
     * 
     * @param data 原始数据
     * @return 十六进制字符串
     */
    public static String hexEncode(String data) {
        if (StrUtil.isBlank(data)) {
            return "";
        }
        return HexUtil.encodeHexStr(data.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * 十六进制解码
     * 
     * @param hexData 十六进制数据
     * @return 原始数据
     */
    public static String hexDecode(String hexData) {
        if (StrUtil.isBlank(hexData)) {
            return "";
        }
        try {
            byte[] bytes = HexUtil.decodeHex(hexData);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("十六进制解码失败", e);
            return "";
        }
    }
    
    // ==================== 业务相关方法 ====================
    
    /**
     * 加密用户密码
     * 
     * @param password 原始密码
     * @return 哈希结果
     */
    public static HashResult encryptPassword(String password) {
        return sha256WithSalt(password);
    }
    
    /**
     * 验证用户密码
     * 
     * @param password 原始密码
     * @param hash     哈希值
     * @param salt     盐值
     * @return 是否匹配
     */
    public static boolean verifyPassword(String password, String hash, String salt) {
        return verifySha256(password, hash, salt);
    }
    
    /**
     * 生成API签名
     * 
     * @param params    参数映射
     * @param secretKey 密钥
     * @return 签名
     */
    public static String generateApiSignature(Map<String, Object> params, String secretKey) {
        if (params == null || params.isEmpty() || StrUtil.isBlank(secretKey)) {
            return "";
        }
        
        // 按键名排序并拼接参数
        StringBuilder sb = new StringBuilder();
        params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    if (entry.getValue() != null) {
                        sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
                    }
                });
        
        // 添加密钥
        sb.append("key=").append(secretKey);
        
        // 计算MD5
        return md5(sb.toString()).toUpperCase();
    }
    
    /**
     * 验证API签名
     * 
     * @param params    参数映射
     * @param signature 签名
     * @param secretKey 密钥
     * @return 是否验证通过
     */
    public static boolean verifyApiSignature(Map<String, Object> params, String signature, String secretKey) {
        if (StrUtil.hasBlank(signature, secretKey)) {
            return false;
        }
        
        String computed = generateApiSignature(params, secretKey);
        return signature.equals(computed);
    }
    
    /**
     * 生成JWT密钥
     * 
     * @return JWT密钥
     */
    public static String generateJwtSecret() {
        return generateRandomString(64);
    }
    
    /**
     * 加密敏感信息
     * 
     * @param data 敏感数据
     * @param key  加密密钥
     * @return 加密结果
     */
    public static String encryptSensitiveData(String data, String key) {
        EncryptResult result = aesEncrypt(data, key);
        return result.isSuccess() ? result.getData() : "";
    }
    
    /**
     * 解密敏感信息
     * 
     * @param encryptedData 加密数据
     * @param key           解密密钥
     * @return 解密结果
     */
    public static String decryptSensitiveData(String encryptedData, String key) {
        EncryptResult result = aesDecrypt(encryptedData, key);
        return result.isSuccess() ? result.getData() : "";
    }
    
    /**
     * 生成订单号
     * 
     * @param prefix 前缀
     * @return 订单号
     */
    public static String generateOrderNo(String prefix) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = generateRandomNumbers(6);
        return (StrUtil.isBlank(prefix) ? "" : prefix) + timestamp + random;
    }
    
    /**
     * 生成验证码
     * 
     * @param length 长度
     * @return 验证码
     */
    public static String generateVerifyCode(int length) {
        return generateRandomNumbers(length);
    }
    
    /**
     * 生成邀请码
     * 
     * @return 邀请码
     */
    public static String generateInviteCode() {
        return RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 8);
    }
    
    /**
     * 脱敏手机号
     * 
     * @param mobile 手机号
     * @return 脱敏后的手机号
     */
    public static String maskMobile(String mobile) {
        if (StrUtil.isBlank(mobile) || mobile.length() != 11) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(7);
    }
    
    /**
     * 脱敏邮箱
     * 
     * @param email 邮箱
     * @return 脱敏后的邮箱
     */
    public static String maskEmail(String email) {
        if (StrUtil.isBlank(email) || !email.contains("@")) {
            return email;
        }
        
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];
        
        if (username.length() <= 2) {
            return email;
        }
        
        String masked = username.substring(0, 1) + "***" + username.substring(username.length() - 1);
        return masked + "@" + domain;
    }
    
    /**
     * 脱敏身份证号
     * 
     * @param idCard 身份证号
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (StrUtil.isBlank(idCard) || idCard.length() < 8) {
            return idCard;
        }
        
        return idCard.substring(0, 4) + "**********" + idCard.substring(idCard.length() - 4);
    }
    
    /**
     * 脱敏银行卡号
     * 
     * @param bankCard 银行卡号
     * @return 脱敏后的银行卡号
     */
    public static String maskBankCard(String bankCard) {
        if (StrUtil.isBlank(bankCard) || bankCard.length() < 8) {
            return bankCard;
        }
        
        return bankCard.substring(0, 4) + " **** **** " + bankCard.substring(bankCard.length() - 4);
    }
    
    // ==================== 缓存管理 ====================
    
    /**
     * 缓存密钥
     * 
     * @param keyId 密钥ID
     * @param key   密钥
     */
    public static void cacheKey(String keyId, Object key) {
        if (StrUtil.isNotBlank(keyId) && key != null) {
            KEY_CACHE.put(keyId, key);
        }
    }
    
    /**
     * 获取缓存的密钥
     * 
     * @param keyId 密钥ID
     * @return 密钥
     */
    public static Object getCachedKey(String keyId) {
        return KEY_CACHE.get(keyId);
    }
    
    /**
     * 移除缓存的密钥
     * 
     * @param keyId 密钥ID
     */
    public static void removeCachedKey(String keyId) {
        KEY_CACHE.remove(keyId);
    }
    
    /**
     * 清空密钥缓存
     */
    public static void clearKeyCache() {
        KEY_CACHE.clear();
        log.info("密钥缓存已清空");
    }
    
    /**
     * 获取缓存大小
     * 
     * @return 缓存大小
     */
    public static int getKeyCacheSize() {
        return KEY_CACHE.size();
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        log.info("EncryptUtils 初始化完成");
    }
    
    /**
     * 私有构造方法，防止实例化
     */
    private EncryptUtils() {
        throw new UnsupportedOperationException("工具类不能被实例化");
    }
}