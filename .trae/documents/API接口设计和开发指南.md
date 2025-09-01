# API接口设计和开发指南

## 1. 文档概述

本文档详细介绍电商系统API接口的设计规范、开发流程和最佳实践，包括RESTful API设计、统一响应格式、异常处理、接口文档生成、测试方法等内容。

## 2. API设计规范

### 2.1 RESTful API设计原则

#### 2.1.1 URL设计规范
```
# 资源命名规范
GET    /api/v1/users              # 获取用户列表
GET    /api/v1/users/{id}         # 获取指定用户
POST   /api/v1/users              # 创建用户
PUT    /api/v1/users/{id}         # 更新用户
DELETE /api/v1/users/{id}         # 删除用户

# 嵌套资源
GET    /api/v1/users/{id}/orders  # 获取用户的订单列表
POST   /api/v1/users/{id}/orders  # 为用户创建订单

# 查询参数
GET    /api/v1/products?category=1&page=1&size=20&sort=price,desc
```

#### 2.1.2 HTTP状态码规范
```java
/**
 * HTTP状态码使用规范
 */
public class HttpStatusConstants {
    // 成功响应
    public static final int OK = 200;                    // 请求成功
    public static final int CREATED = 201;               // 资源创建成功
    public static final int NO_CONTENT = 204;            // 请求成功但无返回内容
    
    // 客户端错误
    public static final int BAD_REQUEST = 400;           // 请求参数错误
    public static final int UNAUTHORIZED = 401;          // 未授权
    public static final int FORBIDDEN = 403;             // 禁止访问
    public static final int NOT_FOUND = 404;             // 资源不存在
    public static final int METHOD_NOT_ALLOWED = 405;    // 方法不允许
    public static final int CONFLICT = 409;              // 资源冲突
    public static final int UNPROCESSABLE_ENTITY = 422;  // 参数验证失败
    
    // 服务器错误
    public static final int INTERNAL_SERVER_ERROR = 500; // 服务器内部错误
    public static final int BAD_GATEWAY = 502;           // 网关错误
    public static final int SERVICE_UNAVAILABLE = 503;   // 服务不可用
}
```

### 2.2 统一响应格式

#### 2.2.1 响应结果封装
```java
/**
 * 统一API响应结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResult<T> {
    /**
     * 响应码
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 时间戳
     */
    private Long timestamp;
    
    /**
     * 请求ID（用于链路追踪）
     */
    private String requestId;
    
    /**
     * 成功响应
     */
    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(200, "操作成功", data, System.currentTimeMillis(), getRequestId());
    }
    
    public static <T> ApiResult<T> success(String message, T data) {
        return new ApiResult<>(200, message, data, System.currentTimeMillis(), getRequestId());
    }
    
    /**
     * 失败响应
     */
    public static <T> ApiResult<T> error(Integer code, String message) {
        return new ApiResult<>(code, message, null, System.currentTimeMillis(), getRequestId());
    }
    
    public static <T> ApiResult<T> error(ErrorCode errorCode) {
        return new ApiResult<>(errorCode.getCode(), errorCode.getMessage(), null, 
                              System.currentTimeMillis(), getRequestId());
    }
    
    /**
     * 获取请求ID
     */
    private static String getRequestId() {
        // 从MDC中获取请求ID
        return MDC.get("requestId");
    }
}
```

#### 2.2.2 分页响应格式
```java
/**
 * 分页响应结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    /**
     * 数据列表
     */
    private List<T> records;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 当前页码
     */
    private Long pageNum;
    
    /**
     * 每页大小
     */
    private Long pageSize;
    
    /**
     * 总页数
     */
    private Long totalPages;
    
    /**
     * 是否有下一页
     */
    private Boolean hasNext;
    
    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;
    
    /**
     * 构造分页结果
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setTotalPages(page.getPages());
        result.setHasNext(page.getCurrent() < page.getPages());
        result.setHasPrevious(page.getCurrent() > 1);
        return result;
    }
}
```

### 2.3 请求参数规范

#### 2.3.1 分页查询参数
```java
/**
 * 分页查询基础参数
 */
@Data
@ApiModel("分页查询参数")
public class PageQuery {
    @ApiModelProperty(value = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;
    
    @ApiModelProperty(value = "每页大小", example = "20")
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer pageSize = 20;
    
    @ApiModelProperty(value = "排序字段", example = "createTime")
    private String sortField;
    
    @ApiModelProperty(value = "排序方向", example = "desc")
    @Pattern(regexp = "^(asc|desc)$", message = "排序方向只能是asc或desc")
    private String sortOrder = "desc";
    
    /**
     * 构建分页对象
     */
    public <T> Page<T> buildPage() {
        Page<T> page = new Page<>(pageNum, pageSize);
        if (StrUtil.isNotBlank(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                page.addOrder(OrderItem.asc(StrUtil.toUnderlineCase(sortField)));
            } else {
                page.addOrder(OrderItem.desc(StrUtil.toUnderlineCase(sortField)));
            }
        }
        return page;
    }
}
```

#### 2.3.2 查询条件参数
```java
/**
 * 商品查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("商品查询参数")
public class ProductQueryVO extends PageQuery {
    @ApiModelProperty("商品名称")
    private String name;
    
    @ApiModelProperty("分类ID")
    private Long categoryId;
    
    @ApiModelProperty("品牌ID")
    private Long brandId;
    
    @ApiModelProperty("最低价格")
    @DecimalMin(value = "0", message = "价格不能小于0")
    private BigDecimal minPrice;
    
    @ApiModelProperty("最高价格")
    @DecimalMin(value = "0", message = "价格不能小于0")
    private BigDecimal maxPrice;
    
    @ApiModelProperty("商品状态")
    private Integer status;
    
    @ApiModelProperty("创建时间开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeStart;
    
    @ApiModelProperty("创建时间结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeEnd;
}
```

## 3. 控制器开发规范

### 3.1 用户管理接口

```java
/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/v1/users")
@Api(tags = "用户管理")
@Slf4j
@Validated
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取用户列表
     */
    @GetMapping
    @ApiOperation("获取用户列表")
    @PreAuthorize("hasAuthority('user:list')")
    public ApiResult<PageResult<UserVO>> getUserList(@Valid UserQueryVO queryVO) {
        PageResult<UserVO> result = userService.getUserList(queryVO);
        return ApiResult.success(result);
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取用户详情")
    @PreAuthorize("hasAuthority('user:detail')")
    public ApiResult<UserDetailVO> getUserDetail(
            @PathVariable @ApiParam("用户ID") Long id) {
        UserDetailVO user = userService.getUserDetail(id);
        return ApiResult.success(user);
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    @ApiOperation("创建用户")
    @PreAuthorize("hasAuthority('user:create')")
    public ApiResult<UserVO> createUser(@Valid @RequestBody UserCreateDTO createDTO) {
        UserVO user = userService.createUser(createDTO);
        return ApiResult.success("用户创建成功", user);
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @ApiOperation("更新用户")
    @PreAuthorize("hasAuthority('user:update')")
    public ApiResult<UserVO> updateUser(
            @PathVariable @ApiParam("用户ID") Long id,
            @Valid @RequestBody UserUpdateDTO updateDTO) {
        UserVO user = userService.updateUser(id, updateDTO);
        return ApiResult.success("用户更新成功", user);
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除用户")
    @PreAuthorize("hasAuthority('user:delete')")
    public ApiResult<Void> deleteUser(@PathVariable @ApiParam("用户ID") Long id) {
        userService.deleteUser(id);
        return ApiResult.success("用户删除成功", null);
    }
    
    /**
     * 批量删除用户
     */
    @DeleteMapping
    @ApiOperation("批量删除用户")
    @PreAuthorize("hasAuthority('user:delete')")
    public ApiResult<Void> batchDeleteUsers(@RequestBody @Valid BatchDeleteDTO deleteDTO) {
        userService.batchDeleteUsers(deleteDTO.getIds());
        return ApiResult.success("批量删除成功", null);
    }
    
    /**
     * 重置用户密码
     */
    @PostMapping("/{id}/reset-password")
    @ApiOperation("重置用户密码")
    @PreAuthorize("hasAuthority('user:reset-password')")
    public ApiResult<Void> resetPassword(
            @PathVariable @ApiParam("用户ID") Long id,
            @Valid @RequestBody ResetPasswordDTO resetDTO) {
        userService.resetPassword(id, resetDTO);
        return ApiResult.success("密码重置成功", null);
    }
    
    /**
     * 用户状态变更
     */
    @PostMapping("/{id}/status")
    @ApiOperation("变更用户状态")
    @PreAuthorize("hasAuthority('user:status')")
    public ApiResult<Void> changeUserStatus(
            @PathVariable @ApiParam("用户ID") Long id,
            @Valid @RequestBody UserStatusDTO statusDTO) {
        userService.changeUserStatus(id, statusDTO.getStatus());
        return ApiResult.success("状态变更成功", null);
    }
}
```

### 3.2 商品管理接口

```java
/**
 * 商品管理控制器
 */
@RestController
@RequestMapping("/api/v1/products")
@Api(tags = "商品管理")
@Slf4j
@Validated
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    /**
     * 获取商品列表
     */
    @GetMapping
    @ApiOperation("获取商品列表")
    public ApiResult<PageResult<ProductVO>> getProductList(@Valid ProductQueryVO queryVO) {
        PageResult<ProductVO> result = productService.getProductList(queryVO);
        return ApiResult.success(result);
    }
    
    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取商品详情")
    public ApiResult<ProductDetailVO> getProductDetail(
            @PathVariable @ApiParam("商品ID") Long id) {
        ProductDetailVO product = productService.getProductDetail(id);
        return ApiResult.success(product);
    }
    
    /**
     * 创建商品
     */
    @PostMapping
    @ApiOperation("创建商品")
    @PreAuthorize("hasAuthority('product:create')")
    public ApiResult<ProductVO> createProduct(@Valid @RequestBody ProductCreateDTO createDTO) {
        ProductVO product = productService.createProduct(createDTO);
        return ApiResult.success("商品创建成功", product);
    }
    
    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    @ApiOperation("更新商品")
    @PreAuthorize("hasAuthority('product:update')")
    public ApiResult<ProductVO> updateProduct(
            @PathVariable @ApiParam("商品ID") Long id,
            @Valid @RequestBody ProductUpdateDTO updateDTO) {
        ProductVO product = productService.updateProduct(id, updateDTO);
        return ApiResult.success("商品更新成功", product);
    }
    
    /**
     * 商品上架
     */
    @PostMapping("/{id}/publish")
    @ApiOperation("商品上架")
    @PreAuthorize("hasAuthority('product:publish')")
    public ApiResult<Void> publishProduct(@PathVariable @ApiParam("商品ID") Long id) {
        productService.publishProduct(id);
        return ApiResult.success("商品上架成功", null);
    }
    
    /**
     * 商品下架
     */
    @PostMapping("/{id}/unpublish")
    @ApiOperation("商品下架")
    @PreAuthorize("hasAuthority('product:unpublish')")
    public ApiResult<Void> unpublishProduct(@PathVariable @ApiParam("商品ID") Long id) {
        productService.unpublishProduct(id);
        return ApiResult.success("商品下架成功", null);
    }
    
    /**
     * 批量操作商品
     */
    @PostMapping("/batch")
    @ApiOperation("批量操作商品")
    @PreAuthorize("hasAuthority('product:batch')")
    public ApiResult<Void> batchOperateProducts(@Valid @RequestBody ProductBatchDTO batchDTO) {
        productService.batchOperateProducts(batchDTO);
        return ApiResult.success("批量操作成功", null);
    }
}
```

### 3.3 订单管理接口

```java
/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/v1/orders")
@Api(tags = "订单管理")
@Slf4j
@Validated
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 获取订单列表
     */
    @GetMapping
    @ApiOperation("获取订单列表")
    @PreAuthorize("hasAuthority('order:list')")
    public ApiResult<PageResult<OrderVO>> getOrderList(@Valid OrderQueryVO queryVO) {
        PageResult<OrderVO> result = orderService.getOrderList(queryVO);
        return ApiResult.success(result);
    }
    
    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取订单详情")
    @PreAuthorize("hasAuthority('order:detail')")
    public ApiResult<OrderDetailVO> getOrderDetail(
            @PathVariable @ApiParam("订单ID") Long id) {
        OrderDetailVO order = orderService.getOrderDetail(id);
        return ApiResult.success(order);
    }
    
    /**
     * 创建订单
     */
    @PostMapping
    @ApiOperation("创建订单")
    public ApiResult<OrderVO> createOrder(@Valid @RequestBody OrderCreateDTO createDTO) {
        OrderVO order = orderService.createOrder(createDTO);
        return ApiResult.success("订单创建成功", order);
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    @ApiOperation("取消订单")
    public ApiResult<Void> cancelOrder(
            @PathVariable @ApiParam("订单ID") Long id,
            @Valid @RequestBody OrderCancelDTO cancelDTO) {
        orderService.cancelOrder(id, cancelDTO.getReason());
        return ApiResult.success("订单取消成功", null);
    }
    
    /**
     * 确认收货
     */
    @PostMapping("/{id}/confirm")
    @ApiOperation("确认收货")
    public ApiResult<Void> confirmOrder(@PathVariable @ApiParam("订单ID") Long id) {
        orderService.confirmOrder(id);
        return ApiResult.success("确认收货成功", null);
    }
    
    /**
     * 订单发货
     */
    @PostMapping("/{id}/ship")
    @ApiOperation("订单发货")
    @PreAuthorize("hasAuthority('order:ship')")
    public ApiResult<Void> shipOrder(
            @PathVariable @ApiParam("订单ID") Long id,
            @Valid @RequestBody OrderShipDTO shipDTO) {
        orderService.shipOrder(id, shipDTO);
        return ApiResult.success("订单发货成功", null);
    }
}
```

## 4. 异常处理机制

### 4.1 全局异常处理器

```java
/**
 * 全局异常处理器
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * 业务异常处理
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResult<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return ApiResult.error(e.getCode(), e.getMessage());
    }
    
    /**
     * 参数验证异常处理
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResult<Void> handleValidationException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        StringBuilder errorMsg = new StringBuilder();
        
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            errorMsg.append(fieldError.getField())
                   .append(": ")
                   .append(fieldError.getDefaultMessage())
                   .append("; ");
        }
        
        log.warn("参数验证失败: {}", errorMsg.toString());
        return ApiResult.error(ErrorCode.PARAM_VALIDATION_ERROR.getCode(), 
                              errorMsg.toString());
    }
    
    /**
     * 请求参数异常处理
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResult<Void> handleConstraintViolationException(ConstraintViolationException e) {
        StringBuilder errorMsg = new StringBuilder();
        
        for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
            errorMsg.append(violation.getPropertyPath())
                   .append(": ")
                   .append(violation.getMessage())
                   .append("; ");
        }
        
        log.warn("请求参数异常: {}", errorMsg.toString());
        return ApiResult.error(ErrorCode.PARAM_ERROR.getCode(), errorMsg.toString());
    }
    
    /**
     * 权限不足异常处理
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ApiResult<Void> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限不足: {}", e.getMessage());
        return ApiResult.error(ErrorCode.ACCESS_DENIED.getCode(), "权限不足");
    }
    
    /**
     * 认证失败异常处理
     */
    @ExceptionHandler(AuthenticationException.class)
    public ApiResult<Void> handleAuthenticationException(AuthenticationException e) {
        log.warn("认证失败: {}", e.getMessage());
        return ApiResult.error(ErrorCode.UNAUTHORIZED.getCode(), "认证失败");
    }
    
    /**
     * 数据库异常处理
     */
    @ExceptionHandler(DataAccessException.class)
    public ApiResult<Void> handleDataAccessException(DataAccessException e) {
        log.error("数据库异常", e);
        return ApiResult.error(ErrorCode.DATABASE_ERROR.getCode(), "数据库操作失败");
    }
    
    /**
     * 系统异常处理
     */
    @ExceptionHandler(Exception.class)
    public ApiResult<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return ApiResult.error(ErrorCode.SYSTEM_ERROR.getCode(), "系统内部错误");
    }
}
```

### 4.2 自定义业务异常

```java
/**
 * 业务异常基类
 */
public class BusinessException extends RuntimeException {
    private Integer code;
    private String message;
    
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }
    
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
    
    public BusinessException(String message) {
        super(message);
        this.code = ErrorCode.BUSINESS_ERROR.getCode();
        this.message = message;
    }
    
    // getter方法
    public Integer getCode() {
        return code;
    }
    
    @Override
    public String getMessage() {
        return message;
    }
}
```

## 5. 接口文档生成

### 5.1 Swagger配置

```java
/**
 * Swagger配置类
 */
@Configuration
@EnableSwagger2
public class SwaggerConfig {
    
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.ecommerce.controller"))
                .paths(PathSelectors.any())
                .build()
                .securitySchemes(securitySchemes())
                .securityContexts(securityContexts());
    }
    
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("电商系统API文档")
                .description("电商系统后端接口文档")
                .version("1.0.0")
                .contact(new Contact("开发团队", "https://www.example.com", "dev@example.com"))
                .build();
    }
    
    private List<SecurityScheme> securitySchemes() {
        List<SecurityScheme> securitySchemes = new ArrayList<>();
        securitySchemes.add(new ApiKey("Authorization", "Authorization", "header"));
        return securitySchemes;
    }
    
    private List<SecurityContext> securityContexts() {
        List<SecurityContext> securityContexts = new ArrayList<>();
        securityContexts.add(SecurityContext.builder()
                .securityReferences(defaultAuth())
                .forPaths(PathSelectors.regex("^(?!.*auth).*$"))
                .build());
        return securityContexts;
    }
    
    private List<SecurityReference> defaultAuth() {
        AuthorizationScope authorizationScope = new AuthorizationScope("global", "accessEverything");
        AuthorizationScope[] authorizationScopes = new AuthorizationScope[1];
        authorizationScopes[0] = authorizationScope;
        List<SecurityReference> securityReferences = new ArrayList<>();
        securityReferences.add(new SecurityReference("Authorization", authorizationScopes));
        return securityReferences;
    }
}
```

### 5.2 接口文档注解使用

```java
/**
 * 用户VO示例
 */
@Data
@ApiModel("用户信息")
public class UserVO {
    @ApiModelProperty(value = "用户ID", example = "1")
    private Long id;
    
    @ApiModelProperty(value = "用户名", example = "admin")
    private String username;
    
    @ApiModelProperty(value = "邮箱", example = "admin@example.com")
    private String email;
    
    @ApiModelProperty(value = "昵称", example = "管理员")
    private String nickname;
    
    @ApiModelProperty(value = "用户类型", example = "1", notes = "1-普通用户，2-VIP用户")
    private Integer userType;
    
    @ApiModelProperty(value = "用户状态", example = "1", notes = "1-正常，2-禁用")
    private Integer status;
    
    @ApiModelProperty(value = "创建时间", example = "2024-01-01 12:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
```

## 6. 接口测试

### 6.1 单元测试

```java
/**
 * 用户控制器测试
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
@Rollback
class UserControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    @DisplayName("获取用户列表测试")
    void testGetUserList() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                .param("pageNum", "1")
                .param("pageSize", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andDo(print());
    }
    
    @Test
    @DisplayName("创建用户测试")
    void testCreateUser() throws Exception {
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUsername("testuser");
        createDTO.setEmail("test@example.com");
        createDTO.setPassword("123456");
        createDTO.setNickname("测试用户");
        
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andDo(print());
    }
    
    @Test
    @DisplayName("参数验证失败测试")
    void testValidationError() throws Exception {
        UserCreateDTO createDTO = new UserCreateDTO();
        // 不设置必填字段
        
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andDo(print());
    }
}
```

### 6.2 集成测试

```java
/**
 * 用户服务集成测试
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
class UserServiceIntegrationTest {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Test
    @DisplayName("用户完整流程测试")
    void testUserCompleteFlow() {
        // 1. 创建用户
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUsername("integrationtest");
        createDTO.setEmail("integration@test.com");
        createDTO.setPassword("123456");
        createDTO.setNickname("集成测试用户");
        
        UserVO createdUser = userService.createUser(createDTO);
        assertThat(createdUser).isNotNull();
        assertThat(createdUser.getUsername()).isEqualTo("integrationtest");
        
        // 2. 查询用户
        UserDetailVO userDetail = userService.getUserDetail(createdUser.getId());
        assertThat(userDetail).isNotNull();
        assertThat(userDetail.getEmail()).isEqualTo("integration@test.com");
        
        // 3. 更新用户
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setNickname("更新后的昵称");
        
        UserVO updatedUser = userService.updateUser(createdUser.getId(), updateDTO);
        assertThat(updatedUser.getNickname()).isEqualTo("更新后的昵称");
        
        // 4. 删除用户
        userService.deleteUser(createdUser.getId());
        
        // 5. 验证删除
        User deletedUser = userMapper.selectById(createdUser.getId());
        assertThat(deletedUser.getDeleted()).isEqualTo(1);
    }
}
```

## 7. 接口性能优化

### 7.1 缓存策略

```java
/**
 * 缓存配置
 */
@Configuration
@EnableCaching
public class CacheConfig {
    
    @Bean
    public CacheManager cacheManager() {
        RedisCacheManager.Builder builder = RedisCacheManager
                .RedisCacheManagerBuilder
                .fromConnectionFactory(redisConnectionFactory())
                .cacheDefaults(cacheConfiguration());
        
        return builder.build();
    }
    
    private RedisCacheConfiguration cacheConfiguration() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));
    }
}

/**
 * 服务层缓存使用
 */
@Service
public class ProductService {
    
    @Cacheable(value = "products", key = "#id")
    public ProductDetailVO getProductDetail(Long id) {
        // 查询商品详情
        return productMapper.selectDetailById(id);
    }
    
    @CacheEvict(value = "products", key = "#id")
    public void updateProduct(Long id, ProductUpdateDTO updateDTO) {
        // 更新商品信息
        productMapper.updateById(product);
    }
    
    @Cacheable(value = "product-list", key = "#queryVO.hashCode()")
    public PageResult<ProductVO> getProductList(ProductQueryVO queryVO) {
        // 查询商品列表
        return PageResult.of(productMapper.selectPage(page, queryWrapper));
    }
}
```

### 7.2 异步处理

```java
/**
 * 异步配置
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    
    @Bean("taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("async-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        return executor;
    }
}

/**
 * 异步服务
 */
@Service
public class AsyncService {
    
    @Async("taskExecutor")
    public CompletableFuture<Void> sendNotification(Long userId, String message) {
        // 发送通知逻辑
        log.info("发送通知给用户 {}: {}", userId, message);
        return CompletableFuture.completedFuture(null);
    }
    
    @Async("taskExecutor")
    public CompletableFuture<Void> updateProductViewCount(Long productId) {
        // 更新商品浏览次数
        productMapper.incrementViewCount(productId);
        return CompletableFuture.completedFuture(null);
    }
}
```

## 8. 接口安全

### 8.1 接口限流

```java
/**
 * 限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    /**
     * 限流key
     */
    String key() default "";
    
    /**
     * 时间窗口（秒）
     */
    int time() default 60;
    
    /**
     * 限制次数
     */
    int count() default 100;
    
    /**
     * 限流类型
     */
    LimitType limitType() default LimitType.DEFAULT;
}

/**
 * 限流切面
 */
@Aspect
@Component
public class RateLimitAspect {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint point, RateLimit rateLimit) throws Throwable {
        String key = getCombineKey(rateLimit, point);
        
        String luaScript = 
            "local key = KEYS[1]\n" +
            "local count = tonumber(ARGV[1])\n" +
            "local time = tonumber(ARGV[2])\n" +
            "local current = redis.call('get', key)\n" +
            "if current and tonumber(current) > count then\n" +
            "    return tonumber(current)\n" +
            "end\n" +
            "current = redis.call('incr', key)\n" +
            "if tonumber(current) == 1 then\n" +
            "    redis.call('expire', key, time)\n" +
            "end\n" +
            "return tonumber(current)";
        
        RedisScript<Number> redisScript = new DefaultRedisScript<>(luaScript, Number.class);
        Number count = redisTemplate.execute(redisScript, 
                Collections.singletonList(key), 
                rateLimit.count(), 
                rateLimit.time());
        
        if (count != null && count.intValue() <= rateLimit.count()) {
            return point.proceed();
        } else {
            throw new BusinessException("访问过于频繁，请稍后再试");
        }
    }
    
    private String getCombineKey(RateLimit rateLimit, ProceedingJoinPoint point) {
        StringBuilder stringBuilder = new StringBuilder(rateLimit.key());
        if (rateLimit.limitType() == LimitType.IP) {
            stringBuilder.append(getIpAddress());
        } else if (rateLimit.limitType() == LimitType.USER) {
            stringBuilder.append(getCurrentUserId());
        }
        return stringBuilder.toString();
    }
}
```

### 8.2 接口加密

```java
/**
 * 接口加密注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiEncrypt {
    /**
     * 是否加密响应
     */
    boolean encrypt() default true;
    
    /**
     * 是否解密请求
     */
    boolean decrypt() default true;
}

/**
 * 接口加密切面
 */
@Aspect
@Component
public class ApiEncryptAspect {
    
    @Autowired
    private EncryptService encryptService;
    
    @Around("@annotation(apiEncrypt)")
    public Object around(ProceedingJoinPoint point, ApiEncrypt apiEncrypt) throws Throwable {
        Object[] args = point.getArgs();
        
        // 解密请求参数
        if (apiEncrypt.decrypt()) {
            args = decryptArgs(args);
        }
        
        // 执行方法
        Object result = point.proceed(args);
        
        // 加密响应结果
        if (apiEncrypt.encrypt() && result instanceof ApiResult) {
            ApiResult<?> apiResult = (ApiResult<?>) result;
            if (apiResult.getData() != null) {
                String encryptedData = encryptService.encrypt(JSON.toJSONString(apiResult.getData()));
                apiResult.setData(encryptedData);
            }
        }
        
        return result;
    }
}
```

## 9. 总结

本文档详细介绍了电商系统API接口的设计和开发规范，包括：

1. **API设计规范**：RESTful设计原则、URL规范、状态码使用
2. **统一响应格式**：标准化的响应结构和分页格式
3. **控制器开发**：完整的CRUD操作和业务接口实现
4. **异常处理**：全局异常处理和自定义业务异常
5. **接口文档**：Swagger配置和注解使用
6. **接口测试**：单元测试和集成测试方法
7. **性能优化**：缓存策略和异步处理
8. **接口安全**：限流和加密机制

通过遵循这些规范和最佳实践，可以构建出高质量、高性能、安全可靠的API接口系统。