package com.ecommerce.common.domain.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 分页结果视图对象
 * 用于返回分页数据给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> {

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页数量
     */
    private Integer pageSize;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Integer pages;

    /**
     * 数据列表
     */
    private List<T> list;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 是否为第一页
     */
    private Boolean isFirst;

    /**
     * 是否为最后一页
     */
    private Boolean isLast;

    /**
     * 上一页页码
     */
    private Integer prePage;

    /**
     * 下一页页码
     */
    private Integer nextPage;

    /**
     * 导航页码数组
     * 用于前端显示页码导航
     */
    private int[] navigatePageNums;

    /**
     * 导航页码数量
     * 默认8个导航页码
     */
    private Integer navigatePages = 8;

    /**
     * 当前页的起始行号
     */
    private Long startRow;

    /**
     * 当前页的结束行号
     */
    private Long endRow;

    /**
     * 构造方法 - 基于MyBatis-Plus的Page对象
     * 
     * @param page MyBatis-Plus的Page对象
     */
    public PageVO(com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> page) {
        this.pageNum = (int) page.getCurrent();
        this.pageSize = (int) page.getSize();
        this.total = page.getTotal();
        this.pages = (int) page.getPages();
        this.list = page.getRecords();
        this.hasPrevious = page.hasPrevious();
        this.hasNext = page.hasNext();
        this.isFirst = !page.hasPrevious();
        this.isLast = !page.hasNext();
        this.prePage = this.hasPrevious ? this.pageNum - 1 : null;
        this.nextPage = this.hasNext ? this.pageNum + 1 : null;
        
        // 计算起始和结束行号
        this.startRow = (long) (pageNum - 1) * pageSize + 1;
        this.endRow = Math.min(this.startRow + pageSize - 1, total);
        
        // 计算导航页码
        this.calculateNavigatePageNums();
    }

    /**
     * 构造方法 - 自定义参数
     * 
     * @param pageNum 当前页码
     * @param pageSize 每页数量
     * @param total 总记录数
     * @param list 数据列表
     */
    public PageVO(Integer pageNum, Integer pageSize, Long total, List<T> list) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.list = list;
        this.pages = (int) Math.ceil((double) total / pageSize);
        this.hasPrevious = pageNum > 1;
        this.hasNext = pageNum < pages;
        this.isFirst = pageNum == 1;
        this.isLast = pageNum.equals(pages);
        this.prePage = this.hasPrevious ? pageNum - 1 : null;
        this.nextPage = this.hasNext ? pageNum + 1 : null;
        
        // 计算起始和结束行号
        this.startRow = (long) (pageNum - 1) * pageSize + 1;
        this.endRow = Math.min(this.startRow + pageSize - 1, total);
        
        // 计算导航页码
        this.calculateNavigatePageNums();
    }

    /**
     * 计算导航页码数组
     */
    private void calculateNavigatePageNums() {
        if (pages <= navigatePages) {
            navigatePageNums = new int[pages];
            for (int i = 0; i < pages; i++) {
                navigatePageNums[i] = i + 1;
            }
        } else {
            navigatePageNums = new int[navigatePages];
            int startNum = pageNum - navigatePages / 2;
            int endNum = pageNum + navigatePages / 2;

            if (startNum < 1) {
                startNum = 1;
                endNum = navigatePages;
            }
            if (endNum > pages) {
                endNum = pages;
                startNum = pages - navigatePages + 1;
            }
            for (int i = 0; i < navigatePages; i++) {
                navigatePageNums[i] = startNum++;
            }
        }
    }

    /**
     * 创建空的分页结果
     * 
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param <T> 数据类型
     * @return 空的分页结果
     */
    public static <T> PageVO<T> empty(Integer pageNum, Integer pageSize) {
        return new PageVO<>(pageNum, pageSize, 0L, List.of());
    }

    /**
     * 创建单页结果
     * 
     * @param list 数据列表
     * @param <T> 数据类型
     * @return 单页结果
     */
    public static <T> PageVO<T> of(List<T> list) {
        return new PageVO<>(1, list.size(), (long) list.size(), list);
    }
}