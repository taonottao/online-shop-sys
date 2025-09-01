package com.ecommerce.common.utils;

import cn.hutool.core.net.NetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * IP工具类
 * 提供IP地址相关的工具方法
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class IpUtils {

    private static final Logger log = LoggerFactory.getLogger(IpUtils.class);

    /**
     * IP地址正则表达式
     */
    private static final Pattern IP_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$");

    /**
     * IPv6地址正则表达式
     */
    private static final Pattern IPV6_PATTERN = Pattern.compile(
        "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|^::1$|^::$");

    /**
     * 未知IP标识
     */
    private static final String UNKNOWN = "unknown";

    /**
     * 本地IP地址
     */
    private static final String LOCALHOST_IP = "127.0.0.1";
    private static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";

    /**
     * 内网IP地址段
     */
    private static final String[] INTERNAL_IP_PREFIXES = {
        "10.",
        "192.168.",
        "172.16.", "172.17.", "172.18.", "172.19.",
        "172.20.", "172.21.", "172.22.", "172.23.",
        "172.24.", "172.25.", "172.26.", "172.27.",
        "172.28.", "172.29.", "172.30.", "172.31."
    };

    /**
     * IP地址信息
     */
    public static class IpInfo {
        private String ip;
        private String country;
        private String province;
        private String city;
        private String district;
        private String isp;
        private String location;
        private Double longitude;
        private Double latitude;
        private String timezone;
        private boolean isInternal;

        public IpInfo() {}

        public IpInfo(String ip) {
            this.ip = ip;
            this.isInternal = isInternalIp(ip);
        }

        // Getters and Setters
        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getProvince() {
            return province;
        }

        public void setProvince(String province) {
            this.province = province;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getDistrict() {
            return district;
        }

        public void setDistrict(String district) {
            this.district = district;
        }

        public String getIsp() {
            return isp;
        }

        public void setIsp(String isp) {
            this.isp = isp;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public Double getLongitude() {
            return longitude;
        }

        public void setLongitude(Double longitude) {
            this.longitude = longitude;
        }

        public Double getLatitude() {
            return latitude;
        }

        public void setLatitude(Double latitude) {
            this.latitude = latitude;
        }

        public String getTimezone() {
            return timezone;
        }

        public void setTimezone(String timezone) {
            this.timezone = timezone;
        }

        public boolean isInternal() {
            return isInternal;
        }

        public void setInternal(boolean internal) {
            isInternal = internal;
        }

        @Override
        public String toString() {
            if (isInternal) {
                return "内网IP: " + ip;
            }
            return String.format("%s %s %s %s [%s]", 
                country != null ? country : "",
                province != null ? province : "",
                city != null ? city : "",
                district != null ? district : "",
                isp != null ? isp : "").trim();
        }
    }

    // ==================== IP地址获取 ====================

    /**
     * 获取客户端真实IP地址
     * 
     * @param request HTTP请求
     * @return IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return LOCALHOST_IP;
        }

        String ip = getIpFromHeader(request, "X-Forwarded-For");
        if (isValidIp(ip)) {
            // X-Forwarded-For可能包含多个IP，取第一个
            return ip.split(",")[0].trim();
        }

        ip = getIpFromHeader(request, "X-Real-IP");
        if (isValidIp(ip)) {
            return ip;
        }

        ip = getIpFromHeader(request, "Proxy-Client-IP");
        if (isValidIp(ip)) {
            return ip;
        }

        ip = getIpFromHeader(request, "WL-Proxy-Client-IP");
        if (isValidIp(ip)) {
            return ip;
        }

        ip = getIpFromHeader(request, "HTTP_CLIENT_IP");
        if (isValidIp(ip)) {
            return ip;
        }

        ip = getIpFromHeader(request, "HTTP_X_FORWARDED_FOR");
        if (isValidIp(ip)) {
            return ip;
        }

        ip = request.getRemoteAddr();
        if (isValidIp(ip)) {
            return ip;
        }

        return LOCALHOST_IP;
    }

    /**
     * 从请求头获取IP
     * 
     * @param request    HTTP请求
     * @param headerName 请求头名称
     * @return IP地址
     */
    private static String getIpFromHeader(HttpServletRequest request, String headerName) {
        String ip = request.getHeader(headerName);
        return StrUtil.isNotBlank(ip) && !UNKNOWN.equalsIgnoreCase(ip) ? ip : null;
    }

    /**
     * 获取本机IP地址
     * 
     * @return 本机IP地址
     */
    public static String getLocalIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            log.error("获取本机IP失败: {}", e.getMessage());
            return LOCALHOST_IP;
        }
    }

    /**
     * 获取本机所有网卡IP地址
     * 
     * @return IP地址列表
     */
    public static List<String> getAllLocalIps() {
        List<String> ips = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();
                if (networkInterface.isLoopback() || networkInterface.isVirtual() || !networkInterface.isUp()) {
                    continue;
                }
                
                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (!address.isLoopbackAddress() && !address.isLinkLocalAddress()) {
                        ips.add(address.getHostAddress());
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取本机所有IP失败: {}", e.getMessage());
        }
        return ips;
    }

    /**
     * 获取本机外网IP地址
     * 
     * @return 外网IP地址
     */
    public static String getPublicIp() {
        try {
            // 使用多个服务获取外网IP，提高成功率
            String[] services = {
                "http://ip.42.pl/raw",
                "http://checkip.amazonaws.com",
                "http://whatismyip.akamai.com",
                "http://icanhazip.com"
            };
            
            for (String service : services) {
                try {
                    String ip = HttpUtil.get(service, 3000).trim();
                    if (isValidIp(ip)) {
                        return ip;
                    }
                } catch (Exception e) {
                    log.debug("从{}获取外网IP失败: {}", service, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("获取外网IP失败: {}", e.getMessage());
        }
        return null;
    }

    // ==================== IP地址验证 ====================

    /**
     * 验证IP地址是否有效
     * 
     * @param ip IP地址
     * @return 是否有效
     */
    public static boolean isValidIp(String ip) {
        return StrUtil.isNotBlank(ip) && 
               !UNKNOWN.equalsIgnoreCase(ip) && 
               (IP_PATTERN.matcher(ip).matches() || IPV6_PATTERN.matcher(ip).matches());
    }

    /**
     * 验证IPv4地址
     * 
     * @param ip IP地址
     * @return 是否为有效的IPv4地址
     */
    public static boolean isValidIpv4(String ip) {
        return StrUtil.isNotBlank(ip) && IP_PATTERN.matcher(ip).matches();
    }

    /**
     * 验证IPv6地址
     * 
     * @param ip IP地址
     * @return 是否为有效的IPv6地址
     */
    public static boolean isValidIpv6(String ip) {
        return StrUtil.isNotBlank(ip) && IPV6_PATTERN.matcher(ip).matches();
    }

    /**
     * 判断是否为内网IP
     * 
     * @param ip IP地址
     * @return 是否为内网IP
     */
    public static boolean isInternalIp(String ip) {
        if (!isValidIpv4(ip)) {
            return false;
        }
        
        if (LOCALHOST_IP.equals(ip)) {
            return true;
        }
        
        for (String prefix : INTERNAL_IP_PREFIXES) {
            if (ip.startsWith(prefix)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * 判断是否为外网IP
     * 
     * @param ip IP地址
     * @return 是否为外网IP
     */
    public static boolean isPublicIp(String ip) {
        return isValidIpv4(ip) && !isInternalIp(ip);
    }

    /**
     * 判断是否为本地IP
     * 
     * @param ip IP地址
     * @return 是否为本地IP
     */
    public static boolean isLocalIp(String ip) {
        return LOCALHOST_IP.equals(ip) || LOCALHOST_IPV6.equals(ip) || "localhost".equals(ip);
    }

    // ==================== IP地址转换 ====================

    /**
     * IP地址转长整型
     * 
     * @param ip IP地址
     * @return 长整型值
     */
    public static long ipToLong(String ip) {
        if (!isValidIpv4(ip)) {
            throw new IllegalArgumentException("Invalid IP address: " + ip);
        }
        
        String[] parts = ip.split("\\.");
        long result = 0;
        for (int i = 0; i < 4; i++) {
            result = result * 256 + Integer.parseInt(parts[i]);
        }
        return result;
    }

    /**
     * 长整型转IP地址
     * 
     * @param longIp 长整型IP
     * @return IP地址
     */
    public static String longToIp(long longIp) {
        return ((longIp >> 24) & 0xFF) + "." +
               ((longIp >> 16) & 0xFF) + "." +
               ((longIp >> 8) & 0xFF) + "." +
               (longIp & 0xFF);
    }

    /**
     * IP地址转字节数组
     * 
     * @param ip IP地址
     * @return 字节数组
     */
    public static byte[] ipToBytes(String ip) {
        if (!isValidIpv4(ip)) {
            throw new IllegalArgumentException("Invalid IP address: " + ip);
        }
        
        String[] parts = ip.split("\\.");
        byte[] bytes = new byte[4];
        for (int i = 0; i < 4; i++) {
            bytes[i] = (byte) Integer.parseInt(parts[i]);
        }
        return bytes;
    }

    /**
     * 字节数组转IP地址
     * 
     * @param bytes 字节数组
     * @return IP地址
     */
    public static String bytesToIp(byte[] bytes) {
        if (bytes == null || bytes.length != 4) {
            throw new IllegalArgumentException("Invalid byte array length");
        }
        
        return (bytes[0] & 0xFF) + "." +
               (bytes[1] & 0xFF) + "." +
               (bytes[2] & 0xFF) + "." +
               (bytes[3] & 0xFF);
    }

    // ==================== IP地址范围 ====================

    /**
     * 判断IP是否在指定范围内
     * 
     * @param ip        IP地址
     * @param startIp   起始IP
     * @param endIp     结束IP
     * @return 是否在范围内
     */
    public static boolean isIpInRange(String ip, String startIp, String endIp) {
        if (!isValidIpv4(ip) || !isValidIpv4(startIp) || !isValidIpv4(endIp)) {
            return false;
        }
        
        long ipLong = ipToLong(ip);
        long startLong = ipToLong(startIp);
        long endLong = ipToLong(endIp);
        
        return ipLong >= startLong && ipLong <= endLong;
    }

    /**
     * 判断IP是否在CIDR范围内
     * 
     * @param ip   IP地址
     * @param cidr CIDR表示法（如：192.168.1.0/24）
     * @return 是否在范围内
     */
    public static boolean isIpInCidr(String ip, String cidr) {
        if (!isValidIpv4(ip) || StrUtil.isBlank(cidr)) {
            return false;
        }
        
        try {
            String[] parts = cidr.split("/");
            if (parts.length != 2) {
                return false;
            }
            
            String networkIp = parts[0];
            int prefixLength = Integer.parseInt(parts[1]);
            
            if (!isValidIpv4(networkIp) || prefixLength < 0 || prefixLength > 32) {
                return false;
            }
            
            long ipLong = ipToLong(ip);
            long networkLong = ipToLong(networkIp);
            long mask = (0xFFFFFFFFL << (32 - prefixLength)) & 0xFFFFFFFFL;
            
            return (ipLong & mask) == (networkLong & mask);
        } catch (Exception e) {
            log.error("判断IP是否在CIDR范围内失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取CIDR范围内的所有IP
     * 
     * @param cidr CIDR表示法
     * @return IP地址列表
     */
    public static List<String> getIpsInCidr(String cidr) {
        List<String> ips = new ArrayList<>();
        
        if (StrUtil.isBlank(cidr)) {
            return ips;
        }
        
        try {
            String[] parts = cidr.split("/");
            if (parts.length != 2) {
                return ips;
            }
            
            String networkIp = parts[0];
            int prefixLength = Integer.parseInt(parts[1]);
            
            if (!isValidIpv4(networkIp) || prefixLength < 0 || prefixLength > 32) {
                return ips;
            }
            
            long networkLong = ipToLong(networkIp);
            long mask = (0xFFFFFFFFL << (32 - prefixLength)) & 0xFFFFFFFFL;
            long network = networkLong & mask;
            long broadcast = network | (0xFFFFFFFFL >> prefixLength);
            
            // 跳过网络地址和广播地址
            for (long i = network + 1; i < broadcast; i++) {
                ips.add(longToIp(i));
            }
        } catch (Exception e) {
            log.error("获取CIDR范围内IP失败: {}", e.getMessage());
        }
        
        return ips;
    }

    // ==================== IP地理位置 ====================

    /**
     * 获取IP地理位置信息（使用免费API）
     * 
     * @param ip IP地址
     * @return IP地理位置信息
     */
    public static IpInfo getIpInfo(String ip) {
        IpInfo ipInfo = new IpInfo(ip);
        
        if (!isValidIp(ip) || isInternalIp(ip)) {
            ipInfo.setCountry("中国");
            ipInfo.setProvince("内网");
            ipInfo.setCity("内网");
            return ipInfo;
        }
        
        try {
            // 使用ip-api.com免费API
            String url = "http://ip-api.com/json/" + ip + "?lang=zh-CN";
            String response = HttpUtil.get(url, 5000);
            
            if (StrUtil.isNotBlank(response)) {
                JSONObject json = JSONUtil.parseObj(response);
                if ("success".equals(json.getStr("status"))) {
                    ipInfo.setCountry(json.getStr("country"));
                    ipInfo.setProvince(json.getStr("regionName"));
                    ipInfo.setCity(json.getStr("city"));
                    ipInfo.setIsp(json.getStr("isp"));
                    ipInfo.setTimezone(json.getStr("timezone"));
                    ipInfo.setLongitude(json.getDouble("lon"));
                    ipInfo.setLatitude(json.getDouble("lat"));
                    
                    // 组合位置信息
                    StringBuilder location = new StringBuilder();
                    if (StrUtil.isNotBlank(ipInfo.getCountry())) {
                        location.append(ipInfo.getCountry());
                    }
                    if (StrUtil.isNotBlank(ipInfo.getProvince())) {
                        location.append(" ").append(ipInfo.getProvince());
                    }
                    if (StrUtil.isNotBlank(ipInfo.getCity())) {
                        location.append(" ").append(ipInfo.getCity());
                    }
                    ipInfo.setLocation(location.toString().trim());
                }
            }
        } catch (Exception e) {
            log.error("获取IP地理位置信息失败: {}", e.getMessage());
        }
        
        return ipInfo;
    }

    /**
     * 获取IP地理位置信息（简化版）
     * 
     * @param ip IP地址
     * @return 地理位置字符串
     */
    public static String getIpLocation(String ip) {
        IpInfo ipInfo = getIpInfo(ip);
        return ipInfo.toString();
    }

    // ==================== 工具方法 ====================

    /**
     * 获取IP地址的网络段
     * 
     * @param ip     IP地址
     * @param prefix 前缀长度
     * @return 网络段（CIDR格式）
     */
    public static String getNetworkSegment(String ip, int prefix) {
        if (!isValidIpv4(ip) || prefix < 0 || prefix > 32) {
            return null;
        }
        
        try {
            long ipLong = ipToLong(ip);
            long mask = (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
            long network = ipLong & mask;
            
            return longToIp(network) + "/" + prefix;
        } catch (Exception e) {
            log.error("获取IP网络段失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 计算两个IP之间的距离（IP数量）
     * 
     * @param startIp 起始IP
     * @param endIp   结束IP
     * @return IP数量
     */
    public static long getIpDistance(String startIp, String endIp) {
        if (!isValidIpv4(startIp) || !isValidIpv4(endIp)) {
            return -1;
        }
        
        try {
            long startLong = ipToLong(startIp);
            long endLong = ipToLong(endIp);
            
            return Math.abs(endLong - startLong);
        } catch (Exception e) {
            log.error("计算IP距离失败: {}", e.getMessage());
            return -1;
        }
    }

    /**
     * 生成随机IP地址
     * 
     * @return 随机IP地址
     */
    public static String generateRandomIp() {
        Random random = new Random();
        return (random.nextInt(255) + 1) + "." +
               random.nextInt(256) + "." +
               random.nextInt(256) + "." +
               (random.nextInt(254) + 1);
    }

    /**
     * 生成指定范围内的随机IP
     * 
     * @param startIp 起始IP
     * @param endIp   结束IP
     * @return 随机IP地址
     */
    public static String generateRandomIpInRange(String startIp, String endIp) {
        if (!isValidIpv4(startIp) || !isValidIpv4(endIp)) {
            return generateRandomIp();
        }
        
        try {
            long startLong = ipToLong(startIp);
            long endLong = ipToLong(endIp);
            
            if (startLong > endLong) {
                long temp = startLong;
                startLong = endLong;
                endLong = temp;
            }
            
            Random random = new Random();
            long randomLong = startLong + (long) (random.nextDouble() * (endLong - startLong));
            
            return longToIp(randomLong);
        } catch (Exception e) {
            log.error("生成范围内随机IP失败: {}", e.getMessage());
            return generateRandomIp();
        }
    }

    /**
     * 掩码IP地址（用于日志脱敏）
     * 
     * @param ip IP地址
     * @return 掩码后的IP地址
     */
    public static String maskIp(String ip) {
        if (!isValidIpv4(ip)) {
            return ip;
        }
        
        String[] parts = ip.split("\\.");
        if (parts.length == 4) {
            return parts[0] + "." + parts[1] + ".***.**";
        }
        
        return ip;
    }

    /**
     * 使用Hutool工具获取IP信息
     * 
     * @param ip IP地址
     * @return 是否为内网IP
     */
    public static boolean isInnerIpByHutool(String ip) {
        return NetUtil.isInnerIP(ip);
    }

    /**
     * 获取MAC地址
     * 
     * @return MAC地址
     */
    public static String getMacAddress() {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            NetworkInterface networkInterface = NetworkInterface.getByInetAddress(localHost);
            if (networkInterface != null) {
                byte[] mac = networkInterface.getHardwareAddress();
                if (mac != null) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                    }
                    return sb.toString();
                }
            }
        } catch (Exception e) {
            log.error("获取MAC地址失败: {}", e.getMessage());
        }
        return null;
    }

    // ==================== 业务相关方法 ====================

    /**
     * 记录用户访问IP
     * 
     * @param request HTTP请求
     * @return 访问记录信息
     */
    public static Map<String, Object> recordUserAccess(HttpServletRequest request) {
        Map<String, Object> accessInfo = new HashMap<>();
        
        String clientIp = getClientIp(request);
        IpInfo ipInfo = getIpInfo(clientIp);
        
        accessInfo.put("ip", clientIp);
        accessInfo.put("location", ipInfo.getLocation());
        accessInfo.put("isInternal", ipInfo.isInternal());
        accessInfo.put("userAgent", request.getHeader("User-Agent"));
        accessInfo.put("referer", request.getHeader("Referer"));
        accessInfo.put("timestamp", System.currentTimeMillis());
        
        return accessInfo;
    }

    /**
     * 检查IP是否在黑名单中
     * 
     * @param ip        IP地址
     * @param blacklist IP黑名单
     * @return 是否在黑名单中
     */
    public static boolean isIpInBlacklist(String ip, List<String> blacklist) {
        if (!isValidIp(ip) || blacklist == null || blacklist.isEmpty()) {
            return false;
        }
        
        for (String blackIp : blacklist) {
            if (blackIp.contains("/")) {
                // CIDR格式
                if (isIpInCidr(ip, blackIp)) {
                    return true;
                }
            } else if (blackIp.contains("-")) {
                // 范围格式
                String[] range = blackIp.split("-");
                if (range.length == 2 && isIpInRange(ip, range[0].trim(), range[1].trim())) {
                    return true;
                }
            } else {
                // 精确匹配
                if (ip.equals(blackIp)) {
                    return true;
                }
            }
        }
        
        return false;
    }

    /**
     * 检查IP是否在白名单中
     * 
     * @param ip        IP地址
     * @param whitelist IP白名单
     * @return 是否在白名单中
     */
    public static boolean isIpInWhitelist(String ip, List<String> whitelist) {
        return isIpInBlacklist(ip, whitelist); // 逻辑相同
    }

    /**
     * 获取IP访问统计信息
     * 
     * @param ip IP地址
     * @return 统计信息
     */
    public static Map<String, Object> getIpStatistics(String ip) {
        Map<String, Object> statistics = new HashMap<>();
        
        IpInfo ipInfo = getIpInfo(ip);
        
        statistics.put("ip", ip);
        statistics.put("isValid", isValidIp(ip));
        statistics.put("isInternal", ipInfo.isInternal());
        statistics.put("isPublic", isPublicIp(ip));
        statistics.put("isLocal", isLocalIp(ip));
        statistics.put("location", ipInfo.getLocation());
        statistics.put("ipLong", isValidIpv4(ip) ? ipToLong(ip) : null);
        statistics.put("maskedIp", maskIp(ip));
        
        return statistics;
    }
}