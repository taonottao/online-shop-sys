package com.ecommerce.common.utils;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;

import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.asymmetric.SignAlgorithm;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.crypto.symmetric.DES;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 加密工具类
 * 提供常用的加密解密功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class CryptoUtils {

    private static final Logger log = LoggerFactory.getLogger(CryptoUtils.class);

    /**
     * 默认字符集
     */
    private static final String DEFAULT_CHARSET = "UTF-8";

    /**
     * AES密钥长度
     */
    private static final int AES_KEY_LENGTH = 256;

    /**
     * RSA密钥长度
     */
    private static final int RSA_KEY_LENGTH = 2048;

    /**
     * 盐值长度
     */
    private static final int SALT_LENGTH = 16;

    /**
     * 加密结果
     */
    public static class CryptoResult {
        private boolean success;
        private String data;
        private String error;
        private String algorithm;
        private String key;
        private String salt;

        public CryptoResult() {}

        public CryptoResult(boolean success, String data) {
            this.success = success;
            this.data = data;
        }

        public CryptoResult(boolean success, String data, String error) {
            this.success = success;
            this.data = data;
            this.error = error;
        }

        // Getters and Setters
        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getData() {
            return data;
        }

        public void setData(String data) {
            this.data = data;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }

        public String getAlgorithm() {
            return algorithm;
        }

        public void setAlgorithm(String algorithm) {
            this.algorithm = algorithm;
        }

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getSalt() {
            return salt;
        }

        public void setSalt(String salt) {
            this.salt = salt;
        }
    }

    /**
     * 密钥对
     */
    public static class KeyPairResult {
        private String publicKey;
        private String privateKey;
        private String algorithm;
        private int keyLength;

        public KeyPairResult() {}

        public KeyPairResult(String publicKey, String privateKey, String algorithm, int keyLength) {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
            this.algorithm = algorithm;
            this.keyLength = keyLength;
        }

        // Getters and Setters
        public String getPublicKey() {
            return publicKey;
        }

        public void setPublicKey(String publicKey) {
            this.publicKey = publicKey;
        }

        public String getPrivateKey() {
            return privateKey;
        }

        public void setPrivateKey(String privateKey) {
            this.privateKey = privateKey;
        }

        public String getAlgorithm() {
            return algorithm;
        }

        public void setAlgorithm(String algorithm) {
            this.algorithm = algorithm;
        }

        public int getKeyLength() {
            return keyLength;
        }

        public void setKeyLength(int keyLength) {
            this.keyLength = keyLength;
        }
    }

    // ==================== 哈希算法 ====================

    /**
     * MD5加密
     * 
     * @param data 原始数据
     * @return MD5值
     */
    public static String md5(String data) {
        if (StrUtil.isBlank(data)) {
            return null;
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
    public static String md5WithSalt(String data, String salt) {
        if (StrUtil.isBlank(data)) {
            return null;
        }
        return DigestUtil.md5Hex(data + salt);
    }

    /**
     * SHA1加密
     * 
     * @param data 原始数据
     * @return SHA1值
     */
    public static String sha1(String data) {
        if (StrUtil.isBlank(data)) {
            return null;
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
            return null;
        }
        return DigestUtil.sha256Hex(data);
    }

    /**
     * SHA256加密（带盐值）
     * 
     * @param data 原始数据
     * @param salt 盐值
     * @return SHA256值
     */
    public static String sha256WithSalt(String data, String salt) {
        if (StrUtil.isBlank(data)) {
            return null;
        }
        return DigestUtil.sha256Hex(data + salt);
    }

    /**
     * SHA512加密
     * 
     * @param data 原始数据
     * @return SHA512值
     */
    public static String sha512(String data) {
        if (StrUtil.isBlank(data)) {
            return null;
        }
        return DigestUtil.sha512Hex(data);
    }

    // ==================== HMAC算法 ====================

    /**
     * HMAC-MD5加密
     * 
     * @param data 原始数据
     * @param key  密钥
     * @return HMAC-MD5值
     */
    public static String hmacMd5(String data, String key) {
        if (StrUtil.isBlank(data) || StrUtil.isBlank(key)) {
            return null;
        }
        HMac hMac = new HMac(HmacAlgorithm.HmacMD5, key.getBytes(StandardCharsets.UTF_8));
        return hMac.digestHex(data);
    }

    /**
     * HMAC-SHA1加密
     * 
     * @param data 原始数据
     * @param key  密钥
     * @return HMAC-SHA1值
     */
    public static String hmacSha1(String data, String key) {
        if (StrUtil.isBlank(data) || StrUtil.isBlank(key)) {
            return null;
        }
        HMac hMac = new HMac(HmacAlgorithm.HmacSHA1, key.getBytes(StandardCharsets.UTF_8));
        return hMac.digestHex(data);
    }

    /**
     * HMAC-SHA256加密
     * 
     * @param data 原始数据
     * @param key  密钥
     * @return HMAC-SHA256值
     */
    public static String hmacSha256(String data, String key) {
        if (StrUtil.isBlank(data) || StrUtil.isBlank(key)) {
            return null;
        }
        HMac hMac = new HMac(HmacAlgorithm.HmacSHA256, key.getBytes(StandardCharsets.UTF_8));
        return hMac.digestHex(data);
    }

    // ==================== 对称加密 ====================

    /**
     * AES加密
     * 
     * @param data 原始数据
     * @param key  密钥
     * @return 加密结果
     */
    public static CryptoResult aesEncrypt(String data, String key) {
        try {
            if (StrUtil.isBlank(data) || StrUtil.isBlank(key)) {
                return new CryptoResult(false, null, "数据或密钥不能为空");
            }
            
            AES aes = SecureUtil.aes(key.getBytes(StandardCharsets.UTF_8));
            String encrypted = aes.encryptHex(data);
            
            CryptoResult result = new CryptoResult(true, encrypted);
            result.setAlgorithm("AES");
            result.setKey(key);
            return result;
        } catch (Exception e) {
            log.error("AES加密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
    }

    /**
     * AES解密
     * 
     * @param encryptedData 加密数据
     * @param key           密钥
     * @return 解密结果
     */
    public static CryptoResult aesDecrypt(String encryptedData, String key) {
        try {
            if (StrUtil.isBlank(encryptedData) || StrUtil.isBlank(key)) {
                return new CryptoResult(false, null, "加密数据或密钥不能为空");
            }
            
            AES aes = SecureUtil.aes(key.getBytes(StandardCharsets.UTF_8));
            String decrypted = aes.decryptStr(encryptedData, CharsetUtil.CHARSET_UTF_8);
            
            CryptoResult result = new CryptoResult(true, decrypted);
            result.setAlgorithm("AES");
            result.setKey(key);
            return result;
        } catch (Exception e) {
            log.error("AES解密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
    }

    /**
     * DES加密
     * 
     * @param data 原始数据
     * @param key  密钥
     * @return 加密结果
     */
    public static CryptoResult desEncrypt(String data, String key) {
        try {
            if (StrUtil.isBlank(data) || StrUtil.isBlank(key)) {
                return new CryptoResult(false, null, "数据或密钥不能为空");
            }
            
            DES des = SecureUtil.des(key.getBytes(StandardCharsets.UTF_8));
            String encrypted = des.encryptHex(data);
            
            CryptoResult result = new CryptoResult(true, encrypted);
            result.setAlgorithm("DES");
            result.setKey(key);
            return result;
        } catch (Exception e) {
            log.error("DES加密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
    }

    /**
     * DES解密
     * 
     * @param encryptedData 加密数据
     * @param key           密钥
     * @return 解密结果
     */
    public static CryptoResult desDecrypt(String encryptedData, String key) {
        try {
            if (StrUtil.isBlank(encryptedData) || StrUtil.isBlank(key)) {
                return new CryptoResult(false, null, "加密数据或密钥不能为空");
            }
            
            DES des = SecureUtil.des(key.getBytes(StandardCharsets.UTF_8));
            String decrypted = des.decryptStr(encryptedData, CharsetUtil.CHARSET_UTF_8);
            
            CryptoResult result = new CryptoResult(true, decrypted);
            result.setAlgorithm("DES");
            result.setKey(key);
            return result;
        } catch (Exception e) {
            log.error("DES解密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
    }

    // ==================== 非对称加密 ====================

    /**
     * 生成RSA密钥对
     * 
     * @return 密钥对
     */
    public static KeyPairResult generateRsaKeyPair() {
        try {
            KeyPair keyPair = SecureUtil.generateKeyPair("RSA", RSA_KEY_LENGTH);
            
            String publicKey = Base64.encode(keyPair.getPublic().getEncoded());
            String privateKey = Base64.encode(keyPair.getPrivate().getEncoded());
            
            return new KeyPairResult(publicKey, privateKey, "RSA", RSA_KEY_LENGTH);
        } catch (Exception e) {
            log.error("生成RSA密钥对失败: {}", e.getMessage());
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
    public static CryptoResult rsaEncryptByPublicKey(String data, String publicKey) {
        try {
            if (StrUtil.isBlank(data) || StrUtil.isBlank(publicKey)) {
                return new CryptoResult(false, null, "数据或公钥不能为空");
            }
            
            RSA rsa = new RSA(null, publicKey);
            String encrypted = rsa.encryptBase64(data, KeyType.PublicKey);
            
            CryptoResult result = new CryptoResult(true, encrypted);
            result.setAlgorithm("RSA");
            result.setKey(publicKey);
            return result;
        } catch (Exception e) {
            log.error("RSA公钥加密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
    }

    /**
     * RSA私钥解密
     * 
     * @param encryptedData 加密数据
     * @param privateKey    私钥
     * @return 解密结果
     */
    public static CryptoResult rsaDecryptByPrivateKey(String encryptedData, String privateKey) {
        try {
            if (StrUtil.isBlank(encryptedData) || StrUtil.isBlank(privateKey)) {
                return new CryptoResult(false, null, "加密数据或私钥不能为空");
            }
            
            RSA rsa = new RSA(privateKey, null);
            String decrypted = rsa.decryptStr(encryptedData, KeyType.PrivateKey);
            
            CryptoResult result = new CryptoResult(true, decrypted);
            result.setAlgorithm("RSA");
            result.setKey(privateKey);
            return result;
        } catch (Exception e) {
            log.error("RSA私钥解密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
    }

    /**
     * RSA私钥加密
     * 
     * @param data       原始数据
     * @param privateKey 私钥
     * @return 加密结果
     */
    public static CryptoResult rsaEncryptByPrivateKey(String data, String privateKey) {
        try {
            if (StrUtil.isBlank(data) || StrUtil.isBlank(privateKey)) {
                return new CryptoResult(false, null, "数据或私钥不能为空");
            }
            
            RSA rsa = new RSA(privateKey, null);
            String encrypted = rsa.encryptBase64(data, KeyType.PrivateKey);
            
            CryptoResult result = new CryptoResult(true, encrypted);
            result.setAlgorithm("RSA");
            result.setKey(privateKey);
            return result;
        } catch (Exception e) {
            log.error("RSA私钥加密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
    }

    /**
     * RSA公钥解密
     * 
     * @param encryptedData 加密数据
     * @param publicKey     公钥
     * @return 解密结果
     */
    public static CryptoResult rsaDecryptByPublicKey(String encryptedData, String publicKey) {
        try {
            if (StrUtil.isBlank(encryptedData) || StrUtil.isBlank(publicKey)) {
                return new CryptoResult(false, null, "加密数据或公钥不能为空");
            }
            
            RSA rsa = new RSA(null, publicKey);
            String decrypted = rsa.decryptStr(encryptedData, KeyType.PublicKey);
            
            CryptoResult result = new CryptoResult(true, decrypted);
            result.setAlgorithm("RSA");
            result.setKey(publicKey);
            return result;
        } catch (Exception e) {
            log.error("RSA公钥解密失败: {}", e.getMessage());
            return new CryptoResult(false, null, e.getMessage());
        }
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
            return null;
        }
        return Base64.encode(data);
    }

    /**
     * Base64编码（字节数组）
     * 
     * @param data 原始数据
     * @return Base64编码结果
     */
    public static String base64Encode(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        return Base64.encode(data);
    }

    /**
     * Base64解码
     * 
     * @param encodedData Base64编码数据
     * @return 解码结果
     */
    public static String base64Decode(String encodedData) {
        if (StrUtil.isBlank(encodedData)) {
            return null;
        }
        try {
            return Base64.decodeStr(encodedData);
        } catch (Exception e) {
            log.error("Base64解码失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Base64解码（返回字节数组）
     * 
     * @param encodedData Base64编码数据
     * @return 解码结果
     */
    public static byte[] base64DecodeToBytes(String encodedData) {
        if (StrUtil.isBlank(encodedData)) {
            return null;
        }
        try {
            return Base64.decode(encodedData);
        } catch (Exception e) {
            log.error("Base64解码失败: {}", e.getMessage());
            return null;
        }
    }

    // ==================== 十六进制编码 ====================

    /**
     * 十六进制编码
     * 
     * @param data 原始数据
     * @return 十六进制编码结果
     */
    public static String hexEncode(String data) {
        if (StrUtil.isBlank(data)) {
            return null;
        }
        return HexUtil.encodeHexStr(data.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 十六进制编码（字节数组）
     * 
     * @param data 原始数据
     * @return 十六进制编码结果
     */
    public static String hexEncode(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        return HexUtil.encodeHexStr(data);
    }

    /**
     * 十六进制解码
     * 
     * @param hexData 十六进制数据
     * @return 解码结果
     */
    public static String hexDecode(String hexData) {
        if (StrUtil.isBlank(hexData)) {
            return null;
        }
        try {
            byte[] bytes = HexUtil.decodeHex(hexData);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("十六进制解码失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 十六进制解码（返回字节数组）
     * 
     * @param hexData 十六进制数据
     * @return 解码结果
     */
    public static byte[] hexDecodeToBytes(String hexData) {
        if (StrUtil.isBlank(hexData)) {
            return null;
        }
        try {
            return HexUtil.decodeHex(hexData);
        } catch (Exception e) {
            log.error("十六进制解码失败: {}", e.getMessage());
            return null;
        }
    }

    // ==================== 密钥生成 ====================

    /**
     * 生成AES密钥
     * 
     * @return AES密钥
     */
    public static String generateAesKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(AES_KEY_LENGTH);
            SecretKey secretKey = keyGenerator.generateKey();
            return Base64.encode(secretKey.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            log.error("生成AES密钥失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 生成DES密钥
     * 
     * @return DES密钥
     */
    public static String generateDesKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("DES");
            SecretKey secretKey = keyGenerator.generateKey();
            return Base64.encode(secretKey.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            log.error("生成DES密钥失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 生成随机盐值
     * 
     * @return 盐值
     */
    public static String generateSalt() {
        return RandomUtil.randomString(SALT_LENGTH);
    }

    /**
     * 生成随机盐值（指定长度）
     * 
     * @param length 盐值长度
     * @return 盐值
     */
    public static String generateSalt(int length) {
        return RandomUtil.randomString(length);
    }

    /**
     * 生成随机密钥
     * 
     * @param length 密钥长度
     * @return 随机密钥
     */
    public static String generateRandomKey(int length) {
        return RandomUtil.randomString(length);
    }

    // ==================== 密码相关 ====================

    /**
     * 密码加密（使用SHA256+盐值）
     * 
     * @param password 原始密码
     * @param salt     盐值
     * @return 加密后的密码
     */
    public static String encryptPassword(String password, String salt) {
        if (StrUtil.isBlank(password)) {
            return null;
        }
        if (StrUtil.isBlank(salt)) {
            salt = generateSalt();
        }
        return sha256WithSalt(password, salt);
    }

    /**
     * 密码验证
     * 
     * @param password        原始密码
     * @param encryptedPassword 加密后的密码
     * @param salt            盐值
     * @return 是否匹配
     */
    public static boolean verifyPassword(String password, String encryptedPassword, String salt) {
        if (StrUtil.isBlank(password) || StrUtil.isBlank(encryptedPassword)) {
            return false;
        }
        String encrypted = encryptPassword(password, salt);
        return encryptedPassword.equals(encrypted);
    }

    /**
     * 生成安全密码
     * 
     * @param length 密码长度
     * @return 安全密码
     */
    public static String generateSecurePassword(int length) {
        if (length < 8) {
            length = 8;
        }
        
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder password = new StringBuilder();
        
        // 确保包含各种字符类型
        password.append(RandomUtil.randomChar("ABCDEFGHIJKLMNOPQRSTUVWXYZ")); // 大写字母
        password.append(RandomUtil.randomChar("abcdefghijklmnopqrstuvwxyz")); // 小写字母
        password.append(RandomUtil.randomChar("0123456789")); // 数字
        password.append(RandomUtil.randomChar("!@#$%^&*")); // 特殊字符
        
        // 填充剩余长度
        for (int i = 4; i < length; i++) {
            password.append(RandomUtil.randomChar(chars));
        }
        
        // 打乱顺序
        return RandomUtil.randomString(password.toString(), length);
    }

    // ==================== 数字签名 ====================

    /**
     * RSA数字签名
     * 
     * @param data       原始数据
     * @param privateKey 私钥
     * @return 签名结果
     */
    public static String rsaSign(String data, String privateKey) {
        try {
            if (StrUtil.isBlank(data) || StrUtil.isBlank(privateKey)) {
                return null;
            }
            
            RSA rsa = new RSA(privateKey, null);
            byte[] encryptedBytes = rsa.encrypt(data.getBytes(StandardCharsets.UTF_8), KeyType.PrivateKey);
            return Base64.encode(encryptedBytes);
        } catch (Exception e) {
            log.error("RSA签名失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * RSA签名验证
     * 
     * @param data      原始数据
     * @param signature 签名
     * @param publicKey 公钥
     * @return 验证结果
     */
    public static boolean rsaVerify(String data, String signature, String publicKey) {
        try {
            if (StrUtil.isBlank(data) || StrUtil.isBlank(signature) || StrUtil.isBlank(publicKey)) {
                return false;
            }
            
            RSA rsa = new RSA(null, publicKey);
            byte[] signBytes = Base64.decode(signature);
            byte[] decryptedBytes = rsa.decrypt(signBytes, KeyType.PublicKey);
            return Arrays.equals(data.getBytes(StandardCharsets.UTF_8), decryptedBytes);
        } catch (Exception e) {
            log.error("RSA签名验证失败: {}", e.getMessage());
            return false;
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 获取文件MD5值
     * 
     * @param filePath 文件路径
     * @return MD5值
     */
    public static String getFileMd5(String filePath) {
        try {
            return DigestUtil.md5Hex(new java.io.File(filePath));
        } catch (Exception e) {
            log.error("获取文件MD5失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取文件SHA256值
     * 
     * @param filePath 文件路径
     * @return SHA256值
     */
    public static String getFileSha256(String filePath) {
        try {
            return DigestUtil.sha256Hex(new java.io.File(filePath));
        } catch (Exception e) {
            log.error("获取文件SHA256失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 比较两个哈希值是否相等
     * 
     * @param hash1 哈希值1
     * @param hash2 哈希值2
     * @return 是否相等
     */
    public static boolean compareHash(String hash1, String hash2) {
        if (StrUtil.isBlank(hash1) || StrUtil.isBlank(hash2)) {
            return false;
        }
        return hash1.equalsIgnoreCase(hash2);
    }

    /**
     * 验证数据完整性
     * 
     * @param data     原始数据
     * @param hashType 哈希类型（md5、sha1、sha256、sha512）
     * @param hashValue 哈希值
     * @return 验证结果
     */
    public static boolean verifyDataIntegrity(String data, String hashType, String hashValue) {
        if (StrUtil.isBlank(data) || StrUtil.isBlank(hashType) || StrUtil.isBlank(hashValue)) {
            return false;
        }
        
        String calculatedHash;
        switch (hashType.toLowerCase()) {
            case "md5":
                calculatedHash = md5(data);
                break;
            case "sha1":
                calculatedHash = sha1(data);
                break;
            case "sha256":
                calculatedHash = sha256(data);
                break;
            case "sha512":
                calculatedHash = sha512(data);
                break;
            default:
                return false;
        }
        
        return compareHash(calculatedHash, hashValue);
    }

    // ==================== 业务相关方法 ====================

    /**
     * 生成用户密码（注册时使用）
     * 
     * @param password 原始密码
     * @return 加密信息（包含加密后的密码和盐值）
     */
    public static Map<String, String> generateUserPassword(String password) {
        Map<String, String> result = new HashMap<>();
        
        String salt = generateSalt();
        String encryptedPassword = encryptPassword(password, salt);
        
        result.put("password", encryptedPassword);
        result.put("salt", salt);
        
        return result;
    }

    /**
     * 生成API签名
     * 
     * @param params API参数
     * @param secret 密钥
     * @return 签名
     */
    public static String generateApiSignature(Map<String, String> params, String secret) {
        if (params == null || params.isEmpty() || StrUtil.isBlank(secret)) {
            return null;
        }
        
        // 参数排序
        StringBuilder sb = new StringBuilder();
        params.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&"));
        
        // 添加密钥
        sb.append("secret=").append(secret);
        
        return md5(sb.toString());
    }

    /**
     * 验证API签名
     * 
     * @param params    API参数
     * @param secret    密钥
     * @param signature 签名
     * @return 验证结果
     */
    public static boolean verifyApiSignature(Map<String, String> params, String secret, String signature) {
        String calculatedSignature = generateApiSignature(params, secret);
        return compareHash(calculatedSignature, signature);
    }

    /**
     * 计算哈希值
     * 
     * @param data 数据
     * @param algorithm 算法
     * @return 哈希值
     */
    public static String hash(String data, String algorithm) {
        try {
            switch (algorithm.toLowerCase()) {
                case "md5":
                    return DigestUtil.md5Hex(data);
                case "sha1":
                    return DigestUtil.sha1Hex(data);
                case "sha256":
                    return DigestUtil.sha256Hex(data);
                case "sha512":
                    return DigestUtil.sha512Hex(data);
                default:
                    throw new IllegalArgumentException("不支持的哈希算法: " + algorithm);
            }
        } catch (Exception e) {
            log.error("计算哈希值失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 生成订单号签名
     * 
     * @param orderNo 订单号
     * @param timestamp 时间戳
     * @param secretKey 密钥
     * @return 签名
     */
    public static String generateOrderSignature(String orderNo, long timestamp, String secretKey) {
        try {
            String data = orderNo + timestamp + secretKey;
            return DigestUtil.sha256Hex(data);
        } catch (Exception e) {
            log.error("生成订单号签名失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证订单号签名
     * 
     * @param orderNo   订单号
     * @param userId    用户ID
     * @param secret    密钥
     * @param signature 签名
     * @return 验证结果
     */
    public static boolean verifyOrderSignature(String orderNo, Long userId, String secret, String signature) {
        String calculatedSignature = generateOrderSignature(orderNo, userId, secret);
        return compareHash(calculatedSignature, signature);
    }

    /**
     * 生成支付签名
     * 
     * @param paymentData 支付数据
     * @param secret      密钥
     * @return 签名
     */
    public static String generatePaymentSignature(Map<String, Object> paymentData, String secret) {
        if (paymentData == null || paymentData.isEmpty() || StrUtil.isBlank(secret)) {
            return null;
        }
        
        StringBuilder sb = new StringBuilder();
        paymentData.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&"));
        
        sb.append("secret=").append(secret);
        
        return hmacSha256(sb.toString(), secret);
    }

    /**
     * 敏感数据加密（用于存储）
     * 
     * @param data 敏感数据
     * @param key  加密密钥
     * @return 加密结果
     */
    public static String encryptSensitiveData(String data, String key) {
        CryptoResult result = aesEncrypt(data, key);
        return result.isSuccess() ? result.getData() : null;
    }

    /**
     * 敏感数据解密
     * 
     * @param encryptedData 加密数据
     * @param key           解密密钥
     * @return 解密结果
     */
    public static String decryptSensitiveData(String encryptedData, String key) {
        CryptoResult result = aesDecrypt(encryptedData, key);
        return result.isSuccess() ? result.getData() : null;
    }
}