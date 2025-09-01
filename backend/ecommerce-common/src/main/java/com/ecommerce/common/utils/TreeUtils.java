package com.ecommerce.common.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 树形结构工具类
 * 提供树形数据结构的构建和操作功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class TreeUtils {

    /**
     * 树节点接口
     */
    public interface TreeNode<T> {
        /**
         * 获取节点ID
         * 
         * @return 节点ID
         */
        T getId();

        /**
         * 获取父节点ID
         * 
         * @return 父节点ID
         */
        T getParentId();

        /**
         * 获取子节点列表
         * 
         * @return 子节点列表
         */
        List<? extends TreeNode<T>> getChildren();

        /**
         * 设置子节点列表
         * 
         * @param children 子节点列表
         */
        void setChildren(List<? extends TreeNode<T>> children);
    }

    /**
     * 简单树节点实现
     */
    public static class SimpleTreeNode implements TreeNode<Long> {
        private Long id;
        private Long parentId;
        private String name;
        private Integer sort;
        private List<SimpleTreeNode> children;
        private Map<String, Object> extra;

        public SimpleTreeNode() {
            this.children = new ArrayList<>();
            this.extra = new HashMap<>();
        }

        public SimpleTreeNode(Long id, Long parentId, String name) {
            this();
            this.id = id;
            this.parentId = parentId;
            this.name = name;
        }

        @Override
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        @Override
        public Long getParentId() {
            return parentId;
        }

        public void setParentId(Long parentId) {
            this.parentId = parentId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getSort() {
            return sort;
        }

        public void setSort(Integer sort) {
            this.sort = sort;
        }

        @Override
        @SuppressWarnings("unchecked")
        public List<SimpleTreeNode> getChildren() {
            return children;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void setChildren(List<? extends TreeNode<Long>> children) {
            this.children = (List<SimpleTreeNode>) children;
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

        public Object getExtra(String key) {
            return this.extra.get(key);
        }
    }

    /**
     * 树构建配置
     */
    public static class TreeConfig<T> {
        private T rootParentId;
        private boolean includeRoot = true;
        private Comparator<? super TreeNode<T>> comparator;
        private int maxDepth = Integer.MAX_VALUE;
        private boolean lazy = false;

        public TreeConfig() {
        }

        public TreeConfig(T rootParentId) {
            this.rootParentId = rootParentId;
        }

        public T getRootParentId() {
            return rootParentId;
        }

        public TreeConfig<T> setRootParentId(T rootParentId) {
            this.rootParentId = rootParentId;
            return this;
        }

        public boolean isIncludeRoot() {
            return includeRoot;
        }

        public TreeConfig<T> setIncludeRoot(boolean includeRoot) {
            this.includeRoot = includeRoot;
            return this;
        }

        public Comparator<? super TreeNode<T>> getComparator() {
            return comparator;
        }

        public TreeConfig<T> setComparator(Comparator<? super TreeNode<T>> comparator) {
            this.comparator = comparator;
            return this;
        }

        public int getMaxDepth() {
            return maxDepth;
        }

        public TreeConfig<T> setMaxDepth(int maxDepth) {
            this.maxDepth = maxDepth;
            return this;
        }

        public boolean isLazy() {
            return lazy;
        }

        public TreeConfig<T> setLazy(boolean lazy) {
            this.lazy = lazy;
            return this;
        }
    }

    /**
     * 构建树形结构
     * 
     * @param nodes  节点列表
     * @param config 配置
     * @param <T>    ID类型
     * @param <N>    节点类型
     * @return 树形结构
     */
    public static <T, N extends TreeNode<T>> List<N> buildTree(List<N> nodes, TreeConfig<T> config) {
        if (CollUtil.isEmpty(nodes)) {
            return new ArrayList<>();
        }

        // 按ID分组，便于查找
        Map<T, N> nodeMap = nodes.stream()
            .collect(Collectors.toMap(TreeNode::getId, Function.identity(), (existing, replacement) -> existing));

        List<N> rootNodes = new ArrayList<>();

        for (N node : nodes) {
            T parentId = node.getParentId();
            
            // 判断是否为根节点
            if (isRootNode(parentId, config.getRootParentId())) {
                if (config.isIncludeRoot()) {
                    rootNodes.add(node);
                }
            } else {
                // 查找父节点并添加到其子节点列表
                N parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    addChild(parentNode, node);
                }
            }
        }

        // 排序
        if (config.getComparator() != null) {
            sortTree(rootNodes, config.getComparator());
        }

        // 限制深度
        if (config.getMaxDepth() < Integer.MAX_VALUE) {
            limitDepth(rootNodes, config.getMaxDepth(), 1);
        }

        return rootNodes;
    }

    /**
     * 构建树形结构（使用默认配置）
     * 
     * @param nodes        节点列表
     * @param rootParentId 根节点父ID
     * @param <T>          ID类型
     * @param <N>          节点类型
     * @return 树形结构
     */
    public static <T, N extends TreeNode<T>> List<N> buildTree(List<N> nodes, T rootParentId) {
        return buildTree(nodes, new TreeConfig<>(rootParentId));
    }

    /**
     * 构建树形结构（根节点父ID为null）
     * 
     * @param nodes 节点列表
     * @param <N>   节点类型
     * @return 树形结构
     */
    public static <N extends TreeNode<Long>> List<N> buildTree(List<N> nodes) {
        return buildTree(nodes, new TreeConfig<>(null));
    }

    /**
     * 判断是否为根节点
     * 
     * @param parentId     父节点ID
     * @param rootParentId 根节点父ID
     * @param <T>          ID类型
     * @return 是否为根节点
     */
    private static <T> boolean isRootNode(T parentId, T rootParentId) {
        if (rootParentId == null) {
            return parentId == null;
        }
        return ObjectUtil.equal(parentId, rootParentId);
    }

    /**
     * 添加子节点
     * 
     * @param parent 父节点
     * @param child  子节点
     * @param <T>    ID类型
     * @param <N>    节点类型
     */
    @SuppressWarnings("unchecked")
    private static <T, N extends TreeNode<T>> void addChild(N parent, N child) {
        List<N> children = (List<N>) parent.getChildren();
        if (children == null) {
            children = new ArrayList<>();
            parent.setChildren(children);
        }
        children.add(child);
    }

    /**
     * 对树进行排序
     * 
     * @param nodes      节点列表
     * @param comparator 比较器
     * @param <T>        ID类型
     * @param <N>        节点类型
     */
    private static <T, N extends TreeNode<T>> void sortTree(List<N> nodes, Comparator<? super TreeNode<T>> comparator) {
        if (CollUtil.isEmpty(nodes) || comparator == null) {
            return;
        }

        nodes.sort(comparator);

        for (N node : nodes) {
            @SuppressWarnings("unchecked")
            List<N> children = (List<N>) node.getChildren();
            if (CollUtil.isNotEmpty(children)) {
                sortTree(children, comparator);
            }
        }
    }

    /**
     * 限制树的深度
     * 
     * @param nodes       节点列表
     * @param maxDepth    最大深度
     * @param currentDepth 当前深度
     * @param <T>         ID类型
     * @param <N>         节点类型
     */
    private static <T, N extends TreeNode<T>> void limitDepth(List<N> nodes, int maxDepth, int currentDepth) {
        if (CollUtil.isEmpty(nodes) || currentDepth >= maxDepth) {
            return;
        }

        for (N node : nodes) {
            if (currentDepth == maxDepth) {
                node.setChildren(new ArrayList<>());
            } else {
                @SuppressWarnings("unchecked")
                List<N> children = (List<N>) node.getChildren();
                if (CollUtil.isNotEmpty(children)) {
                    limitDepth(children, maxDepth, currentDepth + 1);
                }
            }
        }
    }

    /**
     * 将树形结构转换为扁平列表
     * 
     * @param tree 树形结构
     * @param <T>  ID类型
     * @param <N>  节点类型
     * @return 扁平列表
     */
    public static <T, N extends TreeNode<T>> List<N> treeToList(List<N> tree) {
        List<N> result = new ArrayList<>();
        if (CollUtil.isEmpty(tree)) {
            return result;
        }

        for (N node : tree) {
            result.add(node);
            @SuppressWarnings("unchecked")
            List<N> children = (List<N>) node.getChildren();
            if (CollUtil.isNotEmpty(children)) {
                result.addAll(treeToList(children));
            }
        }

        return result;
    }

    /**
     * 在树中查找节点
     * 
     * @param tree 树形结构
     * @param id   节点ID
     * @param <T>  ID类型
     * @param <N>  节点类型
     * @return 找到的节点，未找到返回null
     */
    public static <T, N extends TreeNode<T>> N findNode(List<N> tree, T id) {
        if (CollUtil.isEmpty(tree) || id == null) {
            return null;
        }

        for (N node : tree) {
            if (ObjectUtil.equal(node.getId(), id)) {
                return node;
            }
            @SuppressWarnings("unchecked")
            List<N> children = (List<N>) node.getChildren();
            if (CollUtil.isNotEmpty(children)) {
                N found = findNode(children, id);
                if (found != null) {
                    return found;
                }
            }
        }

        return null;
    }

    /**
     * 获取节点的所有祖先节点ID
     * 
     * @param nodes  所有节点列表
     * @param nodeId 节点ID
     * @param <T>    ID类型
     * @param <N>    节点类型
     * @return 祖先节点ID列表（从根到父）
     */
    public static <T, N extends TreeNode<T>> List<T> getAncestorIds(List<N> nodes, T nodeId) {
        List<T> ancestors = new ArrayList<>();
        if (CollUtil.isEmpty(nodes) || nodeId == null) {
            return ancestors;
        }

        Map<T, N> nodeMap = nodes.stream()
            .collect(Collectors.toMap(TreeNode::getId, Function.identity(), (existing, replacement) -> existing));

        N currentNode = nodeMap.get(nodeId);
        while (currentNode != null && currentNode.getParentId() != null) {
            T parentId = currentNode.getParentId();
            ancestors.add(0, parentId); // 插入到开头，保持从根到父的顺序
            currentNode = nodeMap.get(parentId);
        }

        return ancestors;
    }

    /**
     * 获取节点的所有后代节点ID
     * 
     * @param tree   树形结构
     * @param nodeId 节点ID
     * @param <T>    ID类型
     * @param <N>    节点类型
     * @return 后代节点ID列表
     */
    public static <T, N extends TreeNode<T>> List<T> getDescendantIds(List<N> tree, T nodeId) {
        List<T> descendants = new ArrayList<>();
        if (CollUtil.isEmpty(tree) || nodeId == null) {
            return descendants;
        }

        N targetNode = findNode(tree, nodeId);
        if (targetNode != null) {
            collectDescendantIds(targetNode, descendants);
        }

        return descendants;
    }

    /**
     * 收集后代节点ID
     * 
     * @param node        节点
     * @param descendants 后代ID列表
     * @param <T>         ID类型
     * @param <N>         节点类型
     */
    private static <T, N extends TreeNode<T>> void collectDescendantIds(N node, List<T> descendants) {
        @SuppressWarnings("unchecked")
        List<N> children = (List<N>) node.getChildren();
        if (CollUtil.isNotEmpty(children)) {
            for (N child : children) {
                descendants.add(child.getId());
                collectDescendantIds(child, descendants);
            }
        }
    }

    /**
     * 获取树的最大深度
     * 
     * @param tree 树形结构
     * @param <T>  ID类型
     * @param <N>  节点类型
     * @return 最大深度
     */
    public static <T, N extends TreeNode<T>> int getMaxDepth(List<N> tree) {
        if (CollUtil.isEmpty(tree)) {
            return 0;
        }

        int maxDepth = 0;
        for (N node : tree) {
            int depth = getNodeDepth(node, 1);
            maxDepth = Math.max(maxDepth, depth);
        }

        return maxDepth;
    }

    /**
     * 获取节点深度
     * 
     * @param node         节点
     * @param currentDepth 当前深度
     * @param <T>          ID类型
     * @param <N>          节点类型
     * @return 节点深度
     */
    private static <T, N extends TreeNode<T>> int getNodeDepth(N node, int currentDepth) {
        @SuppressWarnings("unchecked")
        List<N> children = (List<N>) node.getChildren();
        if (CollUtil.isEmpty(children)) {
            return currentDepth;
        }

        int maxChildDepth = currentDepth;
        for (N child : children) {
            int childDepth = getNodeDepth(child, currentDepth + 1);
            maxChildDepth = Math.max(maxChildDepth, childDepth);
        }

        return maxChildDepth;
    }

    /**
     * 获取叶子节点
     * 
     * @param tree 树形结构
     * @param <T>  ID类型
     * @param <N>  节点类型
     * @return 叶子节点列表
     */
    public static <T, N extends TreeNode<T>> List<N> getLeafNodes(List<N> tree) {
        List<N> leafNodes = new ArrayList<>();
        if (CollUtil.isEmpty(tree)) {
            return leafNodes;
        }

        for (N node : tree) {
            collectLeafNodes(node, leafNodes);
        }

        return leafNodes;
    }

    /**
     * 收集叶子节点
     * 
     * @param node      节点
     * @param leafNodes 叶子节点列表
     * @param <T>       ID类型
     * @param <N>       节点类型
     */
    private static <T, N extends TreeNode<T>> void collectLeafNodes(N node, List<N> leafNodes) {
        @SuppressWarnings("unchecked")
        List<N> children = (List<N>) node.getChildren();
        if (CollUtil.isEmpty(children)) {
            leafNodes.add(node);
        } else {
            for (N child : children) {
                collectLeafNodes(child, leafNodes);
            }
        }
    }

    /**
     * 过滤树节点
     * 
     * @param tree      树形结构
     * @param predicate 过滤条件
     * @param <T>       ID类型
     * @param <N>       节点类型
     * @return 过滤后的树
     */
    public static <T, N extends TreeNode<T>> List<N> filterTree(List<N> tree, java.util.function.Predicate<N> predicate) {
        if (CollUtil.isEmpty(tree)) {
            return new ArrayList<>();
        }

        List<N> result = new ArrayList<>();
        for (N node : tree) {
            N filteredNode = filterNode(node, predicate);
            if (filteredNode != null) {
                result.add(filteredNode);
            }
        }

        return result;
    }

    /**
     * 过滤单个节点
     * 
     * @param node      节点
     * @param predicate 过滤条件
     * @param <T>       ID类型
     * @param <N>       节点类型
     * @return 过滤后的节点
     */
    @SuppressWarnings("unchecked")
    private static <T, N extends TreeNode<T>> N filterNode(N node, java.util.function.Predicate<N> predicate) {
        List<N> children = (List<N>) node.getChildren();
        List<N> filteredChildren = new ArrayList<>();

        if (CollUtil.isNotEmpty(children)) {
            for (N child : children) {
                N filteredChild = filterNode(child, predicate);
                if (filteredChild != null) {
                    filteredChildren.add(filteredChild);
                }
            }
        }

        // 如果当前节点满足条件，或者有满足条件的子节点，则保留
        if (predicate.test(node) || CollUtil.isNotEmpty(filteredChildren)) {
            try {
                // 创建节点副本
                N copy = (N) node.getClass().getDeclaredConstructor().newInstance();
                // 这里需要根据具体的节点类型来复制属性
                // 简化处理，直接返回原节点并设置过滤后的子节点
                node.setChildren(filteredChildren);
                return node;
            } catch (Exception e) {
                // 如果无法创建副本，直接返回原节点
                node.setChildren(filteredChildren);
                return node;
            }
        }

        return null;
    }

    /**
     * 树形结构转JSON字符串
     * 
     * @param tree 树形结构
     * @param <T>  ID类型
     * @param <N>  节点类型
     * @return JSON字符串
     */
    public static <T, N extends TreeNode<T>> String treeToJson(List<N> tree) {
        return JSONUtil.toJsonStr(tree);
    }

    /**
     * 检查树是否有环
     * 
     * @param nodes 节点列表
     * @param <T>   ID类型
     * @param <N>   节点类型
     * @return 是否有环
     */
    public static <T, N extends TreeNode<T>> boolean hasCycle(List<N> nodes) {
        if (CollUtil.isEmpty(nodes)) {
            return false;
        }

        Map<T, N> nodeMap = nodes.stream()
            .collect(Collectors.toMap(TreeNode::getId, Function.identity(), (existing, replacement) -> existing));

        Set<T> visited = new HashSet<>();
        Set<T> recursionStack = new HashSet<>();

        for (N node : nodes) {
            if (hasCycleDFS(node, nodeMap, visited, recursionStack)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 深度优先搜索检查环
     * 
     * @param node           当前节点
     * @param nodeMap        节点映射
     * @param visited        已访问节点
     * @param recursionStack 递归栈
     * @param <T>            ID类型
     * @param <N>            节点类型
     * @return 是否有环
     */
    private static <T, N extends TreeNode<T>> boolean hasCycleDFS(N node, Map<T, N> nodeMap, Set<T> visited, Set<T> recursionStack) {
        T nodeId = node.getId();
        
        if (recursionStack.contains(nodeId)) {
            return true; // 发现环
        }
        
        if (visited.contains(nodeId)) {
            return false; // 已经访问过，没有环
        }

        visited.add(nodeId);
        recursionStack.add(nodeId);

        T parentId = node.getParentId();
        if (parentId != null) {
            N parentNode = nodeMap.get(parentId);
            if (parentNode != null && hasCycleDFS(parentNode, nodeMap, visited, recursionStack)) {
                return true;
            }
        }

        recursionStack.remove(nodeId);
        return false;
    }

    // ==================== 业务相关方法 ====================

    /**
     * 构建商品分类树
     * 
     * @param categories 分类列表
     * @return 分类树
     */
    public static List<SimpleTreeNode> buildCategoryTree(List<SimpleTreeNode> categories) {
        TreeConfig<Long> config = new TreeConfig<Long>(0L)
            .setComparator(Comparator.comparing(node -> {
                if (node instanceof SimpleTreeNode) {
                    Integer sort = ((SimpleTreeNode) node).getSort();
                    return sort != null ? sort : Integer.MAX_VALUE;
                }
                return Integer.MAX_VALUE;
            }));
        
        return buildTree((List<SimpleTreeNode>) categories, config);
    }

    /**
     * 构建菜单树
     * 
     * @param menus 菜单列表
     * @return 菜单树
     */
    public static List<SimpleTreeNode> buildMenuTree(List<SimpleTreeNode> menus) {
        TreeConfig<Long> config = new TreeConfig<Long>(0L)
            .setComparator(Comparator.comparing(node -> {
                if (node instanceof SimpleTreeNode) {
                    Integer sort = ((SimpleTreeNode) node).getSort();
                    return sort != null ? sort : Integer.MAX_VALUE;
                }
                return Integer.MAX_VALUE;
            }));
        
        return buildTree((List<SimpleTreeNode>) menus, config);
    }

    /**
     * 构建组织架构树
     * 
     * @param departments 部门列表
     * @return 组织架构树
     */
    public static List<SimpleTreeNode> buildDepartmentTree(List<SimpleTreeNode> departments) {
        TreeConfig<Long> config = new TreeConfig<Long>(0L)
            .setComparator(Comparator.comparing(node -> {
                if (node instanceof SimpleTreeNode) {
                    String name = ((SimpleTreeNode) node).getName();
                    return name != null ? name : "";
                }
                return "";
            }));
        
        return buildTree((List<SimpleTreeNode>) departments, config);
    }

    /**
     * 构建地区树
     * 
     * @param regions 地区列表
     * @return 地区树
     */
    public static List<SimpleTreeNode> buildRegionTree(List<SimpleTreeNode> regions) {
        TreeConfig<Long> config = new TreeConfig<Long>(0L)
            .setComparator(Comparator.comparing(node -> {
                if (node instanceof SimpleTreeNode) {
                    Integer sort = ((SimpleTreeNode) node).getSort();
                    return sort != null ? sort : Integer.MAX_VALUE;
                }
                return Integer.MAX_VALUE;
            }));
        
        return buildTree((List<SimpleTreeNode>) regions, config);
    }

    /**
     * 获取分类路径
     * 
     * @param categories 所有分类
     * @param categoryId 分类ID
     * @return 分类路径（如："电子产品 > 手机 > 智能手机"）
     */
    public static String getCategoryPath(List<SimpleTreeNode> categories, Long categoryId) {
        if (CollUtil.isEmpty(categories) || categoryId == null) {
            return "";
        }

        Map<Long, SimpleTreeNode> categoryMap = categories.stream()
            .collect(Collectors.toMap(SimpleTreeNode::getId, Function.identity(), (existing, replacement) -> existing));

        List<String> path = new ArrayList<>();
        SimpleTreeNode current = categoryMap.get(categoryId);
        
        while (current != null) {
            path.add(0, current.getName()); // 插入到开头
            Long parentId = current.getParentId();
            if (parentId == null || parentId.equals(0L)) {
                break;
            }
            current = categoryMap.get(parentId);
        }

        return String.join(" > ", path);
    }

    /**
     * 检查是否可以移动节点
     * 
     * @param nodes    所有节点
     * @param nodeId   要移动的节点ID
     * @param targetId 目标父节点ID
     * @param <T>      ID类型
     * @param <N>      节点类型
     * @return 是否可以移动
     */
    public static <T, N extends TreeNode<T>> boolean canMoveNode(List<N> nodes, T nodeId, T targetId) {
        if (ObjectUtil.equal(nodeId, targetId)) {
            return false; // 不能移动到自己
        }

        // 检查目标节点是否是当前节点的后代
        List<T> descendants = getDescendantIds(buildTree(nodes, (T) null), nodeId);
        return !descendants.contains(targetId);
    }

    /**
     * 创建简单树节点
     * 
     * @param id       节点ID
     * @param parentId 父节点ID
     * @param name     节点名称
     * @return 简单树节点
     */
    public static SimpleTreeNode createSimpleNode(Long id, Long parentId, String name) {
        return new SimpleTreeNode(id, parentId, name);
    }

    /**
     * 创建简单树节点（带排序）
     * 
     * @param id       节点ID
     * @param parentId 父节点ID
     * @param name     节点名称
     * @param sort     排序
     * @return 简单树节点
     */
    public static SimpleTreeNode createSimpleNode(Long id, Long parentId, String name, Integer sort) {
        SimpleTreeNode node = new SimpleTreeNode(id, parentId, name);
        node.setSort(sort);
        return node;
    }
}