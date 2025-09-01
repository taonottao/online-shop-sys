package com.ecommerce.payment.controller;

import com.ecommerce.payment.domain.dto.PaymentCreateDTO;
import com.ecommerce.payment.domain.dto.PaymentQueryDTO;
import com.ecommerce.payment.domain.dto.RefundCreateDTO;
import com.ecommerce.payment.domain.entity.Payment;
import com.ecommerce.payment.domain.vo.PaymentVO;
import com.ecommerce.payment.domain.entity.Refund;
import com.ecommerce.common.result.Result;
import com.ecommerce.payment.domain.vo.RefundVO;
import com.ecommerce.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 支付控制器
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Validated
@Tag(name = "支付管理", description = "支付相关接口")
public class PaymentController {
    
    private final PaymentService paymentService;
    
    /**
     * 创建支付订单
     * 
     * @param createDTO 支付创建请求
     * @return 支付结果
     */
    @PostMapping("/create")
    @Operation(summary = "创建支付订单", description = "创建新的支付订单")
    public Result<PaymentVO> createPayment(@Valid @RequestBody PaymentCreateDTO createDTO) {
        log.info("创建支付订单，订单号：{}, 支付方式：{}", createDTO.getOrderNo(), createDTO.getPaymentMethod());
        PaymentVO paymentVO = paymentService.createPayment(createDTO);
        return Result.success(paymentVO);
    }
    
    /**
     * 根据支付ID查询支付信息
     * 
     * @param paymentId 支付ID
     * @return 支付信息
     */
    @GetMapping("/{paymentId}")
    @Operation(summary = "查询支付信息", description = "根据支付ID查询支付详情")
    public Result<PaymentVO> getPaymentById(
            @Parameter(description = "支付ID", required = true)
            @PathVariable @NotNull Long paymentId) {
        log.info("查询支付信息，支付ID：{}", paymentId);
        PaymentVO paymentVO = paymentService.getPaymentById(paymentId);
        return Result.success(paymentVO);
    }
    
    /**
     * 根据订单号查询支付信息
     * 
     * @param orderNo 订单号
     * @return 支付信息列表
     */
    @GetMapping("/order/{orderNo}")
    @Operation(summary = "根据订单号查询支付信息", description = "根据订单号查询所有相关支付记录")
    public Result<List<PaymentVO>> getPaymentsByOrderNo(
            @Parameter(description = "订单号", required = true)
            @PathVariable @NotBlank String orderNo) {
        log.info("根据订单号查询支付信息，订单号：{}", orderNo);
        List<PaymentVO> payments = paymentService.getPaymentsByOrderNo(orderNo);
        return Result.success(payments);
    }
    
    /**
     * 根据订单号查询支付状态
     * 
     * @param orderNo 订单号
     * @return 支付状态信息
     */
    @GetMapping("/order/{orderNo}/status")
    @Operation(summary = "根据订单号查询支付状态", description = "根据订单号查询最新的支付状态信息")
    public Result<PaymentVO> getPaymentStatusByOrderNo(
            @Parameter(description = "订单号", required = true)
            @PathVariable @NotBlank String orderNo) {
        log.info("根据订单号查询支付状态，订单号：{}", orderNo);
        PaymentVO payment = paymentService.getPaymentStatusByOrderNo(orderNo);
        return Result.success(payment);
    }
    
    /**
     * 根据第三方交易号查询支付信息
     * 
     * @param thirdPartyTradeNo 第三方交易号
     * @return 支付信息
     */
    @GetMapping("/third-party/{thirdPartyTradeNo}")
    @Operation(summary = "根据第三方交易号查询支付信息", description = "根据第三方支付平台的交易号查询支付记录")
    public Result<PaymentVO> getPaymentByThirdPartyTradeNo(
            @Parameter(description = "第三方交易号", required = true)
            @PathVariable @NotBlank String thirdPartyTradeNo) {
        log.info("根据第三方交易号查询支付信息，交易号：{}", thirdPartyTradeNo);
        PaymentVO payment = paymentService.getPaymentByThirdPartyTradeNo(thirdPartyTradeNo);
        return Result.success(payment);
    }
    
    /**
     * 查询用户支付记录
     * 
     * @param queryDTO 查询条件
     * @return 支付记录列表
     */
    @PostMapping("/user/records")
    @Operation(summary = "查询用户支付记录", description = "根据条件查询用户的支付记录")
    public Result<List<PaymentVO>> getUserPaymentRecords(@Valid @RequestBody PaymentQueryDTO queryDTO) {
        log.info("查询用户支付记录，用户ID：{}", queryDTO.getUserId());
        List<PaymentVO> payments = paymentService.getUserPaymentRecords(queryDTO);
        return Result.success(payments);
    }
    
    /**
     * 分页查询用户支付记录
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 支付记录列表
     */
    @GetMapping("/user/{userId}/payments")
    @Operation(summary = "分页查询用户支付记录", description = "分页查询指定用户的支付记录")
    public Result<List<PaymentVO>> getUserPayments(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull Long userId,
            @Parameter(description = "页码", required = false)
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量", required = false)
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("分页查询用户支付记录，用户ID：{}，页码：{}，每页数量：{}", userId, pageNum, pageSize);
        List<PaymentVO> payments = paymentService.getUserPayments(userId, pageNum, pageSize);
        return Result.success(payments);
    }
    
    /**
     * 取消支付
     * 
     * @param paymentId 支付ID
     * @return 操作结果
     */
    @PostMapping("/{paymentId}/cancel")
    @Operation(summary = "取消支付", description = "取消指定的支付订单")
    public Result<Void> cancelPayment(
            @Parameter(description = "支付ID", required = true)
            @PathVariable @NotNull Long paymentId) {
        log.info("取消支付，支付ID：{}", paymentId);
        paymentService.cancelPayment(paymentId);
        return Result.success();
    }
    
    /**
     * 创建退款申请
     * 
     * @param createDTO 退款创建请求
     * @return 退款结果
     */
    @PostMapping("/refund/create")
    @Operation(summary = "创建退款申请", description = "创建新的退款申请")
    public Result<RefundVO> createRefund(@Valid @RequestBody RefundCreateDTO createDTO) {
        log.info("创建退款申请，支付ID：{}, 退款金额：{}", createDTO.getPaymentId(), createDTO.getRefundAmount());
        RefundVO refundVO = paymentService.createRefund(createDTO);
        return Result.success(refundVO);
    }
    
    /**
     * 根据退款ID查询退款信息
     * 
     * @param refundId 退款ID
     * @return 退款信息
     */
    @GetMapping("/refund/{refundId}")
    @Operation(summary = "查询退款信息", description = "根据退款ID查询退款详情")
    public Result<RefundVO> getRefundById(
            @Parameter(description = "退款ID", required = true)
            @PathVariable @NotNull Long refundId) {
        log.info("查询退款信息，退款ID：{}", refundId);
        RefundVO refundVO = paymentService.getRefundById(refundId);
        return Result.success(refundVO);
    }
    
    /**
     * 根据支付ID查询退款记录
     * 
     * @param paymentId 支付ID
     * @return 退款记录列表
     */
    @GetMapping("/refund/payment/{paymentId}")
    @Operation(summary = "查询支付的退款记录", description = "根据支付ID查询所有相关退款记录")
    public Result<List<RefundVO>> getRefundsByPaymentId(
            @Parameter(description = "支付ID", required = true)
            @PathVariable @NotNull Long paymentId) {
        log.info("查询支付的退款记录，支付ID：{}", paymentId);
        List<RefundVO> refunds = paymentService.getRefundsByPaymentId(paymentId);
        return Result.success(refunds);
    }
    
    /**
     * 分页查询用户退款记录
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 退款记录列表
     */
    @GetMapping("/refund/user/{userId}")
    @Operation(summary = "分页查询用户退款记录", description = "分页查询指定用户的退款记录")
    public Result<List<RefundVO>> getUserRefunds(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull Long userId,
            @Parameter(description = "页码", required = true)
            @RequestParam @NotNull Integer pageNum,
            @Parameter(description = "每页数量", required = true)
            @RequestParam @NotNull Integer pageSize) {
        log.info("分页查询用户退款记录，用户ID：{}，页码：{}，每页数量：{}", userId, pageNum, pageSize);
        List<RefundVO> refunds = paymentService.getUserRefunds(userId, pageNum, pageSize);
        return Result.success(refunds);
    }
    
    /**
     * 支付宝支付回调
     * 
     * @param request HTTP请求
     * @return 回调处理结果
     */
    @PostMapping("/callback/alipay")
    @Operation(summary = "支付宝支付回调", description = "处理支付宝支付回调通知")
    public String alipayCallback(HttpServletRequest request) {
        log.info("收到支付宝支付回调");
        try {
            // 获取支付宝回调参数
            Map<String, String> params = getRequestParams(request);
            
            // 处理支付回调
            boolean success = paymentService.handlePaymentCallback("ALIPAY", params);
            
            if (success) {
                log.info("支付宝回调处理成功");
                return "success";
            } else {
                log.error("支付宝回调处理失败");
                return "fail";
            }
        } catch (Exception e) {
            log.error("支付宝回调处理异常", e);
            return "fail";
        }
    }
    
    /**
     * 微信支付回调
     * 
     * @param request HTTP请求
     * @return 回调处理结果
     */
    @PostMapping("/callback/wechat")
    @Operation(summary = "微信支付回调", description = "处理微信支付回调通知")
    public String wechatPayCallback(HttpServletRequest request) {
        log.info("收到微信支付回调");
        try {
            // 获取微信支付回调参数
            Map<String, String> params = getRequestParams(request);
            
            // 处理支付回调
            boolean success = paymentService.handlePaymentCallback("WECHAT", params);
            
            if (success) {
                log.info("微信支付回调处理成功");
                return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
            } else {
                log.error("微信支付回调处理失败");
                return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[处理失败]]></return_msg></xml>";
            }
        } catch (Exception e) {
            log.error("微信支付回调处理异常", e);
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[系统异常]]></return_msg></xml>";
        }
    }
    
    /**
     * 支付宝退款回调
     * 
     * @param request HTTP请求
     * @return 回调处理结果
     */
    @PostMapping("/callback/alipay/refund")
    @Operation(summary = "支付宝退款回调", description = "处理支付宝退款回调通知")
    public String alipayRefundCallback(HttpServletRequest request) {
        log.info("收到支付宝退款回调");
        try {
            // 获取支付宝回调参数
            Map<String, String> params = getRequestParams(request);
            
            // 处理退款回调
            boolean success = paymentService.handleRefundCallback("ALIPAY", params);
            
            if (success) {
                log.info("支付宝退款回调处理成功");
                return "success";
            } else {
                log.error("支付宝退款回调处理失败");
                return "fail";
            }
        } catch (Exception e) {
            log.error("支付宝退款回调处理异常", e);
            return "fail";
        }
    }
    
    /**
     * 微信退款回调
     * 
     * @param request HTTP请求
     * @return 回调处理结果
     */
    @PostMapping("/callback/wechat/refund")
    @Operation(summary = "微信退款回调", description = "处理微信退款回调通知")
    public String wechatRefundCallback(HttpServletRequest request) {
        log.info("收到微信退款回调");
        try {
            // 获取微信支付回调参数
            Map<String, String> params = getRequestParams(request);
            
            // 处理退款回调
            boolean success = paymentService.handleRefundCallback("WECHAT", params);
            
            if (success) {
                log.info("微信退款回调处理成功");
                return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
            } else {
                log.error("微信退款回调处理失败");
                return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[处理失败]]></return_msg></xml>";
            }
        } catch (Exception e) {
            log.error("微信退款回调处理异常", e);
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[系统异常]]></return_msg></xml>";
        }
    }
    
    /**
     * 获取请求参数
     * 
     * @param request HTTP请求
     * @return 参数Map
     */
    private Map<String, String> getRequestParams(HttpServletRequest request) {
        Map<String, String> params = new java.util.HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        
        return params;
    }
}