package com.ecommerce.common.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页工具类
 * 提供分页相关的工具方法
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class PageUtils {

    private static final Logger log = LoggerFactory.getLogger(PageUtils.class);

    /**
     * 默认页码
     */
    public static final int DEFAULT_PAGE_NUM = 1;

    /**
     * 默认每页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大每页大小
     */
    public static final int MAX_PAGE_SIZE = 1000;

    /**
     * 分页信息
     */
    public static class PageInfo<T> {
        private long pageNum;
        private long pageSize;
        private long total;
        private long pages;
        private List<T> list;
        private boolean hasNext;
        private boolean hasPrevious;
        private long startRow;
        private long endRow;
        private Map<String, Object> extra;

        public PageInfo() {
            this.extra = new HashMap<>();
        }

        public PageInfo(long pageNum, long pageSize, long total, List<T> list) {
            this();
            this.pageNum = pageNum;
            this.pageSize = pageSize;
            this.total = total;
            this.list = list;
            this.pages = calculatePages(total, pageSize);
            this.hasNext = pageNum < pages;
            this.hasPrevious = pageNum > 1;
            this.startRow = (pageNum - 1) * pageSize + 1;
            this.endRow = Math.min(pageNum * pageSize, total);
        }

        private long calculatePages(long total, long pageSize) {
            if (pageSize == 0) {
                return 0;
            }
            return (total + pageSize - 1) / pageSize;
        }

        // Getters and Setters
        public long getPageNum() {
            return pageNum;
        }

        public void setPageNum(long pageNum) {
            this.pageNum = pageNum;
        }

        public long getPageSize() {
            return pageSize;
        }

        public void setPageSize(long pageSize) {
            this.pageSize = pageSize;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getPages() {
            return pages;
        }

        public void setPages(long pages) {
            this.pages = pages;
        }

        public List<T> getList() {
            return list;
        }

        public void setList(List<T> list) {
            this.list = list;
        }

        public boolean isHasNext() {
            return hasNext;
        }

        public void setHasNext(boolean hasNext) {
            this.hasNext = hasNext;
        }

        public boolean isHasPrevious() {
            return hasPrevious;
        }

        public void setHasPrevious(boolean hasPrevious) {
            this.hasPrevious = hasPrevious;
        }

        public long getStartRow() {
            return startRow;
        }

        public void setStartRow(long startRow) {
            this.startRow = startRow;
        }

        public long getEndRow() {
            return endRow;
        }

        public void setEndRow(long endRow) {
            this.endRow = endRow;
        }

        public Map<String, Object> getExtra() {
            return extra;
        }

        public void setExtra(Map<String, Object> extra) {
            this.extra = extra;
        }

        public void addExtra(String key, Object value) {
            this.extra.put(key, value);
        }
    }

    /**
     * 分页请求参数
     */
    public static class PageRequest {
        private int pageNum = DEFAULT_PAGE_NUM;
        private int pageSize = DEFAULT_PAGE_SIZE;
        private String orderBy;
        private String sortOrder = "ASC";
        private Map<String, Object> params;

        public PageRequest() {
            this.params = new HashMap<>();
        }

        public PageRequest(int pageNum, int pageSize) {
            this();
            this.pageNum = pageNum;
            this.pageSize = pageSize;
        }

        public PageRequest(int pageNum, int pageSize, String orderBy, String sortOrder) {
            this(pageNum, pageSize);
            this.orderBy = orderBy;
            this.sortOrder = sortOrder;
        }

        // Getters and Setters
        public int getPageNum() {
            return pageNum;
        }

        public void setPageNum(int pageNum) {
            this.pageNum = pageNum;
        }

        public int getPageSize() {
            return pageSize;
        }

        public void setPageSize(int pageSize) {
            this.pageSize = pageSize;
        }

        public String getOrderBy() {
            return orderBy;
        }

        public void setOrderBy(String orderBy) {
            this.orderBy = orderBy;
        }

        public String getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(String sortOrder) {
            this.sortOrder = sortOrder;
        }

        public Map<String, Object> getParams() {
            return params;
        }

        public void setParams(Map<String, Object> params) {
            this.params = params;
        }

        public void addParam(String key, Object value) {
            this.params.put(key, value);
        }
    }

    /**
     * 分页导航信息
     */
    public static class PageNavigation {
        private long currentPage;
        private long totalPages;
        private List<Long> pageNumbers;
        private boolean showFirst;
        private boolean showPrevious;
        private boolean showNext;
        private boolean showLast;
        private int displayPages;

        public PageNavigation(long currentPage, long totalPages, int displayPages) {
            this.currentPage = currentPage;
            this.totalPages = totalPages;
            this.displayPages = displayPages;
            this.showFirst = currentPage > 1;
            this.showPrevious = currentPage > 1;
            this.showNext = currentPage < totalPages;
            this.showLast = currentPage < totalPages;
            this.pageNumbers = calculatePageNumbers();
        }

        private List<Long> calculatePageNumbers() {
            List<Long> numbers = new ArrayList<>();
            
            if (totalPages <= displayPages) {
                // 总页数小于等于显示页数，显示所有页码
                for (long i = 1; i <= totalPages; i++) {
                    numbers.add(i);
                }
            } else {
                // 计算显示范围
                long start = Math.max(1, currentPage - displayPages / 2);
                long end = Math.min(totalPages, start + displayPages - 1);
                
                // 调整起始位置
                if (end - start + 1 < displayPages) {
                    start = Math.max(1, end - displayPages + 1);
                }
                
                for (long i = start; i <= end; i++) {
                    numbers.add(i);
                }
            }
            
            return numbers;
        }

        // Getters and Setters
        public long getCurrentPage() {
            return currentPage;
        }

        public void setCurrentPage(long currentPage) {
            this.currentPage = currentPage;
        }

        public long getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(long totalPages) {
            this.totalPages = totalPages;
        }

        public List<Long> getPageNumbers() {
            return pageNumbers;
        }

        public void setPageNumbers(List<Long> pageNumbers) {
            this.pageNumbers = pageNumbers;
        }

        public boolean isShowFirst() {
            return showFirst;
        }

        public void setShowFirst(boolean showFirst) {
            this.showFirst = showFirst;
        }

        public boolean isShowPrevious() {
            return showPrevious;
        }

        public void setShowPrevious(boolean showPrevious) {
            this.showPrevious = showPrevious;
        }

        public boolean isShowNext() {
            return showNext;
        }

        public void setShowNext(boolean showNext) {
            this.showNext = showNext;
        }

        public boolean isShowLast() {
            return showLast;
        }

        public void setShowLast(boolean showLast) {
            this.showLast = showLast;
        }

        public int getDisplayPages() {
            return displayPages;
        }

        public void setDisplayPages(int displayPages) {
            this.displayPages = displayPages;
        }
    }

    // ==================== 分页参数处理 ====================

    /**
     * 验证并修正分页参数
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 修正后的分页参数数组 [pageNum, pageSize]
     */
    public static int[] validatePageParams(Integer pageNum, Integer pageSize) {
        int validPageNum = (pageNum == null || pageNum < 1) ? DEFAULT_PAGE_NUM : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1) ? DEFAULT_PAGE_SIZE : 
                           Math.min(pageSize, MAX_PAGE_SIZE);
        
        return new int[]{validPageNum, validPageSize};
    }

    /**
     * 创建MyBatis-Plus分页对象
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页对象
     */
    public static <T> Page<T> createPage(Integer pageNum, Integer pageSize) {
        int[] params = validatePageParams(pageNum, pageSize);
        return new Page<>(params[0], params[1]);
    }

    /**
     * 创建MyBatis-Plus分页对象（带排序）
     * 
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param orderBy   排序字段
     * @param sortOrder 排序方向（ASC/DESC）
     * @return 分页对象
     */
    public static <T> Page<T> createPage(Integer pageNum, Integer pageSize, String orderBy, String sortOrder) {
        Page<T> page = createPage(pageNum, pageSize);
        
        if (StrUtil.isNotBlank(orderBy)) {
            boolean isAsc = StrUtil.isBlank(sortOrder) || "ASC".equalsIgnoreCase(sortOrder);
            if (isAsc) {
                page.addOrder(com.baomidou.mybatisplus.core.metadata.OrderItem.asc(orderBy));
            } else {
                page.addOrder(com.baomidou.mybatisplus.core.metadata.OrderItem.desc(orderBy));
            }
        }
        
        return page;
    }

    /**
     * 创建分页请求对象
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页请求对象
     */
    public static PageRequest createPageRequest(Integer pageNum, Integer pageSize) {
        int[] params = validatePageParams(pageNum, pageSize);
        return new PageRequest(params[0], params[1]);
    }

    /**
     * 创建分页请求对象（带排序）
     * 
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param orderBy   排序字段
     * @param sortOrder 排序方向
     * @return 分页请求对象
     */
    public static PageRequest createPageRequest(Integer pageNum, Integer pageSize, String orderBy, String sortOrder) {
        int[] params = validatePageParams(pageNum, pageSize);
        return new PageRequest(params[0], params[1], orderBy, sortOrder);
    }

    // ==================== 分页结果转换 ====================

    /**
     * 将MyBatis-Plus分页结果转换为PageInfo
     * 
     * @param page MyBatis-Plus分页结果
     * @return PageInfo对象
     */
    public static <T> PageInfo<T> convertToPageInfo(IPage<T> page) {
        if (page == null) {
            return new PageInfo<>(DEFAULT_PAGE_NUM, DEFAULT_PAGE_SIZE, 0, Collections.emptyList());
        }
        
        return new PageInfo<>(
            page.getCurrent(),
            page.getSize(),
            page.getTotal(),
            page.getRecords()
        );
    }

    /**
     * 将MyBatis-Plus分页结果转换为PageInfo（带数据转换）
     * 
     * @param page      MyBatis-Plus分页结果
     * @param converter 数据转换器
     * @return PageInfo对象
     */
    public static <T, R> PageInfo<R> convertToPageInfo(IPage<T> page, Function<T, R> converter) {
        if (page == null) {
            return new PageInfo<>(DEFAULT_PAGE_NUM, DEFAULT_PAGE_SIZE, 0, Collections.emptyList());
        }
        
        List<R> convertedList = page.getRecords().stream()
            .map(converter)
            .collect(Collectors.toList());
        
        return new PageInfo<>(
            page.getCurrent(),
            page.getSize(),
            page.getTotal(),
            convertedList
        );
    }

    /**
     * 将列表转换为分页结果
     * 
     * @param list     完整列表
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return PageInfo对象
     */
    public static <T> PageInfo<T> convertListToPageInfo(List<T> list, int pageNum, int pageSize) {
        if (CollUtil.isEmpty(list)) {
            return new PageInfo<>(pageNum, pageSize, 0, Collections.emptyList());
        }
        
        int total = list.size();
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);
        
        List<T> pageList;
        if (startIndex >= total) {
            pageList = Collections.emptyList();
        } else {
            pageList = list.subList(startIndex, endIndex);
        }
        
        return new PageInfo<>(pageNum, pageSize, total, pageList);
    }

    /**
     * 创建空的分页结果
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 空的PageInfo对象
     */
    public static <T> PageInfo<T> createEmptyPageInfo(int pageNum, int pageSize) {
        return new PageInfo<>(pageNum, pageSize, 0, Collections.emptyList());
    }

    // ==================== 分页计算 ====================

    /**
     * 计算总页数
     * 
     * @param total    总记录数
     * @param pageSize 每页大小
     * @return 总页数
     */
    public static long calculateTotalPages(long total, int pageSize) {
        if (pageSize <= 0) {
            return 0;
        }
        return (total + pageSize - 1) / pageSize;
    }

    /**
     * 计算偏移量
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 偏移量
     */
    public static long calculateOffset(int pageNum, int pageSize) {
        return (long) (pageNum - 1) * pageSize;
    }

    /**
     * 计算起始行号
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 起始行号（从1开始）
     */
    public static long calculateStartRow(int pageNum, int pageSize) {
        return calculateOffset(pageNum, pageSize) + 1;
    }

    /**
     * 计算结束行号
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param total    总记录数
     * @return 结束行号
     */
    public static long calculateEndRow(int pageNum, int pageSize, long total) {
        return Math.min((long) pageNum * pageSize, total);
    }

    /**
     * 判断是否有下一页
     * 
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param total    总记录数
     * @return 是否有下一页
     */
    public static boolean hasNextPage(int pageNum, int pageSize, long total) {
        return (long) pageNum * pageSize < total;
    }

    /**
     * 判断是否有上一页
     * 
     * @param pageNum 当前页码
     * @return 是否有上一页
     */
    public static boolean hasPreviousPage(int pageNum) {
        return pageNum > 1;
    }

    /**
     * 获取下一页页码
     * 
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param total    总记录数
     * @return 下一页页码，如果没有下一页返回当前页码
     */
    public static int getNextPageNum(int pageNum, int pageSize, long total) {
        return hasNextPage(pageNum, pageSize, total) ? pageNum + 1 : pageNum;
    }

    /**
     * 获取上一页页码
     * 
     * @param pageNum 当前页码
     * @return 上一页页码，如果没有上一页返回当前页码
     */
    public static int getPreviousPageNum(int pageNum) {
        return hasPreviousPage(pageNum) ? pageNum - 1 : pageNum;
    }

    // ==================== 分页导航 ====================

    /**
     * 创建分页导航
     * 
     * @param currentPage  当前页码
     * @param totalPages   总页数
     * @param displayPages 显示的页码数量
     * @return 分页导航对象
     */
    public static PageNavigation createPageNavigation(long currentPage, long totalPages, int displayPages) {
        return new PageNavigation(currentPage, totalPages, displayPages);
    }

    /**
     * 创建分页导航（默认显示5个页码）
     * 
     * @param currentPage 当前页码
     * @param totalPages  总页数
     * @return 分页导航对象
     */
    public static PageNavigation createPageNavigation(long currentPage, long totalPages) {
        return createPageNavigation(currentPage, totalPages, 5);
    }

    /**
     * 生成分页URL
     * 
     * @param baseUrl  基础URL
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param params   其他参数
     * @return 分页URL
     */
    public static String generatePageUrl(String baseUrl, int pageNum, int pageSize, Map<String, Object> params) {
        StringBuilder url = new StringBuilder(baseUrl);
        
        if (!baseUrl.contains("?")) {
            url.append("?");
        } else {
            url.append("&");
        }
        
        url.append("pageNum=").append(pageNum)
           .append("&pageSize=").append(pageSize);
        
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (entry.getValue() != null) {
                    url.append("&").append(entry.getKey()).append("=").append(entry.getValue());
                }
            }
        }
        
        return url.toString();
    }

    // ==================== 分页优化 ====================

    /**
     * 检查分页参数是否合理
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param total    总记录数
     * @return 检查结果
     */
    public static Map<String, Object> checkPageParams(int pageNum, int pageSize, long total) {
        Map<String, Object> result = new HashMap<>();
        
        boolean valid = true;
        List<String> warnings = new ArrayList<>();
        
        // 检查页码
        if (pageNum < 1) {
            valid = false;
            warnings.add("页码不能小于1");
        }
        
        // 检查每页大小
        if (pageSize < 1) {
            valid = false;
            warnings.add("每页大小不能小于1");
        } else if (pageSize > MAX_PAGE_SIZE) {
            warnings.add("每页大小超过最大限制: " + MAX_PAGE_SIZE);
        }
        
        // 检查页码是否超出范围
        if (total > 0) {
            long totalPages = calculateTotalPages(total, pageSize);
            if (pageNum > totalPages) {
                warnings.add("页码超出总页数: " + totalPages);
            }
        }
        
        // 检查是否可能导致性能问题
        long offset = calculateOffset(pageNum, pageSize);
        if (offset > 10000) {
            warnings.add("偏移量过大可能导致性能问题: " + offset);
        }
        
        result.put("valid", valid);
        result.put("warnings", warnings);
        result.put("totalPages", total > 0 ? calculateTotalPages(total, pageSize) : 0);
        result.put("offset", offset);
        
        return result;
    }

    /**
     * 优化大偏移量分页
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param total    总记录数
     * @return 优化建议
     */
    public static Map<String, Object> optimizeLargeOffset(int pageNum, int pageSize, long total) {
        Map<String, Object> result = new HashMap<>();
        
        long offset = calculateOffset(pageNum, pageSize);
        long totalPages = calculateTotalPages(total, pageSize);
        
        // 如果偏移量很大，建议使用游标分页
        if (offset > 10000) {
            result.put("useCursorPaging", true);
            result.put("reason", "偏移量过大，建议使用游标分页");
        }
        
        // 如果请求的页码接近末尾，建议从后往前查询
        if (pageNum > totalPages * 0.8) {
            result.put("useReverseQuery", true);
            result.put("reason", "页码接近末尾，建议从后往前查询");
        }
        
        // 如果每页大小过大，建议减小
        if (pageSize > 100) {
            result.put("reducePageSize", true);
            result.put("suggestedPageSize", 50);
            result.put("reason", "每页大小过大，建议减小到50");
        }
        
        result.put("offset", offset);
        result.put("totalPages", totalPages);
        
        return result;
    }

    // ==================== 业务相关方法 ====================

    /**
     * 创建商品列表分页
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页对象
     */
    public static <T> Page<T> createProductPage(Integer pageNum, Integer pageSize) {
        return createPage(pageNum, pageSize, "sort_order", "ASC");
    }

    /**
     * 创建订单列表分页
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页对象
     */
    public static <T> Page<T> createOrderPage(Integer pageNum, Integer pageSize) {
        return createPage(pageNum, pageSize, "create_time", "DESC");
    }

    /**
     * 创建用户列表分页
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页对象
     */
    public static <T> Page<T> createUserPage(Integer pageNum, Integer pageSize) {
        return createPage(pageNum, pageSize, "create_time", "DESC");
    }

    /**
     * 创建评价列表分页
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页对象
     */
    public static <T> Page<T> createReviewPage(Integer pageNum, Integer pageSize) {
        return createPage(pageNum, pageSize, "create_time", "DESC");
    }

    /**
     * 创建搜索结果分页
     * 
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param orderBy  排序字段
     * @return 分页对象
     */
    public static <T> Page<T> createSearchPage(Integer pageNum, Integer pageSize, String orderBy) {
        String sortOrder = "relevance".equals(orderBy) ? "DESC" : "ASC";
        return createPage(pageNum, pageSize, orderBy, sortOrder);
    }

    /**
     * 获取热门商品分页参数
     * 
     * @return 分页参数
     */
    public static PageRequest getHotProductPageRequest() {
        return createPageRequest(1, 20, "sales_count", "DESC");
    }

    /**
     * 获取最新商品分页参数
     * 
     * @return 分页参数
     */
    public static PageRequest getLatestProductPageRequest() {
        return createPageRequest(1, 20, "create_time", "DESC");
    }

    /**
     * 获取推荐商品分页参数
     * 
     * @return 分页参数
     */
    public static PageRequest getRecommendProductPageRequest() {
        return createPageRequest(1, 10, "recommend_score", "DESC");
    }

    /**
     * 记录分页查询日志
     * 
     * @param pageInfo 分页信息
     * @param costTime 查询耗时（毫秒）
     */
    public static void logPageQuery(PageInfo<?> pageInfo, long costTime) {
        if (pageInfo != null) {
            log.info("分页查询 - 页码: {}, 每页: {}, 总数: {}, 总页数: {}, 耗时: {}ms", 
                pageInfo.getPageNum(), pageInfo.getPageSize(), 
                pageInfo.getTotal(), pageInfo.getPages(), costTime);
            
            // 如果查询耗时过长，记录警告
            if (costTime > 1000) {
                log.warn("分页查询耗时过长: {}ms, 页码: {}, 偏移量: {}", 
                    costTime, pageInfo.getPageNum(), pageInfo.getStartRow() - 1);
            }
        }
    }

    /**
     * 验证分页查询权限
     * 
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @param maxPageNum 最大允许页码
     * @return 是否有权限
     */
    public static boolean validatePagePermission(int pageNum, int pageSize, int maxPageNum) {
        // 检查页码是否超出限制
        if (pageNum > maxPageNum) {
            log.warn("页码超出权限限制: {} > {}", pageNum, maxPageNum);
            return false;
        }
        
        // 检查每页大小是否合理
        if (pageSize > MAX_PAGE_SIZE) {
            log.warn("每页大小超出限制: {} > {}", pageSize, MAX_PAGE_SIZE);
            return false;
        }
        
        return true;
    }
}