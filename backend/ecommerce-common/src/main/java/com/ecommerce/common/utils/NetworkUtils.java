package com.ecommerce.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 网络工具类
 * 提供HTTP请求、IP地址处理、网络检测等功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class NetworkUtils {

    private static final Logger log = LoggerFactory.getLogger(NetworkUtils.class);

    // ==================== 常量定义 ====================

    /** 默认连接超时时间（毫秒） */
    public static final int DEFAULT_CONNECT_TIMEOUT = 5000;
    
    /** 默认读取超时时间（毫秒） */
    public static final int DEFAULT_READ_TIMEOUT = 10000;
    
    /** 默认User-Agent */
    public static final String DEFAULT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
    
    /** IPv4正则表达式 */
    private static final Pattern IPV4_PATTERN = Pattern.compile(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );
    
    /** IPv6正则表达式 */
    private static final Pattern IPV6_PATTERN = Pattern.compile(
        "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|^::1$|^::$"
    );
    
    /** 内网IP段 */
    private static final List<String> PRIVATE_IP_RANGES = Arrays.asList(
        "10.0.0.0/8",
        "172.16.0.0/12",
        "192.168.0.0/16",
        "127.0.0.0/8"
    );
    
    /** IP地址缓存 */
    private static final Map<String, IpInfo> IP_CACHE = new ConcurrentHashMap<>();
    
    /** 请求头名称 */
    private static final String[] IP_HEADER_NAMES = {
        "X-Forwarded-For",
        "X-Real-IP",
        "Proxy-Client-IP",
        "WL-Proxy-Client-IP",
        "HTTP_CLIENT_IP",
        "HTTP_X_FORWARDED_FOR"
    };
    
    // ==================== 内部类 ====================
    
    /**
     * HTTP请求配置
     */
    public static class HttpConfig {
        private int connectTimeout = DEFAULT_CONNECT_TIMEOUT;
        private int readTimeout = DEFAULT_READ_TIMEOUT;
        private String userAgent = DEFAULT_USER_AGENT;
        private Map<String, String> headers = new HashMap<>();
        private boolean followRedirects = true;
        private String charset = StandardCharsets.UTF_8.name();
        
        // 构造方法
        public HttpConfig() {}
        
        // Getter和Setter方法
        public int getConnectTimeout() { return connectTimeout; }
        public HttpConfig setConnectTimeout(int connectTimeout) { 
            this.connectTimeout = connectTimeout; 
            return this;
        }
        
        public int getReadTimeout() { return readTimeout; }
        public HttpConfig setReadTimeout(int readTimeout) { 
            this.readTimeout = readTimeout; 
            return this;
        }
        
        public String getUserAgent() { return userAgent; }
        public HttpConfig setUserAgent(String userAgent) { 
            this.userAgent = userAgent; 
            return this;
        }
        
        public Map<String, String> getHeaders() { return headers; }
        public HttpConfig setHeaders(Map<String, String> headers) { 
            this.headers = headers; 
            return this;
        }
        
        public HttpConfig addHeader(String name, String value) {
            this.headers.put(name, value);
            return this;
        }
        
        public boolean isFollowRedirects() { return followRedirects; }
        public HttpConfig setFollowRedirects(boolean followRedirects) { 
            this.followRedirects = followRedirects; 
            return this;
        }
        
        public String getCharset() { return charset; }
        public HttpConfig setCharset(String charset) { 
            this.charset = charset; 
            return this;
        }
    }
    
    /**
     * HTTP响应结果
     */
    public static class HttpResponse {
        private int statusCode;
        private String body;
        private Map<String, String> headers;
        private long responseTime;
        private boolean success;
        private String errorMessage;
        
        // 构造方法
        public HttpResponse() {
            this.headers = new HashMap<>();
        }
        
        public HttpResponse(int statusCode, String body) {
            this();
            this.statusCode = statusCode;
            this.body = body;
            this.success = statusCode >= 200 && statusCode < 300;
        }
        
        public static HttpResponse success(int statusCode, String body) {
            HttpResponse response = new HttpResponse(statusCode, body);
            response.setSuccess(true);
            return response;
        }
        
        public static HttpResponse failure(String errorMessage) {
            HttpResponse response = new HttpResponse();
            response.setSuccess(false);
            response.setErrorMessage(errorMessage);
            return response;
        }
        
        // Getter和Setter方法
        public int getStatusCode() { return statusCode; }
        public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
        
        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }
        
        public Map<String, String> getHeaders() { return headers; }
        public void setHeaders(Map<String, String> headers) { this.headers = headers; }
        
        public long getResponseTime() { return responseTime; }
        public void setResponseTime(long responseTime) { this.responseTime = responseTime; }
        
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        /**
         * 解析JSON响应
         * 
         * @param clazz 目标类型
         * @return 解析结果
         */
        public <T> T parseJson(Class<T> clazz) {
            if (StrUtil.isBlank(body)) {
                return null;
            }
            try {
                return JSONUtil.toBean(body, clazz);
            } catch (Exception e) {
                log.error("解析JSON响应失败", e);
                return null;
            }
        }
    }
    
    /**
     * IP地址信息
     */
    public static class IpInfo {
        private String ip;
        private String country;
        private String province;
        private String city;
        private String isp;
        private String location;
        private boolean isPrivate;
        private LocalDateTime queryTime;
        
        // 构造方法
        public IpInfo() {}
        
        public IpInfo(String ip) {
            this.ip = ip;
            this.isPrivate = isPrivateIp(ip);
            this.queryTime = LocalDateTime.now();
        }
        
        // Getter和Setter方法
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        
        public String getProvince() { return province; }
        public void setProvince(String province) { this.province = province; }
        
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        
        public String getIsp() { return isp; }
        public void setIsp(String isp) { this.isp = isp; }
        
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        
        public boolean isPrivate() { return isPrivate; }
        public void setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }
        
        public LocalDateTime getQueryTime() { return queryTime; }
        public void setQueryTime(LocalDateTime queryTime) { this.queryTime = queryTime; }
        
        /**
         * 获取完整地址
         * 
         * @return 完整地址
         */
        public String getFullAddress() {
            List<String> parts = new ArrayList<>();
            if (StrUtil.isNotBlank(country)) parts.add(country);
            if (StrUtil.isNotBlank(province)) parts.add(province);
            if (StrUtil.isNotBlank(city)) parts.add(city);
            return String.join(" ", parts);
        }
    }
    
    /**
     * 网络检测结果
     */
    public static class NetworkStatus {
        private boolean internetConnected;
        private boolean dnsResolved;
        private long pingTime;
        private String errorMessage;
        private LocalDateTime checkTime;
        
        // 构造方法
        public NetworkStatus() {
            this.checkTime = LocalDateTime.now();
        }
        
        // Getter和Setter方法
        public boolean isInternetConnected() { return internetConnected; }
        public void setInternetConnected(boolean internetConnected) { this.internetConnected = internetConnected; }
        
        public boolean isDnsResolved() { return dnsResolved; }
        public void setDnsResolved(boolean dnsResolved) { this.dnsResolved = dnsResolved; }
        
        public long getPingTime() { return pingTime; }
        public void setPingTime(long pingTime) { this.pingTime = pingTime; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public LocalDateTime getCheckTime() { return checkTime; }
        public void setCheckTime(LocalDateTime checkTime) { this.checkTime = checkTime; }
    }
    
    // ==================== IP地址处理 ====================
    
    /**
     * 获取客户端真实IP地址
     * 
     * @param request HTTP请求
     * @return IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        
        // 尝试从各种请求头获取IP
        for (String headerName : IP_HEADER_NAMES) {
            String ip = request.getHeader(headerName);
            if (isValidIp(ip)) {
                // 处理多个IP的情况，取第一个
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                if (isValidIp(ip)) {
                    return ip;
                }
            }
        }
        
        // 最后尝试从RemoteAddr获取
        String ip = request.getRemoteAddr();
        return isValidIp(ip) ? ip : "";
    }
    
    /**
     * 验证IP地址是否有效
     * 
     * @param ip IP地址
     * @return 是否有效
     */
    public static boolean isValidIp(String ip) {
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            return false;
        }
        return isIpv4(ip) || isIpv6(ip);
    }
    
    /**
     * 检查是否为IPv4地址
     * 
     * @param ip IP地址
     * @return 是否为IPv4
     */
    public static boolean isIpv4(String ip) {
        if (StrUtil.isBlank(ip)) {
            return false;
        }
        return IPV4_PATTERN.matcher(ip).matches();
    }
    
    /**
     * 检查是否为IPv6地址
     * 
     * @param ip IP地址
     * @return 是否为IPv6
     */
    public static boolean isIpv6(String ip) {
        if (StrUtil.isBlank(ip)) {
            return false;
        }
        return IPV6_PATTERN.matcher(ip).matches();
    }
    
    /**
     * 检查是否为内网IP
     * 
     * @param ip IP地址
     * @return 是否为内网IP
     */
    public static boolean isPrivateIp(String ip) {
        if (!isIpv4(ip)) {
            return false;
        }
        
        try {
            InetAddress addr = InetAddress.getByName(ip);
            return addr.isSiteLocalAddress() || addr.isLoopbackAddress();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查是否为本地IP
     * 
     * @param ip IP地址
     * @return 是否为本地IP
     */
    public static boolean isLocalIp(String ip) {
        if (StrUtil.isBlank(ip)) {
            return false;
        }
        
        return "127.0.0.1".equals(ip) || "localhost".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip);
    }
    
    /**
     * 获取本机IP地址
     * 
     * @return 本机IP地址
     */
    public static String getLocalIp() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp()) {
                    continue;
                }
                
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取本机IP失败", e);
        }
        return "127.0.0.1";
    }
    
    /**
     * 获取本机所有IP地址
     * 
     * @return IP地址列表
     */
    public static List<String> getAllLocalIps() {
        List<String> ips = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp()) {
                    continue;
                }
                
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address) {
                        ips.add(addr.getHostAddress());
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取本机所有IP失败", e);
        }
        return ips;
    }
    
    /**
     * IP地址转长整型
     * 
     * @param ip IP地址
     * @return 长整型值
     */
    public static long ipToLong(String ip) {
        if (!isIpv4(ip)) {
            return 0;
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
     * 获取IP地址信息
     * 
     * @param ip IP地址
     * @return IP信息
     */
    public static IpInfo getIpInfo(String ip) {
        if (!isValidIp(ip)) {
            return null;
        }
        
        // 先从缓存获取
        IpInfo cached = IP_CACHE.get(ip);
        if (cached != null) {
            return cached;
        }
        
        IpInfo info = new IpInfo(ip);
        
        // 如果是内网IP，直接返回
        if (info.isPrivate()) {
            info.setCountry("内网");
            info.setProvince("内网");
            info.setCity("内网");
            IP_CACHE.put(ip, info);
            return info;
        }
        
        // 查询IP归属地（这里可以集成第三方IP查询服务）
        try {
            // 示例：使用免费的IP查询API
            String url = "http://ip-api.com/json/" + ip + "?lang=zh-CN";
            HttpResponse response = get(url, new HttpConfig().setReadTimeout(3000));
            
            if (response.isSuccess() && StrUtil.isNotBlank(response.getBody())) {
                Map<String, Object> data = JSONUtil.parseObj(response.getBody());
                if ("success".equals(data.get("status"))) {
                    info.setCountry((String) data.get("country"));
                    info.setProvince((String) data.get("regionName"));
                    info.setCity((String) data.get("city"));
                    info.setIsp((String) data.get("isp"));
                }
            }
        } catch (Exception e) {
            log.warn("查询IP归属地失败: {}", ip, e);
        }
        
        // 缓存结果
        IP_CACHE.put(ip, info);
        return info;
    }
    
    // ==================== HTTP请求 ====================
    
    /**
     * 发送GET请求
     * 
     * @param url URL地址
     * @return 响应结果
     */
    public static HttpResponse get(String url) {
        return get(url, new HttpConfig());
    }
    
    /**
     * 发送GET请求
     * 
     * @param url    URL地址
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResponse get(String url, HttpConfig config) {
        return request("GET", url, null, config);
    }
    
    /**
     * 发送POST请求
     * 
     * @param url  URL地址
     * @param data 请求数据
     * @return 响应结果
     */
    public static HttpResponse post(String url, String data) {
        return post(url, data, new HttpConfig());
    }
    
    /**
     * 发送POST请求
     * 
     * @param url    URL地址
     * @param data   请求数据
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResponse post(String url, String data, HttpConfig config) {
        return request("POST", url, data, config);
    }
    
    /**
     * 发送POST JSON请求
     * 
     * @param url  URL地址
     * @param data 请求数据对象
     * @return 响应结果
     */
    public static HttpResponse postJson(String url, Object data) {
        String json = JSONUtil.toJsonStr(data);
        HttpConfig config = new HttpConfig().addHeader("Content-Type", "application/json");
        return post(url, json, config);
    }
    
    /**
     * 发送PUT请求
     * 
     * @param url  URL地址
     * @param data 请求数据
     * @return 响应结果
     */
    public static HttpResponse put(String url, String data) {
        return request("PUT", url, data, new HttpConfig());
    }
    
    /**
     * 发送DELETE请求
     * 
     * @param url URL地址
     * @return 响应结果
     */
    public static HttpResponse delete(String url) {
        return request("DELETE", url, null, new HttpConfig());
    }
    
    /**
     * 发送HTTP请求
     * 
     * @param method 请求方法
     * @param url    URL地址
     * @param data   请求数据
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResponse request(String method, String url, String data, HttpConfig config) {
        long startTime = System.currentTimeMillis();
        
        try {
            if (StrUtil.isBlank(url)) {
                return HttpResponse.failure("URL不能为空");
            }
            
            if (config == null) {
                config = new HttpConfig();
            }
            
            URL urlObj = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();
            
            // 设置请求方法
            conn.setRequestMethod(method.toUpperCase());
            
            // 设置超时时间
            conn.setConnectTimeout(config.getConnectTimeout());
            conn.setReadTimeout(config.getReadTimeout());
            
            // 设置是否跟随重定向
            conn.setInstanceFollowRedirects(config.isFollowRedirects());
            
            // 设置请求头
            conn.setRequestProperty("User-Agent", config.getUserAgent());
            for (Map.Entry<String, String> header : config.getHeaders().entrySet()) {
                conn.setRequestProperty(header.getKey(), header.getValue());
            }
            
            // 发送请求数据
            if (StrUtil.isNotBlank(data) && ("POST".equals(method) || "PUT".equals(method))) {
                conn.setDoOutput(true);
                try (java.io.OutputStream os = conn.getOutputStream()) {
                    os.write(data.getBytes(config.getCharset()));
                    os.flush();
                }
            }
            
            // 获取响应
            int statusCode = conn.getResponseCode();
            
            // 读取响应内容
            String responseBody;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream(),
                    config.getCharset()))) {
                
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                responseBody = sb.toString();
            }
            
            // 获取响应头
            Map<String, String> responseHeaders = new HashMap<>();
            for (Map.Entry<String, List<String>> entry : conn.getHeaderFields().entrySet()) {
                if (entry.getKey() != null && !entry.getValue().isEmpty()) {
                    responseHeaders.put(entry.getKey(), entry.getValue().get(0));
                }
            }
            
            // 构建响应结果
            HttpResponse response = new HttpResponse(statusCode, responseBody);
            response.setHeaders(responseHeaders);
            response.setResponseTime(System.currentTimeMillis() - startTime);
            
            log.debug("HTTP请求完成: {} {} -> {}, 耗时: {}ms", 
                     method, url, statusCode, response.getResponseTime());
            
            return response;
            
        } catch (Exception e) {
            log.error("HTTP请求失败: {} {}", method, url, e);
            HttpResponse response = HttpResponse.failure(e.getMessage());
            response.setResponseTime(System.currentTimeMillis() - startTime);
            return response;
        }
    }
    
    // ==================== 网络检测 ====================
    
    /**
     * 检查网络连接状态
     * 
     * @return 网络状态
     */
    public static NetworkStatus checkNetworkStatus() {
        return checkNetworkStatus("www.baidu.com", 80, 5000);
    }
    
    /**
     * 检查网络连接状态
     * 
     * @param host    目标主机
     * @param port    目标端口
     * @param timeout 超时时间
     * @return 网络状态
     */
    public static NetworkStatus checkNetworkStatus(String host, int port, int timeout) {
        NetworkStatus status = new NetworkStatus();
        
        try {
            // 检查DNS解析
            long dnsStart = System.currentTimeMillis();
            InetAddress address = InetAddress.getByName(host);
            status.setDnsResolved(true);
            
            // 检查网络连接
            long pingStart = System.currentTimeMillis();
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(address, port), timeout);
                status.setInternetConnected(true);
                status.setPingTime(System.currentTimeMillis() - pingStart);
            }
            
        } catch (Exception e) {
            status.setInternetConnected(false);
            status.setErrorMessage(e.getMessage());
            log.debug("网络检测失败: {}", e.getMessage());
        }
        
        return status;
    }
    
    /**
     * Ping主机
     * 
     * @param host    主机地址
     * @param timeout 超时时间
     * @return 是否可达
     */
    public static boolean ping(String host, int timeout) {
        try {
            InetAddress address = InetAddress.getByName(host);
            return address.isReachable(timeout);
        } catch (Exception e) {
            log.debug("Ping失败: {} -> {}", host, e.getMessage());
            return false;
        }
    }
    
    /**
     * 检查端口是否开放
     * 
     * @param host    主机地址
     * @param port    端口号
     * @param timeout 超时时间
     * @return 是否开放
     */
    public static boolean isPortOpen(String host, int port, int timeout) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeout);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 获取域名的IP地址
     * 
     * @param domain 域名
     * @return IP地址列表
     */
    public static List<String> resolveHost(String domain) {
        List<String> ips = new ArrayList<>();
        try {
            InetAddress[] addresses = InetAddress.getAllByName(domain);
            for (InetAddress addr : addresses) {
                ips.add(addr.getHostAddress());
            }
        } catch (Exception e) {
            log.debug("域名解析失败: {} -> {}", domain, e.getMessage());
        }
        return ips;
    }
    
    // ==================== URL处理 ====================
    
    /**
     * 验证URL格式
     * 
     * @param url URL地址
     * @return 是否有效
     */
    public static boolean isValidUrl(String url) {
        if (StrUtil.isBlank(url)) {
            return false;
        }
        
        try {
            new URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 获取URL的域名
     * 
     * @param url URL地址
     * @return 域名
     */
    public static String getDomain(String url) {
        try {
            if (StrUtil.isBlank(url)) {
                return "";
            }
            
            URL urlObj = new URL(url);
            return urlObj.getHost();
        } catch (Exception e) {
            return "";
        }
    }
    
    /**
     * 构建URL参数
     * 
     * @param params 参数映射
     * @return URL参数字符串
     */
    public static String buildUrlParams(Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        
        List<String> paramList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            if (entry.getValue() != null) {
                try {
                    String key = URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8.name());
                    String value = URLEncoder.encode(entry.getValue().toString(), StandardCharsets.UTF_8.name());
                    paramList.add(key + "=" + value);
                } catch (Exception e) {
                    log.warn("URL参数编码失败: {} = {}", entry.getKey(), entry.getValue());
                }
            }
        }
        
        return String.join("&", paramList);
    }
    
    /**
     * 解析URL参数
     * 
     * @param url URL地址
     * @return 参数映射
     */
    public static Map<String, String> parseUrlParams(String url) {
        Map<String, String> params = new HashMap<>();
        
        try {
            if (StrUtil.isBlank(url)) {
                return params;
            }
            
            URL urlObj = new URL(url);
            String query = urlObj.getQuery();
            
            if (StrUtil.isNotBlank(query)) {
                String[] pairs = query.split("&");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=", 2);
                    if (keyValue.length == 2) {
                        String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8.name());
                        String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8.name());
                        params.put(key, value);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析URL参数失败: {}", url, e);
        }
        
        return params;
    }
    
    // ==================== 业务相关方法 ====================
    
    /**
     * 发送短信验证码
     * 
     * @param mobile 手机号
     * @param code   验证码
     * @return 是否发送成功
     */
    public static boolean sendSmsCode(String mobile, String code) {
        // 这里可以集成短信服务商API
        log.info("发送短信验证码: {} -> {}", mobile, code);
        return true;
    }
    
    /**
     * 发送邮件
     * 
     * @param email   邮箱地址
     * @param subject 邮件主题
     * @param content 邮件内容
     * @return 是否发送成功
     */
    public static boolean sendEmail(String email, String subject, String content) {
        // 这里可以集成邮件服务
        log.info("发送邮件: {} -> {}", email, subject);
        return true;
    }
    
    /**
     * 推送消息到第三方服务
     * 
     * @param url     推送URL
     * @param message 消息内容
     * @return 是否推送成功
     */
    public static boolean pushMessage(String url, Object message) {
        try {
            HttpResponse response = postJson(url, message);
            return response.isSuccess();
        } catch (Exception e) {
            log.error("推送消息失败: {}", url, e);
            return false;
        }
    }
    
    /**
     * 获取外网IP地址
     * 
     * @return 外网IP地址
     */
    public static String getPublicIp() {
        try {
            // 使用多个服务确保可靠性
            String[] services = {
                "http://checkip.amazonaws.com",
                "http://icanhazip.com",
                "http://ipinfo.io/ip"
            };
            
            for (String service : services) {
                try {
                    HttpResponse response = get(service, new HttpConfig().setReadTimeout(3000));
                    if (response.isSuccess() && StrUtil.isNotBlank(response.getBody())) {
                        String ip = response.getBody().trim();
                        if (isValidIp(ip)) {
                            return ip;
                        }
                    }
                } catch (Exception e) {
                    log.debug("获取外网IP失败: {}", service);
                }
            }
        } catch (Exception e) {
            log.error("获取外网IP失败", e);
        }
        
        return "";
    }
    
    /**
     * 检查URL是否可访问
     * 
     * @param url URL地址
     * @return 是否可访问
     */
    public static boolean isUrlAccessible(String url) {
        try {
            HttpResponse response = get(url, new HttpConfig().setReadTimeout(5000));
            return response.isSuccess();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 下载文件
     * 
     * @param url      文件URL
     * @param savePath 保存路径
     * @return 是否下载成功
     */
    public static boolean downloadFile(String url, String savePath) {
        try {
            if (StrUtil.isBlank(url) || StrUtil.isBlank(savePath)) {
                return false;
            }
            
            // 使用Hutool的下载工具
            HttpUtil.downloadFile(url, savePath);
            return true;
            
        } catch (Exception e) {
            log.error("下载文件失败: {} -> {}", url, savePath, e);
            return false;
        }
    }
    
    // ==================== 缓存管理 ====================
    
    /**
     * 清理IP缓存
     */
    public static void clearIpCache() {
        IP_CACHE.clear();
        log.info("IP缓存已清理");
    }
    
    /**
     * 获取IP缓存大小
     * 
     * @return 缓存大小
     */
    public static int getIpCacheSize() {
        return IP_CACHE.size();
    }
    
    /**
     * 移除IP缓存
     * 
     * @param ip IP地址
     */
    public static void removeIpCache(String ip) {
        IP_CACHE.remove(ip);
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        log.info("NetworkUtils 初始化完成");
    }
    
    /**
     * 私有构造方法，防止实例化
     */
    private NetworkUtils() {
        throw new UnsupportedOperationException("工具类不能被实例化");
    }
}