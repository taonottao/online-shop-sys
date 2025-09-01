package com.ecommerce.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.payment.domain.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 支付记录Mapper接口
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {
    
    /**
     * 根据订单号查询支付记录
     * 
     * @param orderNo 订单号
     * @return 支付记录列表
     */
    @Select("SELECT * FROM payment WHERE order_no = #{orderNo} ORDER BY create_time DESC")
    List<Payment> selectByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 根据第三方交易号查询支付记录
     * 
     * @param thirdPartyTradeNo 第三方交易号
     * @return 支付记录
     */
    @Select("SELECT * FROM payment WHERE third_party_trade_no = #{thirdPartyTradeNo}")
    Payment selectByThirdPartyTradeNo(@Param("thirdPartyTradeNo") String thirdPartyTradeNo);
    
    /**
     * 根据用户ID查询支付记录
     * 
     * @param userId 用户ID
     * @param status 支付状态（可选）
     * @return 支付记录列表
     */
    @Select("<script>" +
            "SELECT * FROM payment WHERE user_id = #{userId}" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    List<Payment> selectByUserId(@Param("userId") Long userId, @Param("status") String status);
    
    /**
     * 更新支付状态
     * 
     * @param id 支付ID
     * @param status 新状态
     * @param thirdPartyTradeNo 第三方交易号
     * @param payTime 支付时间
     * @return 更新行数
     */
    @Update("UPDATE payment SET status = #{status}, third_party_trade_no = #{thirdPartyTradeNo}, " +
            "pay_time = #{payTime}, update_time = #{updateTime} WHERE id = #{id}")
    int updatePaymentStatus(@Param("id") Long id, 
                           @Param("status") String status,
                           @Param("thirdPartyTradeNo") String thirdPartyTradeNo,
                           @Param("payTime") LocalDateTime payTime,
                           @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 统计用户支付金额
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 支付总金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM payment " +
            "WHERE user_id = #{userId} AND status = 'SUCCESS' " +
            "AND create_time BETWEEN #{startTime} AND #{endTime}")
    BigDecimal sumPaymentAmount(@Param("userId") Long userId,
                               @Param("startTime") LocalDateTime startTime,
                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计支付方式使用次数
     * 
     * @param paymentMethod 支付方式
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 使用次数
     */
    @Select("SELECT COUNT(*) FROM payment " +
            "WHERE payment_method = #{paymentMethod} AND status = 'SUCCESS' " +
            "AND create_time BETWEEN #{startTime} AND #{endTime}")
    Long countByPaymentMethod(@Param("paymentMethod") String paymentMethod,
                             @Param("startTime") LocalDateTime startTime,
                             @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询待处理的支付记录
     * 
     * @param expireTime 过期时间
     * @return 待处理支付记录列表
     */
    @Select("SELECT * FROM payment " +
            "WHERE status IN ('PENDING', 'PROCESSING') " +
            "AND create_time < #{expireTime} " +
            "ORDER BY create_time ASC")
    List<Payment> selectExpiredPayments(@Param("expireTime") LocalDateTime expireTime);
    
    /**
     * 批量更新过期支付记录状态
     * 
     * @param paymentIds 支付ID列表
     * @param status 新状态
     * @param updateTime 更新时间
     * @return 更新行数
     */
    @Update("<script>" +
            "UPDATE payment SET status = #{status}, update_time = #{updateTime} " +
            "WHERE id IN " +
            "<foreach collection='paymentIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("paymentIds") List<Long> paymentIds,
                         @Param("status") String status,
                         @Param("updateTime") LocalDateTime updateTime);
}