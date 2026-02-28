# PIM系统一期实施计划

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 构建PIM系统基础框架，包含用户权限、多语言多币种、基础产品管理功能

**Architecture:** 采用经典分层架构，Spring Boot 3.4 + MyBatis-Plus + MySQL 8.0，多模块Maven项目

**Tech Stack:** Spring Boot 3.4, MyBatis-Plus 3.5, MySQL 8.0, Redis 7, Sa-Token 1.39, Vue 3.5, Element Plus 2

---

## 前置条件

- JDK 21+
- Maven 3.9+
- MySQL 8.0+
- Redis 7+
- Node.js 20+
- pnpm 9+

---

## 阶段一：项目初始化

### Task 1: 创建父POM

**Files:**
- Create: `pim-server/pom.xml`

**Step 1: 创建项目根目录和父POM**

```bash
mkdir -p pim-server
```

**Step 2: 编写父POM文件**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.0</version>
    </parent>

    <groupId>com.pim</groupId>
    <artifactId>pim-server</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>
    <name>PIM Server</name>
    <description>Product Information Management System</description>

    <modules>
        <module>pim-common</module>
        <module>pim-system</module>
        <module>pim-i18n</module>
        <module>pim-product</module>
        <module>pim-admin</module>
    </modules>

    <properties>
        <java.version>21</java.version>
        <mybatis-plus.version>3.5.9</mybatis-plus.version>
        <sa-token.version>1.39.0</sa-token.version>
        <knife4j.version>4.5.0</knife4j.version>
        <hutool.version>6.0.0-M18</hutool.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.pim</groupId>
                <artifactId>pim-common</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.pim</groupId>
                <artifactId>pim-system</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.pim</groupId>
                <artifactId>pim-i18n</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.pim</groupId>
                <artifactId>pim-product</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.baomidou</groupId>
                <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
                <version>${mybatis-plus.version}</version>
            </dependency>
            <dependency>
                <groupId>cn.dev33</groupId>
                <artifactId>sa-token-spring-boot3-starter</artifactId>
                <version>${sa-token.version}</version>
            </dependency>
            <dependency>
                <groupId>com.github.xiaoymin</groupId>
                <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
                <version>${knife4j.version}</version>
            </dependency>
            <dependency>
                <groupId>cn.hutool</groupId>
                <artifactId>hutool-all</artifactId>
                <version>${hutool.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

**Step 3: 验证POM结构**

Run: `cd pim-server && mvn validate`
Expected: BUILD SUCCESS

**Step 4: Commit**

```bash
git add pim-server/pom.xml
git commit -m "feat: 创建Maven父POM"
```

---

### Task 2: 创建pim-common模块

**Files:**
- Create: `pim-server/pim-common/pom.xml`
- Create: `pim-server/pim-common/src/main/java/com/pim/common/PimCommonApplication.java` (占位)

**Step 1: 创建模块目录**

```bash
mkdir -p pim-server/pim-common/src/main/java/com/pim/common
mkdir -p pim-server/pim-common/src/main/resources
```

**Step 2: 编写模块POM**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.pim</groupId>
        <artifactId>pim-server</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>pim-common</artifactId>
    <name>PIM Common</name>
    <description>公共模块</description>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

**Step 3: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-common`
Expected: BUILD SUCCESS

**Step 4: Commit**

```bash
git add pim-server/pim-common
git commit -m "feat: 创建pim-common模块"
```

---

### Task 3: 创建统一响应类

**Files:**
- Create: `pim-server/pim-common/src/main/java/com/pim/common/result/Result.java`

**Step 1: 编写Result类**

```java
package com.pim.common.result;

import lombok.Data;
import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer code;
    private String message;
    private T data;
    private String traceId;

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(0);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(String message) {
        return error(500, message);
    }
}
```

**Step 2: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-common`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add pim-server/pim-common/src/main/java/com/pim/common/result/Result.java
git commit -m "feat: 添加统一响应类Result"
```

---

### Task 4: 创建分页响应类

**Files:**
- Create: `pim-server/pim-common/src/main/java/com/pim/common/result/PageResult.java`

**Step 1: 编写PageResult类**

```java
package com.pim.common.result;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<T> list;
    private Long total;
    private Integer pageNum;
    private Integer pageSize;

    public static <T> PageResult<T> of(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setList(list);
        result.setTotal(total);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }
}
```

**Step 2: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-common`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add pim-server/pim-common/src/main/java/com/pim/common/result/PageResult.java
git commit -m "feat: 添加分页响应类PageResult"
```

---

### Task 5: 创建业务异常类

**Files:**
- Create: `pim-server/pim-common/src/main/java/com/pim/common/exception/BizException.java`

**Step 1: 编写BizException类**

```java
package com.pim.common.exception;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {
    private final Integer code;

    public BizException(String message) {
        super(message);
        this.code = 500;
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }
}
```

**Step 2: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-common`
Expected: BUILD SUCCESS (会报错缺少ErrorCode，下一步创建)

**Step 3: Commit**

```bash
git add pim-server/pim-common/src/main/java/com/pim/common/exception/BizException.java
git commit -m "feat: 添加业务异常类BizException"
```

---

### Task 6: 创建错误码枚举

**Files:**
- Create: `pim-server/pim-common/src/main/java/com/pim/common/exception/ErrorCode.java`

**Step 1: 编写ErrorCode枚举**

```java
package com.pim.common.exception;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(0, "成功"),
    SYSTEM_ERROR(500, "系统错误"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    DATA_EXISTS(1001, "数据已存在"),
    DATA_NOT_EXISTS(1002, "数据不存在"),
    USER_NOT_EXISTS(2001, "用户不存在"),
    PASSWORD_ERROR(2002, "密码错误"),
    USER_DISABLED(2003, "用户已禁用"),
    TOKEN_EXPIRED(3001, "Token已过期"),
    TOKEN_INVALID(3002, "Token无效");

    private final Integer code;
    private final String message;
}
```

**Step 2: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-common`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add pim-server/pim-common/src/main/java/com/pim/common/exception/ErrorCode.java
git commit -m "feat: 添加错误码枚举ErrorCode"
```

---

### Task 7: 创建全局异常处理器

**Files:**
- Create: `pim-server/pim-common/src/main/java/com/pim/common/exception/GlobalExceptionHandler.java`

**Step 1: 编写GlobalExceptionHandler类**

```java
package com.pim.common.exception;

import com.pim.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldError() != null
            ? e.getBindingResult().getFieldError().getDefaultMessage()
            : "参数校验失败";
        return Result.error(ErrorCode.PARAM_ERROR.getCode(), message);
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldError() != null
            ? e.getBindingResult().getFieldError().getDefaultMessage()
            : "参数绑定失败";
        return Result.error(ErrorCode.PARAM_ERROR.getCode(), message);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(ErrorCode.SYSTEM_ERROR);
    }
}
```

**Step 2: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-common`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add pim-server/pim-common/src/main/java/com/pim/common/exception/GlobalExceptionHandler.java
git commit -m "feat: 添加全局异常处理器"
```

---

### Task 8: 创建pim-admin启动模块

**Files:**
- Create: `pim-server/pim-admin/pom.xml`
- Create: `pim-server/pim-admin/src/main/java/com/pim/PimApplication.java`
- Create: `pim-server/pim-admin/src/main/resources/application.yml`

**Step 1: 创建模块目录**

```bash
mkdir -p pim-server/pim-admin/src/main/java/com/pim
mkdir -p pim-server/pim-admin/src/main/resources
mkdir -p pim-server/pim-admin/src/main/resources/mapper
```

**Step 2: 编写模块POM**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.pim</groupId>
        <artifactId>pim-server</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>pim-admin</artifactId>
    <name>PIM Admin</name>
    <description>管理后台启动模块</description>

    <dependencies>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-system</artifactId>
        </dependency>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-i18n</artifactId>
        </dependency>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-product</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.github.xiaoymin</groupId>
            <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

**Step 3: 编写启动类**

```java
package com.pim;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.pim.*.mapper")
public class PimApplication {
    public static void main(String[] args) {
        SpringApplication.run(PimApplication.class, args);
    }
}
```

**Step 4: 编写配置文件**

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  application:
    name: pim-server
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/pim?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root
  data:
    redis:
      host: localhost
      port: 6379
      database: 0
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Shanghai

mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.pim.*.entity
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

sa-token:
  token-name: Authorization
  timeout: 86400
  is-concurrent: true
  is-share: true
  token-style: uuid

logging:
  level:
    com.pim: debug
```

**Step 5: Commit**

```bash
git add pim-server/pim-admin
git commit -m "feat: 创建pim-admin启动模块"
```

---

### Task 9: 创建pim-system模块骨架

**Files:**
- Create: `pim-server/pim-system/pom.xml`
- Create: `pim-server/pim-system/src/main/java/com/pim/system/entity/.gitkeep`
- Create: `pim-server/pim-system/src/main/java/com/pim/system/mapper/.gitkeep`
- Create: `pim-server/pim-system/src/main/java/com/pim/system/service/.gitkeep`
- Create: `pim-server/pim-system/src/main/java/com/pim/system/controller/.gitkeep`

**Step 1: 创建模块目录和POM**

```bash
mkdir -p pim-server/pim-system/src/main/java/com/pim/system/{entity,mapper,service,controller}
mkdir -p pim-server/pim-system/src/main/resources/mapper
```

**Step 2: 编写模块POM**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.pim</groupId>
        <artifactId>pim-server</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>pim-system</artifactId>
    <name>PIM System</name>
    <description>系统管理模块</description>

    <dependencies>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

**Step 3: 创建占位文件**

```bash
touch pim-server/pim-system/src/main/java/com/pim/system/entity/.gitkeep
touch pim-server/pim-system/src/main/java/com/pim/system/mapper/.gitkeep
touch pim-server/pim-system/src/main/java/com/pim/system/service/.gitkeep
touch pim-server/pim-system/src/main/java/com/pim/system/controller/.gitkeep
```

**Step 4: Commit**

```bash
git add pim-server/pim-system
git commit -m "feat: 创建pim-system模块骨架"
```

---

### Task 10: 创建pim-i18n模块骨架

**Files:**
- Create: `pim-server/pim-i18n/pom.xml`
- Create: 对应目录结构

**Step 1: 创建模块目录**

```bash
mkdir -p pim-server/pim-i18n/src/main/java/com/pim/i18n/{entity,mapper,service,controller}
mkdir -p pim-server/pim-i18n/src/main/resources/mapper
```

**Step 2: 编写模块POM**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.pim</groupId>
        <artifactId>pim-server</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>pim-i18n</artifactId>
    <name>PIM I18N</name>
    <description>国际化模块</description>

    <dependencies>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

**Step 3: Commit**

```bash
git add pim-server/pim-i18n
git commit -m "feat: 创建pim-i18n模块骨架"
```

---

### Task 11: 创建pim-product模块骨架

**Files:**
- Create: `pim-server/pim-product/pom.xml`
- Create: 对应目录结构

**Step 1: 创建模块目录**

```bash
mkdir -p pim-server/pim-product/src/main/java/com/pim/product/{entity,mapper,service,controller,dto,vo}
mkdir -p pim-server/pim-product/src/main/resources/mapper
```

**Step 2: 编写模块POM**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.pim</groupId>
        <artifactId>pim-server</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>pim-product</artifactId>
    <name>PIM Product</name>
    <description>产品管理模块</description>

    <dependencies>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.pim</groupId>
            <artifactId>pim-i18n</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

**Step 3: Commit**

```bash
git add pim-server/pim-product
git commit -m "feat: 创建pim-product模块骨架"
```

---

### Task 12: 验证项目编译

**Step 1: 编译整个项目**

Run: `cd pim-server && mvn clean compile`
Expected: BUILD SUCCESS

**Step 2: 打包验证**

Run: `cd pim-server && mvn clean package -DskipTests`
Expected: BUILD SUCCESS

**Step 3: Commit (如果有变更)**

```bash
git add -A
git commit -m "chore: 验证项目编译通过"
```

---

## 阶段二：数据库初始化

### Task 13: 创建数据库初始化脚本

**Files:**
- Create: `pim-server/sql/01_schema.sql`
- Create: `pim-server/sql/02_system.sql`
- Create: `pim-server/sql/03_i18n.sql`
- Create: `pim-server/sql/04_product_basic.sql`

**Step 1: 创建目录**

```bash
mkdir -p pim-server/sql
```

**Step 2: 创建数据库Schema脚本**

```sql
-- 01_schema.sql
CREATE DATABASE IF NOT EXISTS pim DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pim;
```

**Step 3: 创建系统模块表脚本**

```sql
-- 02_system.sql

-- 用户表
CREATE TABLE pim_user (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    username        VARCHAR(50) NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,
    real_name       VARCHAR(50),
    email           VARCHAR(100),
    phone           VARCHAR(20),
    avatar          VARCHAR(255),
    status          TINYINT DEFAULT 1,
    dept_id         BIGINT,
    last_login_at   DATETIME,
    last_login_ip   VARCHAR(50),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 部门表
CREATE TABLE pim_dept (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id       BIGINT DEFAULT 0,
    name            VARCHAR(50) NOT NULL,
    full_path       VARCHAR(255),
    leader_id       BIGINT,
    sort            INT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 角色表
CREATE TABLE pim_role (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    data_scope      TINYINT DEFAULT 1,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(500),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE pim_user_role (
    user_id         BIGINT NOT NULL,
    role_id         BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 菜单表
CREATE TABLE pim_menu (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id       BIGINT DEFAULT 0,
    type            TINYINT,
    name            VARCHAR(50) NOT NULL,
    code            VARCHAR(100),
    path            VARCHAR(200),
    component       VARCHAR(200),
    icon            VARCHAR(50),
    sort            INT DEFAULT 0,
    visible         TINYINT DEFAULT 1,
    status          TINYINT DEFAULT 1,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 角色菜单关联表
CREATE TABLE pim_role_menu (
    role_id         BIGINT NOT NULL,
    menu_id         BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 数据字典类型表
CREATE TABLE pim_dict_type (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(500),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典类型表';

-- 数据字典数据表
CREATE TABLE pim_dict_data (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_code       VARCHAR(50) NOT NULL,
    label           VARCHAR(100) NOT NULL,
    value           VARCHAR(100) NOT NULL,
    sort            INT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(500),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT DEFAULT 0,
    UNIQUE KEY uk_type_value (type_code, value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典数据表';
```

**Step 4: 创建国际化模块表脚本**

```sql
-- 03_i18n.sql

-- 语言表
CREATE TABLE pim_language (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(10) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    native_name     VARCHAR(50),
    icon            VARCHAR(255),
    is_default      TINYINT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    sort            INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='语言表';

-- 币种表
CREATE TABLE pim_currency (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(10) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    symbol          VARCHAR(10),
    exchange_rate   DECIMAL(18,6),
    is_base         TINYINT DEFAULT 0,
    status          TINYINT DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='币种表';

-- 区域表
CREATE TABLE pim_region (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    code            VARCHAR(20) NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    currency_id     BIGINT,
    status          TINYINT DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区域表';
```

**Step 5: 创建基础产品表脚本**

```sql
-- 04_product_basic.sql

-- 产品主表
CREATE TABLE pim_product (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku             VARCHAR(100) NOT NULL UNIQUE,
    type            VARCHAR(20) NOT NULL DEFAULT 'SIMPLE',
    parent_id       BIGINT DEFAULT NULL,
    status          VARCHAR(20) DEFAULT 'DRAFT',
    attributes      JSON,
    attributes_i18n JSON,
    created_by      BIGINT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by      BIGINT,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    published_at    DATETIME,
    deleted         TINYINT DEFAULT 0,
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品主表';

-- 产品库存表
CREATE TABLE pim_product_inventory (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id      BIGINT NOT NULL UNIQUE,
    qty             DECIMAL(12,2) DEFAULT 0,
    qty_reserved    DECIMAL(12,2) DEFAULT 0,
    is_in_stock     TINYINT DEFAULT 1,
    low_stock_threshold INT DEFAULT 10,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品库存表';
```

**Step 6: Commit**

```bash
git add pim-server/sql
git commit -m "feat: 添加数据库初始化脚本"
```

---

## 阶段三：用户认证模块

### Task 14: 创建用户实体类

**Files:**
- Create: `pim-server/pim-system/src/main/java/com/pim/system/entity/PimUser.java`

**Step 1: 编写PimUser实体**

```java
package com.pim.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("pim_user")
public class PimUser {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String realName;

    private String email;

    private String phone;

    private String avatar;

    private Integer status;

    private Long deptId;

    private LocalDateTime lastLoginAt;

    private String lastLoginIp;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
```

**Step 2: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-system -am`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add pim-server/pim-system/src/main/java/com/pim/system/entity/PimUser.java
git commit -m "feat: 添加用户实体类PimUser"
```

---

### Task 15: 创建用户Mapper

**Files:**
- Create: `pim-server/pim-system/src/main/java/com/pim/system/mapper/UserMapper.java`

**Step 1: 编写UserMapper**

```java
package com.pim.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pim.system.entity.PimUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<PimUser> {
}
```

**Step 2: Commit**

```bash
git add pim-server/pim-system/src/main/java/com/pim/system/mapper/UserMapper.java
git commit -m "feat: 添加UserMapper"
```

---

### Task 16: 创建登录DTO

**Files:**
- Create: `pim-server/pim-system/src/main/java/com/pim/system/dto/LoginDTO.java`

**Step 1: 创建dto目录并编写LoginDTO**

```bash
mkdir -p pim-server/pim-system/src/main/java/com/pim/system/dto
```

```java
package com.pim.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
```

**Step 2: Commit**

```bash
git add pim-server/pim-system/src/main/java/com/pim/system/dto/LoginDTO.java
git commit -m "feat: 添加登录DTO"
```

---

### Task 17: 创建登录VO

**Files:**
- Create: `pim-server/pim-system/src/main/java/com/pim/system/vo/LoginVO.java`
- Create: `pim-server/pim-system/src/main/java/com/pim/system/vo/UserInfoVO.java`

**Step 1: 创建vo目录**

```bash
mkdir -p pim-server/pim-system/src/main/java/com/pim/system/vo
```

**Step 2: 编写LoginVO**

```java
package com.pim.system.vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private UserInfoVO userInfo;
}
```

**Step 3: 编写UserInfoVO**

```java
package com.pim.system.vo;

import lombok.Data;

@Data
public class UserInfoVO {
    private Long id;
    private String username;
    private String realName;
    private String avatar;
    private Long deptId;
}
```

**Step 4: Commit**

```bash
git add pim-server/pim-system/src/main/java/com/pim/system/vo
git commit -m "feat: 添加登录相关VO"
```

---

### Task 18: 创建认证Service

**Files:**
- Create: `pim-server/pim-system/src/main/java/com/pim/system/service/AuthService.java`
- Create: `pim-server/pim-system/src/main/java/com/pim/system/service/impl/AuthServiceImpl.java`

**Step 1: 编写AuthService接口**

```java
package com.pim.system.service;

import com.pim.system.dto.LoginDTO;
import com.pim.system.vo.LoginVO;
import com.pim.system.vo.UserInfoVO;

public interface AuthService {
    LoginVO login(LoginDTO dto);

    void logout();

    UserInfoVO getCurrentUser();
}
```

**Step 2: 编写AuthServiceImpl实现类**

```bash
mkdir -p pim-server/pim-system/src/main/java/com/pim/system/service/impl
```

```java
package com.pim.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pim.common.exception.BizException;
import com.pim.common.exception.ErrorCode;
import com.pim.system.dto.LoginDTO;
import com.pim.system.entity.PimUser;
import com.pim.system.mapper.UserMapper;
import com.pim.system.service.AuthService;
import com.pim.system.vo.LoginVO;
import com.pim.system.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 查询用户
        PimUser user = userMapper.selectOne(
            new LambdaQueryWrapper<PimUser>()
                .eq(PimUser::getUsername, dto.getUsername())
        );

        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_EXISTS);
        }

        // 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }

        // 检查状态
        if (user.getStatus() != 1) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }

        // 登录
        StpUtil.login(user.getId());

        // 返回
        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());

        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setDeptId(user.getDeptId());
        vo.setUserInfo(userInfo);

        return vo;
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public UserInfoVO getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        PimUser user = userMapper.selectById(userId);

        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_EXISTS);
        }

        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setDeptId(user.getDeptId());

        return vo;
    }
}
```

**Step 3: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-system -am`
Expected: BUILD SUCCESS

**Step 4: Commit**

```bash
git add pim-server/pim-system/src/main/java/com/pim/system/service
git commit -m "feat: 添加认证Service"
```

---

### Task 19: 创建认证Controller

**Files:**
- Create: `pim-server/pim-system/src/main/java/com/pim/system/controller/AuthController.java`

**Step 1: 编写AuthController**

```java
package com.pim.system.controller;

import com.pim.common.result.Result;
import com.pim.system.dto.LoginDTO;
import com.pim.system.service.AuthService;
import com.pim.system.vo.LoginVO;
import com.pim.system.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Validated LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/userinfo")
    public Result<UserInfoVO> getUserInfo() {
        return Result.success(authService.getCurrentUser());
    }
}
```

**Step 2: 验证编译**

Run: `cd pim-server && mvn compile -pl pim-system -am`
Expected: BUILD SUCCESS

**Step 3: Commit**

```bash
git add pim-server/pim-system/src/main/java/com/pim/system/controller/AuthController.java
git commit -m "feat: 添加认证Controller"
```

---

## 计划说明

本计划为PIM系统一期的实施计划，由于篇幅限制，以上内容涵盖了：

1. **项目初始化** (Task 1-12)
   - Maven多模块项目创建
   - 公共模块基础类
   - 各业务模块骨架

2. **数据库初始化** (Task 13)
   - SQL脚本创建

3. **用户认证模块** (Task 14-19)
   - 用户实体、Mapper
   - 登录/登出功能

后续任务将按照相同模式继续：
- 部门管理
- 角色管理
- 菜单管理
- 数据字典
- 国际化模块
- 基础产品管理
- 前端框架搭建

---

## 修订记录

| 版本 | 日期 | 修订内容 |
|------|------|----------|
| 1.0 | 2026-02-28 | 初版 |
