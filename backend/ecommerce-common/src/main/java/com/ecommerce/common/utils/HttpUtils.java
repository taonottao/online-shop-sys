package com.ecommerce.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.http.Method;
import cn.hutool.json.JSONUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.nio.charset.StandardCharsets;

/**
 * HTTP工具类
 * 提供HTTP请求相关的工具方法
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class HttpUtils {

    private static final Logger log = LoggerFactory.getLogger(HttpUtils.class);

    // ==================== 常量定义 ====================

    /**
     * 默认超时时间（毫秒）
     */
    public static final int DEFAULT_TIMEOUT = 30000;

    /**
     * 默认连接超时时间（毫秒）
     */
    public static final int DEFAULT_CONNECTION_TIMEOUT = 10000;

    /**
     * 默认字符编码
     */
    public static final String DEFAULT_CHARSET = "UTF-8";

    /**
     * 常用Content-Type
     */
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_FORM = "application/x-www-form-urlencoded";
    public static final String CONTENT_TYPE_XML = "application/xml";
    public static final String CONTENT_TYPE_TEXT = "text/plain";
    public static final String CONTENT_TYPE_HTML = "text/html";
    public static final String CONTENT_TYPE_MULTIPART = "multipart/form-data";

    /**
     * 常用请求头
     */
    public static final String HEADER_USER_AGENT = "User-Agent";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_CONTENT_TYPE = "Content-Type";
    public static final String HEADER_ACCEPT = "Accept";
    public static final String HEADER_REFERER = "Referer";
    public static final String HEADER_X_FORWARDED_FOR = "X-Forwarded-For";
    public static final String HEADER_X_REAL_IP = "X-Real-IP";

    /**
     * 默认User-Agent
     */
    public static final String DEFAULT_USER_AGENT = "ECommerce-System/1.0";

    // ==================== HTTP请求配置 ====================

    /**
     * HTTP请求配置
     */
    public static class HttpConfig {
        private int timeout = DEFAULT_TIMEOUT;
        private int connectionTimeout = DEFAULT_CONNECTION_TIMEOUT;
        private String charset = DEFAULT_CHARSET;
        private Map<String, String> headers = new HashMap<>();
        private boolean followRedirects = true;
        private boolean ignoreSSL = false;
        private String userAgent = DEFAULT_USER_AGENT;
        private String proxy;
        private int retryCount = 0;
        private long retryDelay = 1000;
        
        // 构造方法
        public HttpConfig() {
            // 设置默认请求头
            headers.put(HEADER_USER_AGENT, DEFAULT_USER_AGENT);
            headers.put(HEADER_ACCEPT, "*/*");
        }
        
        // Getters and Setters
        public int getTimeout() { return timeout; }
        public HttpConfig setTimeout(int timeout) { this.timeout = timeout; return this; }
        public int getConnectionTimeout() { return connectionTimeout; }
        public HttpConfig setConnectionTimeout(int connectionTimeout) { this.connectionTimeout = connectionTimeout; return this; }
        public String getCharset() { return charset; }
        public HttpConfig setCharset(String charset) { this.charset = charset; return this; }
        public Map<String, String> getHeaders() { return headers; }
        public HttpConfig setHeaders(Map<String, String> headers) { this.headers = headers; return this; }
        public HttpConfig addHeader(String name, String value) { this.headers.put(name, value); return this; }
        public boolean isFollowRedirects() { return followRedirects; }
        public HttpConfig setFollowRedirects(boolean followRedirects) { this.followRedirects = followRedirects; return this; }
        public boolean isIgnoreSSL() { return ignoreSSL; }
        public HttpConfig setIgnoreSSL(boolean ignoreSSL) { this.ignoreSSL = ignoreSSL; return this; }
        public String getUserAgent() { return userAgent; }
        public HttpConfig setUserAgent(String userAgent) { this.userAgent = userAgent; this.headers.put(HEADER_USER_AGENT, userAgent); return this; }
        public String getProxy() { return proxy; }
        public HttpConfig setProxy(String proxy) { this.proxy = proxy; return this; }
        public int getRetryCount() { return retryCount; }
        public HttpConfig setRetryCount(int retryCount) { this.retryCount = retryCount; return this; }
        public long getRetryDelay() { return retryDelay; }
        public HttpConfig setRetryDelay(long retryDelay) { this.retryDelay = retryDelay; return this; }
    }

    /**
     * HTTP响应结果
     */
    public static class HttpResult {
        private boolean success;
        private int statusCode;
        private String body;
        private Map<String, String> headers;
        private String errorMessage;
        private long responseTime;
        
        // 构造方法
        public HttpResult() {}
        
        public HttpResult(boolean success, String errorMessage) {
            this.success = success;
            this.errorMessage = errorMessage;
        }
        
        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public int getStatusCode() { return statusCode; }
        public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }
        public Map<String, String> getHeaders() { return headers; }
        public void setHeaders(Map<String, String> headers) { this.headers = headers; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        public long getResponseTime() { return responseTime; }
        public void setResponseTime(long responseTime) { this.responseTime = responseTime; }
        
        /**
         * 获取JSON响应体
         */
        public <T> T getJsonBody(Class<T> clazz) {
            if (StrUtil.isBlank(body)) {
                return null;
            }
            try {
                return JSONUtil.toBean(body, clazz);
            } catch (Exception e) {
                log.warn("解析JSON响应失败", e);
                return null;
            }
        }
        
        /**
         * 判断是否为成功状态码
         */
        public boolean isSuccessStatus() {
            return statusCode >= 200 && statusCode < 300;
        }
    }

    // ==================== 基础HTTP请求方法 ====================

    /**
     * 执行HTTP请求
     * 
     * @param method HTTP方法
     * @param url    请求URL
     * @param config 请求配置
     * @param body   请求体
     * @return 响应结果
     */
    public static HttpResult executeRequest(Method method, String url, HttpConfig config, String body) {
        HttpResult result = new HttpResult();
        long startTime = System.currentTimeMillis();
        
        try {
            // 创建请求
            HttpRequest request = createRequest(method, url, config);
            
            // 设置请求体
            if (StrUtil.isNotBlank(body)) {
                request.body(body);
            }
            
            // 执行请求（带重试）
            HttpResponse response = executeWithRetry(request, config);
            
            // 处理响应
            result.setSuccess(true);
            result.setStatusCode(response.getStatus());
            result.setBody(response.body());
            // 转换headers类型：Map<String, List<String>> -> Map<String, String>
            Map<String, String> responseHeaders = new HashMap<>();
            response.headers().forEach((key, values) -> {
                if (values != null && !values.isEmpty()) {
                    responseHeaders.put(key, values.get(0));
                }
            });
            result.setHeaders(responseHeaders);
            result.setResponseTime(System.currentTimeMillis() - startTime);
            
        } catch (Exception e) {
            log.error("HTTP请求失败: {} {}", method, url, e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            result.setResponseTime(System.currentTimeMillis() - startTime);
        }
        
        return result;
    }

    /**
     * 创建HTTP请求
     */
    private static HttpRequest createRequest(Method method, String url, HttpConfig config) {
        HttpRequest request = HttpUtil.createRequest(method, url);
        
        // 设置超时
        request.timeout(config.getTimeout());
        request.setConnectionTimeout(config.getConnectionTimeout());
        
        // 设置字符编码
        request.charset(config.getCharset());
        
        // 设置请求头
        if (config.getHeaders() != null) {
            config.getHeaders().forEach(request::header);
        }
        
        // 设置其他配置
        request.setFollowRedirects(config.isFollowRedirects());
        
        // 忽略SSL证书
        if (config.isIgnoreSSL()) {
            try {
                // 使用Hutool的默认忽略SSL设置
                request.setHostnameVerifier((hostname, session) -> true);
            } catch (Exception e) {
                log.warn("设置忽略SSL证书失败", e);
            }
        }
        
        return request;
    }

    /**
     * 带重试的请求执行
     */
    private static HttpResponse executeWithRetry(HttpRequest request, HttpConfig config) {
        Exception lastException = null;
        
        for (int i = 0; i <= config.getRetryCount(); i++) {
            try {
                return request.execute();
            } catch (Exception e) {
                lastException = e;
                
                if (i < config.getRetryCount()) {
                    log.warn("HTTP请求失败，准备重试 ({}/{}): {}", i + 1, config.getRetryCount(), e.getMessage());
                    
                    try {
                        Thread.sleep(config.getRetryDelay());
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        
        throw new RuntimeException("HTTP请求重试失败", lastException);
    }

    // ==================== GET请求 ====================

    /**
     * GET请求
     * 
     * @param url 请求URL
     * @return 响应结果
     */
    public static HttpResult get(String url) {
        return get(url, new HttpConfig());
    }

    /**
     * GET请求
     * 
     * @param url    请求URL
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResult get(String url, HttpConfig config) {
        return executeRequest(Method.GET, url, config, null);
    }

    /**
     * GET请求（带参数）
     * 
     * @param url    请求URL
     * @param params 请求参数
     * @return 响应结果
     */
    public static HttpResult get(String url, Map<String, Object> params) {
        return get(url, params, new HttpConfig());
    }

    /**
     * GET请求（带参数）
     * 
     * @param url    请求URL
     * @param params 请求参数
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResult get(String url, Map<String, Object> params, HttpConfig config) {
        String fullUrl = buildUrlWithParams(url, params);
        return executeRequest(Method.GET, fullUrl, config, null);
    }

    // ==================== POST请求 ====================

    /**
     * POST请求（JSON）
     * 
     * @param url  请求URL
     * @param body 请求体
     * @return 响应结果
     */
    public static HttpResult postJson(String url, String body) {
        HttpConfig config = new HttpConfig().addHeader(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);
        return executeRequest(Method.POST, url, config, body);
    }

    /**
     * POST请求（JSON对象）
     * 
     * @param url    请求URL
     * @param object 请求对象
     * @return 响应结果
     */
    public static HttpResult postJson(String url, Object object) {
        String jsonBody = JSONUtil.toJsonStr(object);
        return postJson(url, jsonBody);
    }

    /**
     * POST请求（表单）
     * 
     * @param url    请求URL
     * @param params 表单参数
     * @return 响应结果
     */
    public static HttpResult postForm(String url, Map<String, Object> params) {
        return postForm(url, params, new HttpConfig());
    }

    /**
     * POST请求（表单）
     * 
     * @param url    请求URL
     * @param params 表单参数
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResult postForm(String url, Map<String, Object> params, HttpConfig config) {
        config.addHeader(HEADER_CONTENT_TYPE, CONTENT_TYPE_FORM);
        String formBody = buildFormBody(params);
        return executeRequest(Method.POST, url, config, formBody);
    }

    /**
     * POST请求
     * 
     * @param url  请求URL
     * @param body 请求体
     * @return 响应结果
     */
    public static HttpResult post(String url, String body) {
        return executeRequest(Method.POST, url, new HttpConfig(), body);
    }

    /**
     * POST请求
     * 
     * @param url    请求URL
     * @param body   请求体
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResult post(String url, String body, HttpConfig config) {
        return executeRequest(Method.POST, url, config, body);
    }

    // ==================== PUT请求 ====================

    /**
     * PUT请求（JSON）
     * 
     * @param url  请求URL
     * @param body 请求体
     * @return 响应结果
     */
    public static HttpResult putJson(String url, String body) {
        HttpConfig config = new HttpConfig().addHeader(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);
        return executeRequest(Method.PUT, url, config, body);
    }

    /**
     * PUT请求（JSON对象）
     * 
     * @param url    请求URL
     * @param object 请求对象
     * @return 响应结果
     */
    public static HttpResult putJson(String url, Object object) {
        String jsonBody = JSONUtil.toJsonStr(object);
        return putJson(url, jsonBody);
    }

    /**
     * PUT请求
     * 
     * @param url  请求URL
     * @param body 请求体
     * @return 响应结果
     */
    public static HttpResult put(String url, String body) {
        return executeRequest(Method.PUT, url, new HttpConfig(), body);
    }

    // ==================== DELETE请求 ====================

    /**
     * DELETE请求
     * 
     * @param url 请求URL
     * @return 响应结果
     */
    public static HttpResult delete(String url) {
        return executeRequest(Method.DELETE, url, new HttpConfig(), null);
    }

    /**
     * DELETE请求
     * 
     * @param url    请求URL
     * @param config 请求配置
     * @return 响应结果
     */
    public static HttpResult delete(String url, HttpConfig config) {
        return executeRequest(Method.DELETE, url, config, null);
    }

    // ==================== 异步请求 ====================

    /**
     * 异步GET请求
     * 
     * @param url 请求URL
     * @return CompletableFuture
     */
    public static CompletableFuture<HttpResult> getAsync(String url) {
        return CompletableFuture.supplyAsync(() -> get(url));
    }

    /**
     * 异步POST请求（JSON）
     * 
     * @param url  请求URL
     * @param body 请求体
     * @return CompletableFuture
     */
    public static CompletableFuture<HttpResult> postJsonAsync(String url, String body) {
        return CompletableFuture.supplyAsync(() -> postJson(url, body));
    }

    /**
     * 异步POST请求（JSON对象）
     * 
     * @param url    请求URL
     * @param object 请求对象
     * @return CompletableFuture
     */
    public static CompletableFuture<HttpResult> postJsonAsync(String url, Object object) {
        return CompletableFuture.supplyAsync(() -> postJson(url, object));
    }

    // ==================== 批量请求 ====================

    /**
     * 批量GET请求
     * 
     * @param urls URL列表
     * @return 响应结果列表
     */
    public static List<HttpResult> batchGet(List<String> urls) {
        return batchGet(urls, new HttpConfig());
    }

    /**
     * 批量GET请求
     * 
     * @param urls   URL列表
     * @param config 请求配置
     * @return 响应结果列表
     */
    public static List<HttpResult> batchGet(List<String> urls, HttpConfig config) {
        if (urls == null || urls.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<CompletableFuture<HttpResult>> futures = urls.stream()
                .map(url -> CompletableFuture.supplyAsync(() -> get(url, config)))
                .collect(Collectors.toList());
        
        return futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
    }

    // ==================== 工具方法 ====================

    /**
     * 构建带参数的URL
     * 
     * @param url    基础URL
     * @param params 参数
     * @return 完整URL
     */
    public static String buildUrlWithParams(String url, Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return url;
        }
        
        StringBuilder sb = new StringBuilder(url);
        
        if (!url.contains("?")) {
            sb.append("?");
        } else {
            sb.append("&");
        }
        
        boolean first = true;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            if (!first) {
                sb.append("&");
            }
            
            String key = urlEncode(entry.getKey());
            String value = urlEncode(String.valueOf(entry.getValue()));
            sb.append(key).append("=").append(value);
            
            first = false;
        }
        
        return sb.toString();
    }

    /**
     * 构建表单请求体
     * 
     * @param params 参数
     * @return 表单字符串
     */
    public static String buildFormBody(Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            if (!first) {
                sb.append("&");
            }
            
            String key = urlEncode(entry.getKey());
            String value = urlEncode(String.valueOf(entry.getValue()));
            sb.append(key).append("=").append(value);
            
            first = false;
        }
        
        return sb.toString();
    }

    /**
     * URL编码
     * 
     * @param str 字符串
     * @return 编码后的字符串
     */
    public static String urlEncode(String str) {
        if (StrUtil.isBlank(str)) {
            return "";
        }
        
        try {
            return URLEncoder.encode(str, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            log.warn("URL编码失败: {}", str, e);
            return str;
        }
    }

    /**
     * URL解码
     * 
     * @param str 编码字符串
     * @return 解码后的字符串
     */
    public static String urlDecode(String str) {
        if (StrUtil.isBlank(str)) {
            return "";
        }
        
        try {
            return URLDecoder.decode(str, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            log.warn("URL解码失败: {}", str, e);
            return str;
        }
    }

    /**
     * 解析查询字符串
     * 
     * @param queryString 查询字符串
     * @return 参数Map
     */
    public static Map<String, String> parseQueryString(String queryString) {
        Map<String, String> params = new HashMap<>();
        
        if (StrUtil.isBlank(queryString)) {
            return params;
        }
        
        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                String key = urlDecode(keyValue[0]);
                String value = urlDecode(keyValue[1]);
                params.put(key, value);
            }
        }
        
        return params;
    }

    /**
     * 判断URL是否有效
     * 
     * @param url URL字符串
     * @return 是否有效
     */
    public static boolean isValidUrl(String url) {
        if (StrUtil.isBlank(url)) {
            return false;
        }
        
        try {
            new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取域名
     * 
     * @param url URL字符串
     * @return 域名
     */
    public static String getDomain(String url) {
        if (StrUtil.isBlank(url)) {
            return null;
        }
        
        try {
            java.net.URL urlObj = new java.net.URL(url);
            return urlObj.getHost();
        } catch (Exception e) {
            log.warn("获取域名失败: {}", url, e);
            return null;
        }
    }

    // ==================== Servlet相关工具 ====================

    /**
     * 获取当前请求
     * 
     * @return HttpServletRequest
     */
    public static HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取当前响应
     * 
     * @return HttpServletResponse
     */
    public static HttpServletResponse getCurrentResponse() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getResponse() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取请求参数
     * 
     * @param request 请求对象
     * @return 参数Map
     */
    public static Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        
        if (request == null) {
            return params;
        }
        
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String paramValue = request.getParameter(paramName);
            params.put(paramName, paramValue);
        }
        
        return params;
    }

    /**
     * 获取请求头
     * 
     * @param request 请求对象
     * @return 请求头Map
     */
    public static Map<String, String> getRequestHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        
        if (request == null) {
            return headers;
        }
        
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            headers.put(headerName, headerValue);
        }
        
        return headers;
    }

    /**
     * 获取请求URL
     * 
     * @param request 请求对象
     * @return 完整URL
     */
    public static String getRequestUrl(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        StringBuffer url = request.getRequestURL();
        String queryString = request.getQueryString();
        
        if (StrUtil.isNotBlank(queryString)) {
            url.append("?").append(queryString);
        }
        
        return url.toString();
    }

    /**
     * 判断是否为Ajax请求
     * 
     * @param request 请求对象
     * @return 是否为Ajax请求
     */
    public static boolean isAjaxRequest(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        
        String xRequestedWith = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(xRequestedWith);
    }

    /**
     * 输出JSON响应
     * 
     * @param response 响应对象
     * @param object   响应对象
     */
    public static void writeJsonResponse(HttpServletResponse response, Object object) {
        writeResponse(response, JSONUtil.toJsonStr(object), CONTENT_TYPE_JSON);
    }

    /**
     * 输出响应
     * 
     * @param response    响应对象
     * @param content     响应内容
     * @param contentType 内容类型
     */
    public static void writeResponse(HttpServletResponse response, String content, String contentType) {
        if (response == null) {
            return;
        }
        
        try {
            response.setContentType(contentType + ";charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            
            try (PrintWriter writer = response.getWriter()) {
                writer.write(content);
                writer.flush();
            }
            
        } catch (IOException e) {
            log.error("输出响应失败", e);
        }
    }

    // ==================== 业务相关方法 ====================

    /**
     * 调用第三方支付接口
     * 
     * @param url     接口URL
     * @param params  请求参数
     * @param headers 请求头
     * @return 响应结果
     */
    public static HttpResult callPaymentApi(String url, Map<String, Object> params, Map<String, String> headers) {
        HttpConfig config = new HttpConfig()
                .setTimeout(60000)
                .setRetryCount(2)
                .setRetryDelay(2000);
        
        if (headers != null) {
            config.setHeaders(headers);
        }
        
        return postJson(url, params);
    }

    /**
     * 调用短信接口
     * 
     * @param url     接口URL
     * @param params  请求参数
     * @param headers 请求头
     * @return 响应结果
     */
    public static HttpResult callSmsApi(String url, Map<String, Object> params, Map<String, String> headers) {
        HttpConfig config = new HttpConfig()
                .setTimeout(30000)
                .setRetryCount(1);
        
        if (headers != null) {
            config.setHeaders(headers);
        }
        
        return postJson(url, params);
    }

    /**
     * 调用物流查询接口
     * 
     * @param url        接口URL
     * @param trackingNo 运单号
     * @return 响应结果
     */
    public static HttpResult queryLogistics(String url, String trackingNo) {
        Map<String, Object> params = Map.of("trackingNo", trackingNo);
        return get(url, params);
    }

    /**
     * 上报数据到统计平台
     * 
     * @param url  统计接口URL
     * @param data 统计数据
     * @return 响应结果
     */
    public static HttpResult reportStatistics(String url, Object data) {
        HttpConfig config = new HttpConfig()
                .setTimeout(10000)
                .setRetryCount(0); // 统计数据上报失败不重试
        
        return postJson(url, data);
    }

    /**
     * 健康检查
     * 
     * @param url 健康检查URL
     * @return 是否健康
     */
    public static boolean healthCheck(String url) {
        HttpConfig config = new HttpConfig()
                .setTimeout(5000)
                .setRetryCount(0);
        
        HttpResult result = get(url, config);
        return result.isSuccess() && result.isSuccessStatus();
    }

    /**
     * 批量健康检查
     * 
     * @param urls URL列表
     * @return 健康状态Map
     */
    public static Map<String, Boolean> batchHealthCheck(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return Collections.emptyMap();
        }
        
        Map<String, Boolean> results = new HashMap<>();
        
        List<CompletableFuture<Void>> futures = urls.stream()
                .map(url -> CompletableFuture.runAsync(() -> {
                    boolean healthy = healthCheck(url);
                    synchronized (results) {
                        results.put(url, healthy);
                    }
                }))
                .collect(Collectors.toList());
        
        // 等待所有检查完成，最多等待10秒
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                            .get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("批量健康检查超时", e);
        }
        
        return results;
    }

    /**
     * 下载文件
     * 
     * @param url      文件URL
     * @param savePath 保存路径
     * @return 是否成功
     */
    public static boolean downloadFile(String url, String savePath) {
        try {
            HttpConfig config = new HttpConfig()
                    .setTimeout(300000) // 5分钟超时
                    .setFollowRedirects(true);
            
            HttpResult result = get(url, config);
            if (result.isSuccess() && result.isSuccessStatus()) {
                FileUtils.FileResult fileResult = FileUtils.writeBytesToFile(savePath, result.getBody().getBytes(StandardCharsets.UTF_8));
        return fileResult.isSuccess();
            }
            
            return false;
            
        } catch (Exception e) {
            log.error("下载文件失败: {} -> {}", url, savePath, e);
            return false;
        }
    }
}