# Java 项目代码开发规范

> 本文档定义了 Shop-Demo 电商项目的 Java 代码开发规范，所有开发人员必须严格遵守。

---

## 一、命名规范

### 1.1 包命名
- **规则**: 全部小写，使用点分隔符
- **格式**: `com.shop.模块名.层级`
- **示例**:
  ```java
  com.shop.user.controller
  com.shop.user.service
  com.shop.user.mapper
  com.shop.common.utils
  ```

### 1.2 类命名
- **规则**: 大驼峰命名法（PascalCase）
- **实体类**: 使用名词，如 `User`, `Product`, `Order`
- **Controller**: 以 `Controller` 结尾，如 `UserController`
- **Service接口**: 以 `Service` 结尾，如 `UserService`
- **Service实现**: 以 `ServiceImpl` 结尾，如 `UserServiceImpl`
- **Mapper**: 以 `Mapper` 结尾，如 `UserMapper`
- **DTO**: 以 `DTO` 结尾，如 `UserDTO`, `LoginDTO`
- **VO**: 以 `VO` 结尾，如 `UserVO`, `ProductVO`
- **工具类**: 以 `Utils` 或 `Helper` 结尾，如 `DateUtils`, `StringHelper`

### 1.3 方法命名
- **规则**: 小驼峰命名法（camelCase）
- **查询方法**: `get`, `find`, `query`, `list`
  ```java
  getUserById(Long id)
  findUserByPhone(String phone)
  listAllProducts()
  queryOrdersByStatus(Integer status)
  ```
- **新增方法**: `add`, `create`, `save`, `insert`
  ```java
  addUser(User user)
  createOrder(OrderDTO orderDTO)
  saveProduct(Product product)
  ```
- **修改方法**: `update`, `modify`, `edit`
  ```java
  updateUser(User user)
  modifyPassword(Long userId, String newPassword)
  ```
- **删除方法**: `delete`, `remove`
  ```java
  deleteUser(Long id)
  removeProduct(Long productId)
  ```
- **布尔方法**: `is`, `has`, `can`, `should`
  ```java
  isAdmin(Long userId)
  hasPermission(Long userId, String permission)
  canDelete(Long orderId)
  ```

### 1.4 变量命名
- **规则**: 小驼峰命名法
- **常量**: 全大写，下划线分隔
  ```java
  public static final String DEFAULT_PASSWORD = "123456";
  public static final Integer MAX_PAGE_SIZE = 100;
  ```
- **局部变量**: 见名知意，避免单字母（除循环变量）
  ```java
  String userName;
  List<Product> productList;
  Integer totalCount;
  ```

---

## 二、代码结构规范

### 2.1 Controller 层规范

```java
package com.shop.user.controller;

import com.shop.common.result.Result;
import com.shop.user.dto.LoginDTO;
import com.shop.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<String> login(@Validated @RequestBody LoginDTO loginDTO) {
        String token = userService.login(loginDTO);
        return Result.success(token);
    }

    /**
     * 获取用户信息
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @ApiOperation("获取用户信息")
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }
}
```

**Controller 层要点**:
1. 只负责接收请求和返回响应
2. 不包含业务逻辑
3. 使用 `@Validated` 进行参数校验
4. 统一返回 `Result` 对象
5. 添加 Swagger 注解
6. 使用 `@RequiredArgsConstructor` 进行依赖注入

### 2.2 Service 层规范

**接口定义**:
```java
package com.shop.user.service;

import com.shop.user.dto.LoginDTO;
import com.shop.user.vo.UserVO;

/**
 * 用户服务接口
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
public interface UserService {

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return JWT Token
     */
    String login(LoginDTO loginDTO);

    /**
     * 根据ID获取用户信息
     *
     * @param id 用户ID
     * @return 用户信息
     */
    UserVO getUserById(Long id);

    /**
     * 注册用户
     *
     * @param registerDTO 注册信息
     * @return 是否成功
     */
    Boolean register(RegisterDTO registerDTO);
}
```

**实现类**:
```java
package com.shop.user.service.impl;

import com.shop.common.exception.BusinessException;
import com.shop.user.entity.User;
import com.shop.user.mapper.UserMapper;
import com.shop.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现类
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public String login(LoginDTO loginDTO) {
        // 1. 参数校验
        if (loginDTO == null) {
            throw new BusinessException("登录信息不能为空");
        }

        // 2. 查询用户
        User user = userMapper.selectByPhone(loginDTO.getPhone());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 3. 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 4. 生成Token
        String token = JwtUtils.generateToken(user.getId());

        // 5. 缓存用户信息
        redisTemplate.opsForValue().set("user:" + user.getId(), user, 2, TimeUnit.HOURS);

        log.info("用户登录成功, userId: {}", user.getId());
        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean register(RegisterDTO registerDTO) {
        // 业务逻辑实现
        return true;
    }
}
```

**Service 层要点**:
1. 包含核心业务逻辑
2. 使用 `@Slf4j` 记录日志
3. 重要操作添加 `@Transactional` 事务
4. 异常使用自定义业务异常
5. 关键步骤添加注释

### 2.3 Mapper 层规范

```java
package com.shop.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户信息
     */
    User selectByPhone(@Param("phone") String phone);

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户信息
     */
    User selectByEmail(@Param("email") String email);
}
```

**Mapper 层要点**:
1. 继承 `BaseMapper<T>` 获得基础CRUD方法
2. 自定义方法使用 `@Param` 注解
3. 复杂SQL写在XML文件中

### 2.4 实体类规范

```java
package com.shop.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Data
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 头像
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 状态: 0-禁用 1-正常
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除: 0-未删除 1-已删除
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
```

**实体类要点**:
1. 使用 `@Data` 自动生成getter/setter
2. 实现 `Serializable` 接口
3. 使用 `@TableName` 指定表名
4. 使用 `@TableId` 指定主键策略
5. 使用 `@TableField` 指定字段映射
6. 使用 `@TableLogic` 实现逻辑删除
7. 每个字段添加注释说明

### 2.5 DTO 规范

```java
package com.shop.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 登录DTO
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Data
@ApiModel("登录请求对象")
public class LoginDTO {

    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号", required = true, example = "13800138000")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码", required = true, example = "123456")
    @NotBlank(message = "密码不能为空")
    private String password;
}
```

**DTO 要点**:
1. 用于接收前端请求参数
2. 使用 `@Validated` 注解进行参数校验
3. 添加 Swagger 注解
4. 不包含业务逻辑

### 2.6 VO 规范

```java
package com.shop.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户VO
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Data
@ApiModel("用户信息")
public class UserVO {

    @ApiModelProperty("用户ID")
    private Long id;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    // 注意: 不返回密码等敏感信息
}
```

**VO 要点**:
1. 用于返回给前端的数据
2. 不包含敏感信息（如密码）
3. 可以组合多个实体的数据
4. 添加 Swagger 注解

---

## 三、统一响应格式

### 3.1 Result 类

```java
package com.shop.common.result;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一响应结果
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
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

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        return result;
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
```

---

## 四、异常处理规范

### 4.1 自定义业务异常

```java
package com.shop.common.exception;

import lombok.Getter;

/**
 * 业务异常
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Getter
public class BusinessException extends RuntimeException {

    private Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
```

### 4.2 全局异常处理器

```java
package com.shop.common.handler;

import com.shop.common.exception.BusinessException;
import com.shop.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.error("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        log.error("参数校验异常: {}", message);
        return Result.error(400, message);
    }

    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统异常，请联系管理员");
    }
}
```

---

## 五、日志规范

### 5.1 日志级别
- **ERROR**: 错误信息，需要立即处���
- **WARN**: 警告信息，可能存在问题
- **INFO**: 重要业务流程信息
- **DEBUG**: 调试信息（生产环境关闭）

### 5.2 日志使用示例

```java
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Override
    public String login(LoginDTO loginDTO) {
        log.info("用户登录, phone: {}", loginDTO.getPhone());

        try {
            // 业务逻辑
            String token = generateToken();
            log.info("用户登录成功, phone: {}, token: {}", loginDTO.getPhone(), token);
            return token;
        } catch (Exception e) {
            log.error("用户登录失败, phone: {}", loginDTO.getPhone(), e);
            throw new BusinessException("登录失败");
        }
    }
}
```

**日志要点**:
1. 使用 `@Slf4j` 注解
2. 关键业务节点记录日志
3. 异常必须记录完整堆栈
4. 不记录敏感信息（密码、身份证等）

---

## 六、注释规范

### 6.1 类注释
```java
/**
 * 用户服务实现类
 * 负责用户相关的业务逻辑处理
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
```

### 6.2 方法注释
```java
/**
 * 用户登录
 * 验证用户名密码，生成JWT Token
 *
 * @param loginDTO 登录信息
 * @return JWT Token
 * @throws BusinessException 用户不存在或密码错误
 */
```

### 6.3 字段注释
```java
/**
 * 用户ID
 */
private Long id;

/**
 * 用户状态: 0-禁用 1-正常
 */
private Integer status;
```

---

## 七、代码质量要求

### 7.1 代码复杂度
- 单个方法不超过50行
- 单个类不超过500行
- 方法参数不超过5个
- 嵌套层级不超过3层

### 7.2 代码优化
- 避免重复代码，提取公共方法
- 合理使用设计模式
- ���免过度设计
- 及时重构代码

### 7.3 性能要求
- 避免N+1查询
- 合理使用缓存
- 大数据量使用分页
- 避免在循环中查询数据库

---

## 八、Git 提交规范

### 8.1 提交格式
```
<type>(<scope>): <subject>

<body>

<footer>
```

### 8.2 Type 类型
- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具相关

### 8.3 示例
```
feat(user): 添加用户登录功能

- 实现用户名密码登录
- 集成JWT认证
- 添加登录日志

Closes #123
```

---

## 九、代码审查清单

开发完成后，���自查以下内容：

- [ ] 代码符合命名规范
- [ ] 添加了必要的注释
- [ ] 参数进行了校验
- [ ] 异常进行了处理
- [ ] 添加了日志记录
- [ ] 敏感信息已加密
- [ ] 数据库操作添加了事务
- [ ] 接口添加了Swagger文档
- [ ] 代码已格式化
- [ ] 没有遗留TODO或FIXME

---

**文档版本**: v1.0
**创建日期**: 2026-01-15
**最后更新**: 2026-01-15

**重要提示**: 本规范是强制性的，所有代码必须严格遵守！
