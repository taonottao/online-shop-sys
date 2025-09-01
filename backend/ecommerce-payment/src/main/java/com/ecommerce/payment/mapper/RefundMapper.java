package com.ecommerce.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.payment.domain.entity.Refund;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 退款记录Mapper接口
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Mapper
public interface RefundMapper extends BaseMapper<Refund> {
    
    /**
     * 根据支付ID查询退款记录
     * 
     * @param paymentId 支付ID
     * @return 退款记录列表
     */
    @Select("SELECT * FROM refund WHERE payment_id = #{paymentId} ORDER BY create_time DESC")
    List<Refund> selectByPaymentId(@Param("paymentId") Long paymentId);
    
    /**
     * 根据订单号查询退款记录
     * 
     * @param orderNo 订单号
     * @return 退款记录列表
     */
    @Select("SELECT * FROM refund WHERE order_no = #{orderNo} ORDER BY create_time DESC")
    List<Refund> selectByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 根据第三方退款号查询退款记录
     * 
     * @param thirdPartyRefundNo 第三方退款号
     * @return 退款记录
     */
    @Select("SELECT * FROM refund WHERE third_party_refund_no = #{thirdPartyRefundNo}")
    Refund selectByThirdPartyRefundNo(@Param("thirdPartyRefundNo") String thirdPartyRefundNo);
    
    /**
     * 根据用户ID查询退款记录
     * 
     * @param userId 用户ID
     * @param status 退款状态（可选）
     * @return 退款记录列表
     */
    @Select("<script>" +
            "SELECT * FROM refund WHERE user_id = #{userId}" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    List<Refund> selectByUserId(@Param("userId") Long userId, @Param("status") String status);
    
    /**
     * 更新退款状态
     * 
     * @param id 退款ID
     * @param status 新状态
     * @param thirdPartyRefundNo 第三方退款号
     * @param refundTime 退款时间
     * @param failureReason 失败原因
     * @return 更新行数
     */
    @Update("UPDATE refund SET status = #{status}, third_party_refund_no = #{thirdPartyRefundNo}, " +
            "refund_time = #{refundTime}, failure_reason = #{failureReason}, update_time = #{updateTime} " +
            "WHERE id = #{id}")
    int updateRefundStatus(@Param("id") Long id,
                          @Param("status") String status,
                          @Param("thirdPartyRefundNo") String thirdPartyRefundNo,
                          @Param("refundTime") LocalDateTime refundTime,
                          @Param("failureReason") String failureReason,
                          @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 统计支付记录的退款总金额
     * 
     * @param paymentId 支付ID
     * @return 退款总金额
     */
    @Select("SELECT COALESCE(SUM(refund_amount), 0) FROM refund " +
            "WHERE payment_id = #{paymentId} AND status = 'SUCCESS'")
    BigDecimal sumRefundAmountByPaymentId(@Param("paymentId") Long paymentId);
    
    /**
     * 统计用户退款金额
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 退款总金额
     */
    @Select("SELECT COALESCE(SUM(refund_amount), 0) FROM refund " +
            "WHERE user_id = #{userId} AND status = 'SUCCESS' " +
            "AND create_time BETWEEN #{startTime} AND #{endTime}")
    BigDecimal sumRefundAmount(@Param("userId") Long userId,
                              @Param("startTime") LocalDateTime startTime,
                              @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询待处理的退款记录
     * 
     * @param expireTime 过期时间
     * @return 待处理退款记录列表
     */
    @Select("SELECT * FROM refund " +
            "WHERE status IN ('PENDING', 'PROCESSING') " +
            "AND create_time < #{expireTime} " +
            "ORDER BY create_time ASC")
    List<Refund> selectExpiredRefunds(@Param("expireTime") LocalDateTime expireTime);
    
    /**
     * 统计退款成功率
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 退款成功率统计
     */
    @Select("SELECT " +
            "COUNT(CASE WHEN status = 'SUCCESS' THEN 1 END) as success_count, " +
            "COUNT(CASE WHEN status = 'FAILED' THEN 1 END) as failed_count, " +
            "COUNT(*) as total_count " +
            "FROM refund " +
            "WHERE create_time BETWEEN #{startTime} AND #{endTime}")
    RefundStatistics getRefundStatistics(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);
    
    /**
     * 退款统计结果
     */
    class RefundStatistics {
        private Long successCount;
        private Long failedCount;
        private Long totalCount;
        
        // getters and setters
        public Long getSuccessCount() {
            return successCount;
        }
        
        public void setSuccessCount(Long successCount) {
            this.successCount = successCount;
        }
        
        public Long getFailedCount() {
            return failedCount;
        }
        
        public void setFailedCount(Long failedCount) {
            this.failedCount = failedCount;
        }
        
        public Long getTotalCount() {
            return totalCount;
        }
        
        public void setTotalCount(Long totalCount) {
            this.totalCount = totalCount;
        }
    }
    
    /**
     * 批量更新过期退款记录状态
     * 
     * @param refundIds 退款ID列表
     * @param status 新状态
     * @param updateTime 更新时间
     * @return 更新行数
     */
    @Update("<script>" +
            "UPDATE refund SET status = #{status}, update_time = #{updateTime} " +
            "WHERE id IN " +
            "<foreach collection='refundIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("refundIds") List<Long> refundIds,
                         @Param("status") String status,
                         @Param("updateTime") LocalDateTime updateTime);
}