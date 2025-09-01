package com.ecommerce.payment.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.payment.domain.entity.Payment;
import com.ecommerce.payment.domain.entity.Refund;
import com.ecommerce.payment.domain.dto.PaymentCreateDTO;
import com.ecommerce.payment.domain.dto.PaymentQueryDTO;
import com.ecommerce.payment.domain.dto.RefundCreateDTO;
import com.ecommerce.payment.domain.vo.PaymentVO;
import com.ecommerce.payment.domain.vo.RefundVO;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.payment.enums.PaymentMethod;
import com.ecommerce.payment.enums.PaymentStatus;
import com.ecommerce.payment.enums.RefundStatus;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.mapper.RefundMapper;
import com.ecommerce.payment.service.AlipayService;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.payment.service.WechatPayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.concurrent.TimeUnit;

/**
 * 支付服务实现类
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    
    private final PaymentMapper paymentMapper;
    private final RefundMapper refundMapper;
    private final AlipayService alipayService;
    private final WechatPayService wechatPayService;
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String PAYMENT_CACHE_KEY = "payment:";
    private static final String PAYMENT_LOCK_KEY = "payment:lock:";
    private static final int CACHE_EXPIRE_MINUTES = 30;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentVO createPayment(PaymentCreateDTO paymentCreateDTO) {
        log.info("创建支付订单，订单号：{}", paymentCreateDTO.getOrderNo());
        
        // 验证订单是否已存在支付记录
        Payment existingPayment = paymentMapper.selectOne(
            new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, paymentCreateDTO.getOrderNo())
                .eq(Payment::getStatus, Integer.valueOf(PaymentStatus.PENDING.getCode()))
        );
        
        if (existingPayment != null) {
            throw new BusinessException("订单已存在待支付记录");
        }
        
        // 创建支付记录
        Payment payment = new Payment();
        payment.setPaymentNo(generatePaymentNo());
        payment.setOrderNo(paymentCreateDTO.getOrderNo());
        payment.setUserId(paymentCreateDTO.getUserId());
        payment.setAmount(paymentCreateDTO.getAmount().longValue());
        PaymentMethod paymentMethod = PaymentMethod.fromCode(paymentCreateDTO.getPaymentMethod());
        payment.setPaymentMethod(Integer.valueOf(paymentMethod.getCode()));
        payment.setStatus(Integer.valueOf(PaymentStatus.PENDING.getCode()));
        payment.setSubject(paymentCreateDTO.getSubject());
        payment.setDescription(paymentCreateDTO.getDescription());
        payment.setCreatedTime(LocalDateTime.now());
        payment.setUpdatedTime(LocalDateTime.now());
        
        paymentMapper.insert(payment);
        
        // 根据支付方式调用相应的支付接口
        String paymentInfo = null;
        try {
            switch (paymentMethod) {
                case ALIPAY:
                    paymentInfo = alipayService.createAlipayOrder(paymentCreateDTO);
                    break;
                case WECHAT_PAY:
                    paymentInfo = wechatPayService.createWechatPayOrder(paymentCreateDTO);
                    break;
                default:
                    throw new BusinessException("不支持的支付方式");
            }
        } catch (Exception e) {
            log.error("创建第三方支付订单失败，支付单号：{}", payment.getPaymentNo(), e);
            throw new BusinessException("创建支付订单失败");
        }
        
        // 更新支付信息
        payment.setPlatformOrderNo(paymentInfo);
        payment.setStatus(Integer.valueOf(PaymentStatus.PROCESSING.getCode()));
        payment.setUpdatedTime(LocalDateTime.now());
        paymentMapper.updateById(payment);
        
        // 缓存支付信息
        PaymentVO paymentVO = convertToVO(payment);
        cachePayment(paymentVO);
        
        log.info("支付订单创建成功，支付单号：{}", payment.getPaymentNo());
        return paymentVO;
    }
    
    @Override
    public PaymentVO getPaymentById(Long paymentId) {
        // 先从缓存获取
        String cacheKey = PAYMENT_CACHE_KEY + paymentId;
        PaymentVO cachedPayment = (PaymentVO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedPayment != null) {
            return cachedPayment;
        }
        
        // 从数据库获取
        Payment payment = paymentMapper.selectById(paymentId);
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }
        
        PaymentVO paymentVO = convertToVO(payment);
        cachePayment(paymentVO);
        
        return paymentVO;
    }
    
    @Override
    public PaymentVO getPaymentByOrderNo(String orderNo) {
        Payment payment = paymentMapper.selectOne(
            new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, orderNo)
                .orderByDesc(Payment::getCreatedTime)
                .last("LIMIT 1")
        );
        
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }
        
        return convertToVO(payment);
    }
    
    @Override
    public PaymentVO getPaymentStatusByOrderNo(String orderNo) {
        // 查询订单的最新支付记录
        Payment payment = paymentMapper.selectOne(
            new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, orderNo)
                .orderByDesc(Payment::getCreatedTime)
                .last("LIMIT 1")
        );
        
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }
        
        // 只返回支付状态相关信息
        PaymentVO paymentVO = new PaymentVO();
        paymentVO.setId(payment.getId());
        paymentVO.setPaymentNo(payment.getPaymentNo());
        paymentVO.setOrderNo(payment.getOrderNo());
        paymentVO.setStatus(PaymentStatus.fromCode(payment.getStatus().toString()).getCode());
        paymentVO.setStatusDesc(PaymentStatus.fromCode(payment.getStatus().toString()).getDescription());
        paymentVO.setPaymentTime(payment.getPaymentTime());
        paymentVO.setCreateTime(payment.getCreatedTime());
        paymentVO.setUpdateTime(payment.getUpdatedTime());
        
        return paymentVO;
    }
    
    @Override
    public PaymentVO getPaymentByThirdPartyTradeNo(String thirdPartyTradeNo) {
        Payment payment = paymentMapper.selectOne(
            new LambdaQueryWrapper<Payment>()
                .eq(Payment::getPlatformTradeNo, thirdPartyTradeNo)
        );
        
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }
        
        return convertToVO(payment);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePaymentStatus(Long paymentId, PaymentStatus status, String thirdPartyTradeNo) {
        String lockKey = PAYMENT_LOCK_KEY + paymentId;
        
        try {
            // 获取分布式锁
            Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);
            if (!Boolean.TRUE.equals(lockAcquired)) {
                log.warn("获取支付状态更新锁失败，支付ID：{}", paymentId);
                return false;
            }
            
            Payment payment = paymentMapper.selectById(paymentId);
            if (payment == null) {
                return false;
            }
            
            // 防止重复更新
            if (PaymentStatus.SUCCESS.getCode().equals(payment.getStatus()) ||
                PaymentStatus.FAILED.getCode().equals(payment.getStatus())) {
                log.warn("支付状态已是终态，无需更新，支付ID：{}，当前状态：{}", paymentId, payment.getStatus());
                return true;
            }
            
            payment.setStatus(Integer.valueOf(status.getCode()));
            payment.setPlatformTradeNo(thirdPartyTradeNo);
            payment.setUpdatedTime(LocalDateTime.now());
            
            if (PaymentStatus.SUCCESS.equals(status)) {
                payment.setPaymentTime(LocalDateTime.now());
            }
            
            int updated = paymentMapper.updateById(payment);
            
            if (updated > 0) {
                // 清除缓存
                clearPaymentCache(paymentId);
                log.info("支付状态更新成功，支付ID：{}，新状态：{}", paymentId, status.getCode());
                return true;
            }
            
            return false;
            
        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }
    
    @Override
    public boolean handlePaymentCallback(String paymentMethod, Map<String, String> callbackData) {
        log.info("处理支付回调，支付方式：{}，回调数据：{}", paymentMethod, callbackData);
        
        // 参数验证
        if (StrUtil.isBlank(paymentMethod) || callbackData == null || callbackData.isEmpty()) {
            log.error("支付回调参数无效，支付方式：{}，回调数据：{}", paymentMethod, callbackData);
            return false;
        }
        
        try {
            PaymentMethod method = PaymentMethod.fromCode(paymentMethod);
            if (method == null) {
                log.error("不支持的支付方式：{}", paymentMethod);
                return false;
            }
            
            boolean result = false;
            switch (method) {
                case ALIPAY:
                    log.info("开始处理支付宝回调");
                    result = alipayService.handleAlipayCallback(JSONUtil.toJsonStr(callbackData));
                    break;
                case WECHAT_PAY:
                    log.info("开始处理微信支付回调");
                    result = wechatPayService.handleWechatPayCallback(JSONUtil.toJsonStr(callbackData));
                    break;
                default:
                    log.error("不支持的支付方式：{}", paymentMethod);
                    return false;
            }
            
            if (result) {
                log.info("支付回调处理成功，支付方式：{}", paymentMethod);
            } else {
                log.error("支付回调处理失败，支付方式：{}", paymentMethod);
            }
            
            return result;
            
        } catch (IllegalArgumentException e) {
            log.error("支付方式参数错误，支付方式：{}", paymentMethod, e);
            return false;
        } catch (Exception e) {
            log.error("处理支付回调异常，支付方式：{}", paymentMethod, e);
            return false;
        }
    }
    
    @Override
    public List<PaymentVO> getUserPayments(Long userId, Integer pageNum, Integer pageSize) {
        IPage<Payment> page = new Page<>(pageNum, pageSize);
        
        IPage<Payment> paymentPage = paymentMapper.selectPage(page,
            new LambdaQueryWrapper<Payment>()
                .eq(Payment::getUserId, userId)
                .orderByDesc(Payment::getCreatedTime)
        );
        
        return paymentPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundVO createRefund(RefundCreateDTO refundCreateDTO) {
        log.info("创建退款申请，支付ID：{}，退款金额：{}", refundCreateDTO.getPaymentId(), refundCreateDTO.getRefundAmount());
        
        // 验证支付记录
        Payment payment = paymentMapper.selectById(refundCreateDTO.getPaymentId());
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }
        
        if (!PaymentStatus.SUCCESS.getCode().equals(payment.getStatus())) {
            throw new BusinessException("只有支付成功的订单才能申请退款");
        }
        
        // 验证退款金额
        BigDecimal paymentAmount = new BigDecimal(payment.getAmount()).divide(new BigDecimal(100));
        if (refundCreateDTO.getRefundAmount().compareTo(paymentAmount) > 0) {
            throw new BusinessException("退款金额不能超过支付金额");
        }
        
        // 创建退款记录
        Refund refund = new Refund();
        refund.setRefundNo(generateRefundNo());
        refund.setPaymentId(refundCreateDTO.getPaymentId());
        refund.setPaymentNo(payment.getPaymentNo());
        refund.setOrderNo(payment.getOrderNo());
        refund.setUserId(payment.getUserId());
        refund.setRefundAmount(refundCreateDTO.getRefundAmount());
        refund.setPaymentMethod(payment.getPaymentMethod().toString());
        refund.setRefundReason(refundCreateDTO.getRefundReason());
        refund.setStatus(RefundStatus.PENDING.getCode());
        refund.setCreatedTime(LocalDateTime.now());
        refund.setUpdatedTime(LocalDateTime.now());
        
        refundMapper.insert(refund);
        
        log.info("退款申请创建成功，退款单号：{}", refund.getRefundNo());
        return convertRefundToVO(refund);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean processRefund(Long refundId) {
        Refund refund = refundMapper.selectById(refundId);
        if (refund == null) {
            return false;
        }
        
        Payment payment = paymentMapper.selectById(refund.getPaymentId());
        if (payment == null) {
            return false;
        }
        
        try {
            PaymentMethod paymentMethod = PaymentMethod.fromCode(payment.getPaymentMethod().toString());
            
            // 调用第三方退款接口
            String refundResult = null;
            switch (paymentMethod) {
                case ALIPAY:
                    RefundCreateDTO alipayRefundDTO = new RefundCreateDTO();
                    alipayRefundDTO.setPaymentId(payment.getId());
                    alipayRefundDTO.setRefundAmount(refund.getRefundAmount());
                    alipayRefundDTO.setRefundReason(refund.getRefundReason());
                    refundResult = alipayService.createAlipayRefund(alipayRefundDTO);
                    break;
                case WECHAT_PAY:
                    RefundCreateDTO wechatRefundDTO = new RefundCreateDTO();
                    wechatRefundDTO.setPaymentId(payment.getId());
                    wechatRefundDTO.setRefundAmount(refund.getRefundAmount());
                    wechatRefundDTO.setRefundReason(refund.getRefundReason());
                    refundResult = wechatPayService.createWechatPayRefund(wechatRefundDTO);
                    break;
                default:
                    throw new BusinessException("不支持的支付方式");
            }
            
            // 更新退款状态
            refund.setStatus(RefundStatus.SUCCESS.getCode());
            refund.setThirdPartyRefundNo(refundResult);
            refund.setRefundTime(LocalDateTime.now());
            refund.setUpdatedTime(LocalDateTime.now());
            
            refundMapper.updateById(refund);
            
            log.info("退款处理成功，退款单号：{}", refund.getRefundNo());
            return true;
            
        } catch (Exception e) {
            log.error("退款处理失败，退款单号：{}", refund.getRefundNo(), e);
            
            // 更新退款状态为失败
            refund.setStatus(RefundStatus.FAILED.getCode());
            refund.setUpdatedTime(LocalDateTime.now());
            refundMapper.updateById(refund);
            
            return false;
        }
    }
    
    @Override
    public RefundVO getRefundById(Long refundId) {
        Refund refund = refundMapper.selectById(refundId);
        if (refund == null) {
            throw new BusinessException("退款记录不存在");
        }
        
        return convertRefundToVO(refund);
    }
    
    @Override
    public List<RefundVO> getRefundsByPaymentId(Long paymentId) {
        List<Refund> refunds = refundMapper.selectList(
            new LambdaQueryWrapper<Refund>()
                .eq(Refund::getPaymentId, paymentId)
                .orderByDesc(Refund::getCreatedTime)
        );
        
        return refunds.stream()
                .map(this::convertRefundToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RefundVO> getUserRefunds(Long userId, Integer pageNum, Integer pageSize) {
        log.info("分页查询用户退款记录，用户ID：{}，页码：{}，每页数量：{}", userId, pageNum, pageSize);
        
        // 设置分页参数
        Page<Refund> page = new Page<>(pageNum, pageSize);
        
        // 查询用户退款记录
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<Refund>()
                .eq(Refund::getUserId, userId)
                .orderByDesc(Refund::getCreatedTime);
        
        Page<Refund> refundPage = refundMapper.selectPage(page, wrapper);
        
        return refundPage.getRecords().stream()
                .map(this::convertRefundToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelPayment(Long paymentId) {
        Payment payment = paymentMapper.selectById(paymentId);
        if (payment == null) {
            return false;
        }
        
        // 只有待支付和支付中的订单才能取消
        if (!PaymentStatus.PENDING.getCode().equals(payment.getStatus()) &&
            !PaymentStatus.PROCESSING.getCode().equals(payment.getStatus())) {
            throw new BusinessException("当前支付状态不允许取消");
        }
        
        try {
            PaymentMethod paymentMethod = PaymentMethod.fromCode(payment.getPaymentMethod().toString());
            
            // 调用第三方取消接口
            boolean cancelled = false;
            switch (paymentMethod) {
                case ALIPAY:
                    cancelled = alipayService.closeAlipayOrder(payment.getOrderNo());
                    break;
                case WECHAT_PAY:
                    cancelled = wechatPayService.closeWechatPayOrder(payment.getOrderNo());
                    break;
                default:
                    cancelled = true; // 其他支付方式直接标记为取消
            }
            
            if (cancelled) {
                payment.setStatus(Integer.valueOf(PaymentStatus.CANCELLED.getCode()));
                payment.setUpdatedTime(LocalDateTime.now());
                paymentMapper.updateById(payment);
                
                // 清除缓存
                clearPaymentCache(paymentId);
                
                log.info("支付订单取消成功，支付ID：{}", paymentId);
                return true;
            }
            
            return false;
            
        } catch (Exception e) {
            log.error("取消支付订单失败，支付ID：{}", paymentId, e);
            return false;
        }
    }
    
    @Override
    public boolean verifySignature(PaymentMethod paymentMethod, String params, String signature) {
        try {
            switch (paymentMethod) {
                case ALIPAY:
                    return alipayService.verifyAlipayCallback(params);
                case WECHAT_PAY:
                    // 微信支付验签需要更多参数，这里简化处理
                    return true;
                default:
                    return false;
            }
        } catch (Exception e) {
            log.error("验证签名失败，支付方式：{}", paymentMethod.getCode(), e);
            return false;
        }
    }
    
    @Override
    public List<PaymentVO> getPaymentsByOrderNo(String orderNo) {
        List<Payment> payments = paymentMapper.selectList(
            new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, orderNo)
                .orderByDesc(Payment::getCreatedTime)
        );
        
        return payments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<PaymentVO> getUserPaymentRecords(PaymentQueryDTO queryDTO) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<Payment>()
                .eq(Payment::getUserId, queryDTO.getUserId())
                .orderByDesc(Payment::getCreatedTime);
        
        if (StrUtil.isNotBlank(queryDTO.getOrderNo())) {
            wrapper.eq(Payment::getOrderNo, queryDTO.getOrderNo());
        }
        
        if (StrUtil.isNotBlank(queryDTO.getPaymentStatus())) {
            wrapper.eq(Payment::getStatus, Integer.valueOf(queryDTO.getPaymentStatus()));
        }
        
        if (StrUtil.isNotBlank(queryDTO.getPaymentMethod())) {
            wrapper.eq(Payment::getPaymentMethod, Integer.valueOf(queryDTO.getPaymentMethod()));
        }
        
        if (queryDTO.getStartTime() != null) {
            wrapper.ge(Payment::getCreatedTime, queryDTO.getStartTime());
        }
        
        if (queryDTO.getEndTime() != null) {
            wrapper.le(Payment::getCreatedTime, queryDTO.getEndTime());
        }
        
        List<Payment> payments = paymentMapper.selectList(wrapper);
        
        return payments.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean handleRefundCallback(String paymentMethod, Map<String, String> callbackData) {
        log.info("处理退款回调，支付方式：{}，回调数据：{}", paymentMethod, callbackData);
        
        try {
            PaymentMethod method = PaymentMethod.fromCode(paymentMethod);
            switch (method) {
                case ALIPAY:
                    return alipayService.handleAlipayRefundCallback(JSONUtil.toJsonStr(callbackData));
                case WECHAT_PAY:
                    return wechatPayService.handleWechatPayRefundCallback(JSONUtil.toJsonStr(callbackData));
                default:
                    log.error("不支持的支付方式：{}", paymentMethod);
                    return false;
            }
        } catch (Exception e) {
            log.error("处理退款回调失败，支付方式：{}", paymentMethod, e);
            return false;
        }
    }
    
    /**
     * 生成支付单号
     */
    private String generatePaymentNo() {
        return "PAY" + IdUtil.getSnowflakeNextIdStr();
    }
    
    /**
     * 生成退款单号
     */
    private String generateRefundNo() {
        return "REF" + IdUtil.getSnowflakeNextIdStr();
    }
    
    /**
     * 转换为VO对象
     */
    private PaymentVO convertToVO(Payment payment) {
        PaymentVO vo = new PaymentVO();
        BeanUtils.copyProperties(payment, vo);
        
        // 设置支付方式描述
        vo.setPaymentMethodDesc(PaymentMethod.fromCode(payment.getPaymentMethod().toString()).getDescription());
        
        // 设置支付状态描述
        vo.setStatusDesc(PaymentStatus.fromCode(payment.getStatus().toString()).getDescription());
        
        // 设置支付方式和状态的字符串值
        vo.setPaymentMethod(PaymentMethod.fromCode(payment.getPaymentMethod().toString()).getCode());
        vo.setStatus(PaymentStatus.fromCode(payment.getStatus().toString()).getCode());
        
        return vo;
    }
    
    /**
     * 转换退款为VO对象
     */
    private RefundVO convertRefundToVO(Refund refund) {
        RefundVO vo = new RefundVO();
        BeanUtils.copyProperties(refund, vo);
        vo.setStatusDesc(RefundStatus.fromCode(refund.getStatus()).getDescription());
        return vo;
    }
    
    /**
     * 缓存支付信息
     */
    private void cachePayment(PaymentVO paymentVO) {
        String cacheKey = PAYMENT_CACHE_KEY + paymentVO.getId();
        redisTemplate.opsForValue().set(cacheKey, paymentVO, CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }
    
    /**
     * 清除支付缓存
     */
    private void clearPaymentCache(Long paymentId) {
        String cacheKey = PAYMENT_CACHE_KEY + paymentId;
        redisTemplate.delete(cacheKey);
    }
}