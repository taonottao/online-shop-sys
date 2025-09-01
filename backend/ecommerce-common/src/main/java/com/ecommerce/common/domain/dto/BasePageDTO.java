package com.ecommerce.common.domain.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 分页查询基础数据传输对象
 * 提供通用的分页参数，其他查询DTO可以继承此类
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class BasePageDTO {

    /**
     * 页码
     * 默认第1页，最小值为1
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;

    /**
     * 每页数量
     * 默认20条，最小1条，最大100条
     */
    @Min(value = 1, message = "每页数量必须大于0")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer pageSize = 20;

    /**
     * 排序字段
     * 可选，指定排序的字段名
     */
    private String sortField;

    /**
     * 排序方向
     * 可选，asc-升序，desc-降序，默认desc
     */
    private String sortOrder = "desc";

    /**
     * 计算偏移量
     * 用于数据库查询的OFFSET
     * 
     * @return 偏移量
     */
    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }

    /**
     * 获取限制数量
     * 用于数据库查询的LIMIT
     * 
     * @return 限制数量
     */
    public Integer getLimit() {
        return pageSize;
    }

    /**
     * 是否为升序排序
     * 
     * @return true-升序，false-降序
     */
    public Boolean isAsc() {
        return "asc".equalsIgnoreCase(sortOrder);
    }

    /**
     * 是否为降序排序
     * 
     * @return true-降序，false-升序
     */
    public Boolean isDesc() {
        return "desc".equalsIgnoreCase(sortOrder);
    }
}