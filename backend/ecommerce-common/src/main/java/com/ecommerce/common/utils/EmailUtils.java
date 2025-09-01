package com.ecommerce.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.*;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 邮件工具类
 * 提供邮件发送相关的工具方法
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Component
public class EmailUtils {

    private static final Logger log = LoggerFactory.getLogger(EmailUtils.class);

    // ==================== 配置属性 ====================

    @Value("${email.host:smtp.qq.com}")
    private static String defaultHost;

    @Value("${email.port:587}")
    private static int defaultPort;

    @Value("${email.username:}")
    private static String defaultUsername;

    @Value("${email.password:}")
    private static String defaultPassword;

    @Value("${email.from:}")
    private static String defaultFrom;

    @Value("${email.ssl:true}")
    private static boolean defaultSsl;

    // ==================== 常量定义 ====================

    /**
     * 默认字符编码
     */
    public static final String DEFAULT_CHARSET = "UTF-8";

    /**
     * 邮件内容类型
     */
    public static final String CONTENT_TYPE_TEXT = "text/plain";
    public static final String CONTENT_TYPE_HTML = "text/html";

    /**
     * 邮件优先级
     */
    public static final String PRIORITY_HIGH = "1";
    public static final String PRIORITY_NORMAL = "3";
    public static final String PRIORITY_LOW = "5";

    /**
     * 发送统计
     */
    private static final AtomicInteger totalSent = new AtomicInteger(0);
    private static final AtomicInteger totalFailed = new AtomicInteger(0);
    private static final Map<String, AtomicInteger> templateStats = new ConcurrentHashMap<>();

    // ==================== 邮件配置 ====================

    /**
     * 邮件账户配置
     */
    public static class EmailConfig {
        private String host;
        private int port;
        private String username;
        private String password;
        private String from;
        private String fromName;
        private boolean ssl;
        private boolean auth;
        private int timeout;
        private String charset;
        
        // 构造方法
        public EmailConfig() {
            this.host = defaultHost;
            this.port = defaultPort;
            this.username = defaultUsername;
            this.password = defaultPassword;
            this.from = defaultFrom;
            this.ssl = defaultSsl;
            this.auth = true;
            this.timeout = 30000;
            this.charset = DEFAULT_CHARSET;
        }
        
        public EmailConfig(String host, int port, String username, String password) {
            this();
            this.host = host;
            this.port = port;
            this.username = username;
            this.password = password;
            this.from = username;
        }
        
        // Getters and Setters
        public String getHost() { return host; }
        public EmailConfig setHost(String host) { this.host = host; return this; }
        public int getPort() { return port; }
        public EmailConfig setPort(int port) { this.port = port; return this; }
        public String getUsername() { return username; }
        public EmailConfig setUsername(String username) { this.username = username; return this; }
        public String getPassword() { return password; }
        public EmailConfig setPassword(String password) { this.password = password; return this; }
        public String getFrom() { return from; }
        public EmailConfig setFrom(String from) { this.from = from; return this; }
        public String getFromName() { return fromName; }
        public EmailConfig setFromName(String fromName) { this.fromName = fromName; return this; }
        public boolean isSsl() { return ssl; }
        public EmailConfig setSsl(boolean ssl) { this.ssl = ssl; return this; }
        public boolean isAuth() { return auth; }
        public EmailConfig setAuth(boolean auth) { this.auth = auth; return this; }
        public int getTimeout() { return timeout; }
        public EmailConfig setTimeout(int timeout) { this.timeout = timeout; return this; }
        public String getCharset() { return charset; }
        public EmailConfig setCharset(String charset) { this.charset = charset; return this; }
        
        /**
         * 转换为Hutool的MailAccount
         */
        public MailAccount toMailAccount() {
            MailAccount account = new MailAccount();
            account.setHost(host);
            account.setPort(port);
            account.setUser(username);
            account.setPass(password);
            account.setFrom(from);
            account.setSslEnable(ssl);
            account.setAuth(auth);
            account.setTimeout(timeout);
            account.setCharset(java.nio.charset.Charset.forName(charset));
            return account;
        }
    }

    /**
     * 邮件内容
     */
    public static class EmailContent {
        private String subject;
        private String content;
        private String contentType;
        private List<String> to;
        private List<String> cc;
        private List<String> bcc;
        private List<EmailAttachment> attachments;
        private String priority;
        private Map<String, String> headers;
        
        // 构造方法
        public EmailContent() {
            this.to = new ArrayList<>();
            this.cc = new ArrayList<>();
            this.bcc = new ArrayList<>();
            this.attachments = new ArrayList<>();
            this.contentType = CONTENT_TYPE_TEXT;
            this.priority = PRIORITY_NORMAL;
            this.headers = new HashMap<>();
        }
        
        public EmailContent(String subject, String content) {
            this();
            this.subject = subject;
            this.content = content;
        }
        
        // Getters and Setters
        public String getSubject() { return subject; }
        public EmailContent setSubject(String subject) { this.subject = subject; return this; }
        public String getContent() { return content; }
        public EmailContent setContent(String content) { this.content = content; return this; }
        public String getContentType() { return contentType; }
        public EmailContent setContentType(String contentType) { this.contentType = contentType; return this; }
        public List<String> getTo() { return to; }
        public EmailContent setTo(List<String> to) { this.to = to; return this; }
        public EmailContent addTo(String email) { this.to.add(email); return this; }
        public EmailContent addTo(String... emails) { Collections.addAll(this.to, emails); return this; }
        public List<String> getCc() { return cc; }
        public EmailContent setCc(List<String> cc) { this.cc = cc; return this; }
        public EmailContent addCc(String email) { this.cc.add(email); return this; }
        public EmailContent addCc(String... emails) { Collections.addAll(this.cc, emails); return this; }
        public List<String> getBcc() { return bcc; }
        public EmailContent setBcc(List<String> bcc) { this.bcc = bcc; return this; }
        public EmailContent addBcc(String email) { this.bcc.add(email); return this; }
        public EmailContent addBcc(String... emails) { Collections.addAll(this.bcc, emails); return this; }
        public List<EmailAttachment> getAttachments() { return attachments; }
        public EmailContent setAttachments(List<EmailAttachment> attachments) { this.attachments = attachments; return this; }
        public EmailContent addAttachment(EmailAttachment attachment) { this.attachments.add(attachment); return this; }
        public EmailContent addAttachment(String filePath) { return addAttachment(new EmailAttachment(filePath)); }
        public EmailContent addAttachment(String filePath, String fileName) { return addAttachment(new EmailAttachment(filePath, fileName)); }
        public String getPriority() { return priority; }
        public EmailContent setPriority(String priority) { this.priority = priority; return this; }
        public Map<String, String> getHeaders() { return headers; }
        public EmailContent setHeaders(Map<String, String> headers) { this.headers = headers; return this; }
        public EmailContent addHeader(String name, String value) { this.headers.put(name, value); return this; }
        
        /**
         * 设置为HTML内容
         */
        public EmailContent asHtml() {
            this.contentType = CONTENT_TYPE_HTML;
            return this;
        }
        
        /**
         * 设置为高优先级
         */
        public EmailContent asHighPriority() {
            this.priority = PRIORITY_HIGH;
            return this;
        }
        
        /**
         * 设置为低优先级
         */
        public EmailContent asLowPriority() {
            this.priority = PRIORITY_LOW;
            return this;
        }
    }

    /**
     * 邮件附件
     */
    public static class EmailAttachment {
        private String filePath;
        private String fileName;
        private String contentType;
        private byte[] data;
        
        // 构造方法
        public EmailAttachment() {}
        
        public EmailAttachment(String filePath) {
            this.filePath = filePath;
            this.fileName = new File(filePath).getName();
        }
        
        public EmailAttachment(String filePath, String fileName) {
            this.filePath = filePath;
            this.fileName = fileName;
        }
        
        public EmailAttachment(byte[] data, String fileName) {
            this.data = data;
            this.fileName = fileName;
        }
        
        // Getters and Setters
        public String getFilePath() { return filePath; }
        public void setFilePath(String filePath) { this.filePath = filePath; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public String getContentType() { return contentType; }
        public void setContentType(String contentType) { this.contentType = contentType; }
        public byte[] getData() { return data; }
        public void setData(byte[] data) { this.data = data; }
    }

    /**
     * 邮件发送结果
     */
    public static class EmailResult {
        private boolean success;
        private String messageId;
        private String errorMessage;
        private long sendTime;
        private int recipientCount;
        
        // 构造方法
        public EmailResult() {}
        
        public EmailResult(boolean success, String errorMessage) {
            this.success = success;
            this.errorMessage = errorMessage;
        }
        
        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessageId() { return messageId; }
        public void setMessageId(String messageId) { this.messageId = messageId; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        public long getSendTime() { return sendTime; }
        public void setSendTime(long sendTime) { this.sendTime = sendTime; }
        public int getRecipientCount() { return recipientCount; }
        public void setRecipientCount(int recipientCount) { this.recipientCount = recipientCount; }
    }

    // ==================== 基础邮件发送方法 ====================

    /**
     * 发送邮件
     * 
     * @param config  邮件配置
     * @param content 邮件内容
     * @return 发送结果
     */
    public static EmailResult sendEmail(EmailConfig config, EmailContent content) {
        EmailResult result = new EmailResult();
        long startTime = System.currentTimeMillis();
        
        try {
            // 参数验证
            if (!validateEmailParams(config, content)) {
                result.setSuccess(false);
                result.setErrorMessage("邮件参数验证失败");
                return result;
            }
            
            // 创建邮件会话
            Session session = createEmailSession(config);
            
            // 创建邮件消息
            MimeMessage message = createMimeMessage(session, config, content);
            
            // 发送邮件
            Transport.send(message);
            
            // 设置结果
            result.setSuccess(true);
            result.setMessageId(message.getMessageID());
            result.setSendTime(System.currentTimeMillis() - startTime);
            result.setRecipientCount(content.getTo().size() + content.getCc().size() + content.getBcc().size());
            
            // 更新统计
            totalSent.incrementAndGet();
            
            log.info("邮件发送成功: {} -> {}", content.getSubject(), content.getTo());
            
        } catch (Exception e) {
            log.error("邮件发送失败: {}", content.getSubject(), e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            result.setSendTime(System.currentTimeMillis() - startTime);
            
            // 更新统计
            totalFailed.incrementAndGet();
        }
        
        return result;
    }

    /**
     * 使用默认配置发送邮件
     * 
     * @param content 邮件内容
     * @return 发送结果
     */
    public static EmailResult sendEmail(EmailContent content) {
        return sendEmail(new EmailConfig(), content);
    }

    /**
     * 验证邮件参数
     */
    private static boolean validateEmailParams(EmailConfig config, EmailContent content) {
        if (config == null || content == null) {
            return false;
        }
        
        if (StrUtil.isBlank(config.getHost()) || StrUtil.isBlank(config.getUsername()) || 
            StrUtil.isBlank(config.getPassword()) || StrUtil.isBlank(config.getFrom())) {
            log.error("邮件配置不完整");
            return false;
        }
        
        if (StrUtil.isBlank(content.getSubject()) || StrUtil.isBlank(content.getContent())) {
            log.error("邮件主题或内容为空");
            return false;
        }
        
        if (content.getTo().isEmpty()) {
            log.error("收件人为空");
            return false;
        }
        
        // 验证邮箱格式
        for (String email : content.getTo()) {
            if (!ValidationUtils.isValidEmail(email)) {
                log.error("收件人邮箱格式错误: {}", email);
                return false;
            }
        }
        
        return true;
    }

    /**
     * 创建邮件会话
     */
    private static Session createEmailSession(EmailConfig config) {
        Properties props = new Properties();
        props.put("mail.smtp.host", config.getHost());
        props.put("mail.smtp.port", config.getPort());
        props.put("mail.smtp.auth", config.isAuth());
        props.put("mail.smtp.timeout", config.getTimeout());
        props.put("mail.smtp.connectiontimeout", config.getTimeout());
        
        if (config.isSsl()) {
            props.put("mail.smtp.ssl.enable", true);
            props.put("mail.smtp.ssl.trust", config.getHost());
        } else {
            props.put("mail.smtp.starttls.enable", true);
        }
        
        Authenticator authenticator = new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.getUsername(), config.getPassword());
            }
        };
        
        return Session.getInstance(props, authenticator);
    }

    /**
     * 创建邮件消息
     */
    private static MimeMessage createMimeMessage(Session session, EmailConfig config, EmailContent content) 
            throws MessagingException, UnsupportedEncodingException {
        
        MimeMessage message = new MimeMessage(session);
        
        // 设置发件人
        String fromName = StrUtil.isNotBlank(config.getFromName()) ? config.getFromName() : config.getFrom();
        message.setFrom(new InternetAddress(config.getFrom(), fromName, config.getCharset()));
        
        // 设置收件人
        for (String to : content.getTo()) {
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
        }
        
        // 设置抄送
        for (String cc : content.getCc()) {
            message.addRecipient(Message.RecipientType.CC, new InternetAddress(cc));
        }
        
        // 设置密送
        for (String bcc : content.getBcc()) {
            message.addRecipient(Message.RecipientType.BCC, new InternetAddress(bcc));
        }
        
        // 设置主题
        message.setSubject(content.getSubject(), config.getCharset());
        
        // 设置内容
        if (content.getAttachments().isEmpty()) {
            // 无附件
            message.setContent(content.getContent(), content.getContentType() + ";charset=" + config.getCharset());
        } else {
            // 有附件
            MimeMultipart multipart = new MimeMultipart();
            
            // 添加正文
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setContent(content.getContent(), content.getContentType() + ";charset=" + config.getCharset());
            multipart.addBodyPart(textPart);
            
            // 添加附件
            for (EmailAttachment attachment : content.getAttachments()) {
                MimeBodyPart attachPart = new MimeBodyPart();
                
                if (attachment.getData() != null) {
                    // 字节数组附件
                    attachPart.setDataHandler(new DataHandler(attachment.getData(), "application/octet-stream"));
                } else {
                    // 文件附件
                    DataSource source = new FileDataSource(attachment.getFilePath());
                    attachPart.setDataHandler(new DataHandler(source));
                }
                
                attachPart.setFileName(MimeUtility.encodeText(attachment.getFileName(), config.getCharset(), "B"));
                multipart.addBodyPart(attachPart);
            }
            
            message.setContent(multipart);
        }
        
        // 设置优先级
        message.setHeader("X-Priority", content.getPriority());
        
        // 设置自定义头
        for (Map.Entry<String, String> header : content.getHeaders().entrySet()) {
            message.setHeader(header.getKey(), header.getValue());
        }
        
        // 设置发送时间
        message.setSentDate(new Date());
        
        return message;
    }

    // ==================== 简化发送方法 ====================

    /**
     * 发送文本邮件
     * 
     * @param to      收件人
     * @param subject 主题
     * @param content 内容
     * @return 发送结果
     */
    public static EmailResult sendTextEmail(String to, String subject, String content) {
        EmailContent emailContent = new EmailContent(subject, content)
                .addTo(to)
                .setContentType(CONTENT_TYPE_TEXT);
        
        return sendEmail(emailContent);
    }

    /**
     * 发送HTML邮件
     * 
     * @param to      收件人
     * @param subject 主题
     * @param content HTML内容
     * @return 发送结果
     */
    public static EmailResult sendHtmlEmail(String to, String subject, String content) {
        EmailContent emailContent = new EmailContent(subject, content)
                .addTo(to)
                .setContentType(CONTENT_TYPE_HTML);
        
        return sendEmail(emailContent);
    }

    /**
     * 发送带附件的邮件
     * 
     * @param to          收件人
     * @param subject     主题
     * @param content     内容
     * @param attachments 附件路径列表
     * @return 发送结果
     */
    public static EmailResult sendEmailWithAttachments(String to, String subject, String content, List<String> attachments) {
        EmailContent emailContent = new EmailContent(subject, content)
                .addTo(to)
                .setContentType(CONTENT_TYPE_TEXT);
        
        if (attachments != null) {
            for (String attachment : attachments) {
                emailContent.addAttachment(attachment);
            }
        }
        
        return sendEmail(emailContent);
    }

    /**
     * 批量发送邮件
     * 
     * @param recipients 收件人列表
     * @param subject    主题
     * @param content    内容
     * @return 发送结果列表
     */
    public static List<EmailResult> sendBatchEmails(List<String> recipients, String subject, String content) {
        List<EmailResult> results = new ArrayList<>();
        
        if (recipients == null || recipients.isEmpty()) {
            return results;
        }
        
        for (String recipient : recipients) {
            EmailResult result = sendTextEmail(recipient, subject, content);
            results.add(result);
        }
        
        return results;
    }

    // ==================== 异步发送方法 ====================

    /**
     * 异步发送邮件
     * 
     * @param config  邮件配置
     * @param content 邮件内容
     * @return CompletableFuture
     */
    public static CompletableFuture<EmailResult> sendEmailAsync(EmailConfig config, EmailContent content) {
        return CompletableFuture.supplyAsync(() -> sendEmail(config, content));
    }

    /**
     * 异步发送邮件
     * 
     * @param content 邮件内容
     * @return CompletableFuture
     */
    public static CompletableFuture<EmailResult> sendEmailAsync(EmailContent content) {
        return CompletableFuture.supplyAsync(() -> sendEmail(content));
    }

    /**
     * 异步发送文本邮件
     * 
     * @param to      收件人
     * @param subject 主题
     * @param content 内容
     * @return CompletableFuture
     */
    public static CompletableFuture<EmailResult> sendTextEmailAsync(String to, String subject, String content) {
        return CompletableFuture.supplyAsync(() -> sendTextEmail(to, subject, content));
    }

    /**
     * 异步批量发送邮件
     * 
     * @param recipients 收件人列表
     * @param subject    主题
     * @param content    内容
     * @return CompletableFuture
     */
    public static CompletableFuture<List<EmailResult>> sendBatchEmailsAsync(List<String> recipients, String subject, String content) {
        return CompletableFuture.supplyAsync(() -> sendBatchEmails(recipients, subject, content));
    }

    // ==================== 邮件模板方法 ====================

    /**
     * 发送验证码邮件
     * 
     * @param to   收件人
     * @param code 验证码
     * @return 发送结果
     */
    public static EmailResult sendVerificationCode(String to, String code) {
        String subject = "【电商系统】邮箱验证码";
        String content = String.format(
                "您的验证码是：%s\n\n" +
                "验证码有效期为5分钟，请及时使用。\n" +
                "如果这不是您的操作，请忽略此邮件。\n\n" +
                "此邮件由系统自动发送，请勿回复。",
                code
        );
        
        EmailResult result = sendTextEmail(to, subject, content);
        updateTemplateStats("verification_code");
        return result;
    }

    /**
     * 发送注册欢迎邮件
     * 
     * @param to       收件人
     * @param username 用户名
     * @return 发送结果
     */
    public static EmailResult sendWelcomeEmail(String to, String username) {
        String subject = "【电商系统】欢迎注册";
        String content = String.format(
                "亲爱的 %s，\n\n" +
                "欢迎注册电商系统！\n\n" +
                "您的账户已成功创建，现在可以开始购物之旅了。\n" +
                "如有任何问题，请联系客服。\n\n" +
                "祝您购物愉快！\n\n" +
                "电商系统团队",
                username
        );
        
        EmailResult result = sendTextEmail(to, subject, content);
        updateTemplateStats("welcome");
        return result;
    }

    /**
     * 发送密码重置邮件
     * 
     * @param to       收件人
     * @param username 用户名
     * @param resetUrl 重置链接
     * @return 发送结果
     */
    public static EmailResult sendPasswordResetEmail(String to, String username, String resetUrl) {
        String subject = "【电商系统】密码重置";
        String content = String.format(
                "亲爱的 %s，\n\n" +
                "您请求重置密码。请点击以下链接重置您的密码：\n\n" +
                "%s\n\n" +
                "此链接有效期为30分钟。\n" +
                "如果这不是您的操作，请忽略此邮件。\n\n" +
                "电商系统团队",
                username, resetUrl
        );
        
        EmailResult result = sendTextEmail(to, subject, content);
        updateTemplateStats("password_reset");
        return result;
    }

    /**
     * 发送订单确认邮件
     * 
     * @param to        收件人
     * @param orderNo   订单号
     * @param amount    订单金额
     * @param orderUrl  订单详情链接
     * @return 发送结果
     */
    public static EmailResult sendOrderConfirmEmail(String to, String orderNo, String amount, String orderUrl) {
        String subject = "【电商系统】订单确认 - " + orderNo;
        String content = String.format(
                "您的订单已确认！\n\n" +
                "订单号：%s\n" +
                "订单金额：%s\n\n" +
                "查看订单详情：%s\n\n" +
                "感谢您的购买！\n\n" +
                "电商系统团队",
                orderNo, amount, orderUrl
        );
        
        EmailResult result = sendTextEmail(to, subject, content);
        updateTemplateStats("order_confirm");
        return result;
    }

    /**
     * 发送发货通知邮件
     * 
     * @param to          收件人
     * @param orderNo     订单号
     * @param trackingNo  运单号
     * @param trackingUrl 物流跟踪链接
     * @return 发送结果
     */
    public static EmailResult sendShippingNotification(String to, String orderNo, String trackingNo, String trackingUrl) {
        String subject = "【电商系统】订单已发货 - " + orderNo;
        String content = String.format(
                "您的订单已发货！\n\n" +
                "订单号：%s\n" +
                "运单号：%s\n\n" +
                "跟踪物流：%s\n\n" +
                "预计3-7个工作日送达，请注意查收。\n\n" +
                "电商系统团队",
                orderNo, trackingNo, trackingUrl
        );
        
        EmailResult result = sendTextEmail(to, subject, content);
        updateTemplateStats("shipping_notification");
        return result;
    }

    /**
     * 发送促销活动邮件
     * 
     * @param to          收件人
     * @param activityTitle 活动标题
     * @param activityUrl   活动链接
     * @return 发送结果
     */
    public static EmailResult sendPromotionEmail(String to, String activityTitle, String activityUrl) {
        String subject = "【电商系统】" + activityTitle;
        String content = String.format(
                "精彩活动来袭！\n\n" +
                "%s\n\n" +
                "立即参与：%s\n\n" +
                "机会难得，不要错过！\n\n" +
                "电商系统团队",
                activityTitle, activityUrl
        );
        
        EmailResult result = sendTextEmail(to, subject, content);
        updateTemplateStats("promotion");
        return result;
    }

    // ==================== 工具方法 ====================

    /**
     * 验证邮箱格式
     * 
     * @param email 邮箱地址
     * @return 是否有效
     */
    public static boolean isValidEmail(String email) {
        return ValidationUtils.isValidEmail(email);
    }

    /**
     * 提取邮箱域名
     * 
     * @param email 邮箱地址
     * @return 域名
     */
    public static String getEmailDomain(String email) {
        if (StrUtil.isBlank(email) || !email.contains("@")) {
            return null;
        }
        
        return email.substring(email.lastIndexOf("@") + 1);
    }

    /**
     * 掩码邮箱地址
     * 
     * @param email 邮箱地址
     * @return 掩码后的邮箱
     */
    public static String maskEmail(String email) {
        if (StrUtil.isBlank(email) || !email.contains("@")) {
            return email;
        }
        
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];
        
        if (username.length() <= 2) {
            return username.charAt(0) + "*@" + domain;
        } else {
            return username.charAt(0) + "***" + username.charAt(username.length() - 1) + "@" + domain;
        }
    }

    /**
     * 生成邮件模板
     * 
     * @param template   模板内容
     * @param parameters 参数Map
     * @return 生成的内容
     */
    public static String generateFromTemplate(String template, Map<String, Object> parameters) {
        if (StrUtil.isBlank(template) || parameters == null || parameters.isEmpty()) {
            return template;
        }
        
        String result = template;
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String value = String.valueOf(entry.getValue());
            result = result.replace(placeholder, value);
        }
        
        return result;
    }

    /**
     * 检查邮件服务器连接
     * 
     * @param config 邮件配置
     * @return 是否连接成功
     */
    public static boolean testConnection(EmailConfig config) {
        try {
            Session session = createEmailSession(config);
            Transport transport = session.getTransport("smtp");
            transport.connect(config.getHost(), config.getPort(), config.getUsername(), config.getPassword());
            transport.close();
            return true;
        } catch (Exception e) {
            log.error("邮件服务器连接测试失败", e);
            return false;
        }
    }

    // ==================== 统计方法 ====================

    /**
     * 更新模板统计
     */
    private static void updateTemplateStats(String templateName) {
        templateStats.computeIfAbsent(templateName, k -> new AtomicInteger(0)).incrementAndGet();
    }

    /**
     * 获取发送统计
     * 
     * @return 统计信息
     */
    public static Map<String, Object> getSendStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSent", totalSent.get());
        stats.put("totalFailed", totalFailed.get());
        stats.put("successRate", calculateSuccessRate());
        stats.put("templateStats", new HashMap<>(templateStats));
        return stats;
    }

    /**
     * 计算成功率
     */
    private static double calculateSuccessRate() {
        int total = totalSent.get() + totalFailed.get();
        if (total == 0) {
            return 0.0;
        }
        return (double) totalSent.get() / total * 100;
    }

    /**
     * 重置统计
     */
    public static void resetStatistics() {
        totalSent.set(0);
        totalFailed.set(0);
        templateStats.clear();
    }

    /**
     * 获取模板使用统计
     * 
     * @param templateName 模板名称
     * @return 使用次数
     */
    public static int getTemplateUsageCount(String templateName) {
        AtomicInteger count = templateStats.get(templateName);
        return count != null ? count.get() : 0;
    }

    // ==================== 使用Hutool的简化方法 ====================

    /**
     * 使用Hutool发送简单邮件
     * 
     * @param to      收件人
     * @param subject 主题
     * @param content 内容
     * @param isHtml  是否HTML
     * @return 是否成功
     */
    public static boolean sendSimpleEmail(String to, String subject, String content, boolean isHtml) {
        try {
            MailAccount account = new EmailConfig().toMailAccount();
            
            if (isHtml) {
                MailUtil.send(account, to, subject, content, true);
            } else {
                MailUtil.send(account, to, subject, content, false);
            }
            
            totalSent.incrementAndGet();
            return true;
            
        } catch (Exception e) {
            log.error("发送简单邮件失败", e);
            totalFailed.incrementAndGet();
            return false;
        }
    }

    /**
     * 使用Hutool发送带附件的邮件
     * 
     * @param to          收件人
     * @param subject     主题
     * @param content     内容
     * @param isHtml      是否HTML
     * @param attachments 附件文件列表
     * @return 是否成功
     */
    public static boolean sendEmailWithFiles(String to, String subject, String content, boolean isHtml, File... attachments) {
        try {
            MailAccount account = new EmailConfig().toMailAccount();
            MailUtil.send(account, to, subject, content, isHtml, attachments);
            
            totalSent.incrementAndGet();
            return true;
            
        } catch (Exception e) {
            log.error("发送带附件邮件失败", e);
            totalFailed.incrementAndGet();
            return false;
        }
    }
}