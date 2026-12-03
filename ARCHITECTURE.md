# enterprise-admin 项目架构文档

| 项目 | 内容 |
| --- | --- |
| 文档版本 | v1.0 |
| 编写日期 | 2026-12-03 |
| 技术栈 | Spring Boot 3.2.x / Spring Security / JWT / MyBatis-Plus 3.5.x / MySQL 8.0 / Knife4j 4.x / JDK 17 / Vue 3 / Vite 5 / Element Plus / Pinia / Axios / Node 20 |
| 部署环境 | Ubuntu 22.04 + 1Panel（OpenResty + MySQL + Java 运行环境） |
| 用途 | 后续所有代码生成、联调、部署的唯一架构依据 |

---

## 0. 口径说明（与 PRD 的差异）

本文档在以下三点上覆盖 PRD 的旧口径，后续代码以本文为准：

1. 统一返回成功码由 `0` 改为 **`200`**，字段名为 `code` / `message` / `data`。
2. 一期**不引入 Redis**。登录态校验使用 JWT + 数据库 `token_version` 字段；登录失败锁定通过查询登录日志实现。
3. 前端通过 Nginx 与后端同源部署（`/api` 反向代理），生产环境不依赖 CORS；开发环境使用 Vite 代理。

---

## 1. 整体架构说明

### 1.1 部署拓扑

```
┌──────────────────────────────────────────────────────────────┐
│                          浏览器                                │
│         Chrome / Edge，访问 https://admin.example.com          │
└───────────────────────────┬──────────────────────────────────┘
                            │ HTTPS 443
                            ▼
┌──────────────────────────────────────────────────────────────┐
│                OpenResty（1Panel 安装，Nginx 1.2x）             │
│  ├─ /             → 前端静态资源（dist 目录），history 路由回退   │
│  ├─ /assets/*     → 静态资源长缓存                              │
│  └─ /api/*        → 反向代理到 127.0.0.1:8080（保留 /api 前缀）  │
└───────────────┬──────────────────────────────┬───────────────┘
                │                              │
                ▼                              ▼
┌──────────────────────────────┐  ┌──────────────────────────────┐
│  Spring Boot 3.2 应用         │  │  MySQL 8.0                   │
│  127.0.0.1:8080               │──│  127.0.0.1:3306              │
│  context-path = /api          │  │  enterprise_admin            │
│  JWT 鉴权 / RBAC / 日志 AOP    │  │  utf8mb4 / +08:00            │
└──────────────────────────────┘  └──────────────────────────────┘
```

### 1.2 请求链路

**页面请求**

1. 浏览器请求 `https://admin.example.com/system/user`。
2. OpenResty 找不到对应静态文件，`try_files` 回退到 `index.html`。
3. 前端 Vue Router 接管路由，路由守卫检查本地 token。
4. 无 token → 跳转 `/login`；有 token → 调用 `/api/auth/user-info` 拉取用户、权限、菜单，注册动态路由后渲染页面。

**接口请求**

1. 前端 Axios 请求 `https://admin.example.com/api/users?pageNum=1&pageSize=10`。
2. OpenResty 将 `/api/*` 原样转发到 `http://127.0.0.1:8080`。
3. Spring Security 过滤器解析 `Authorization: Bearer <token>`，校验签名、有效期、用户状态和 `token_version`。
4. 加载用户权限标识，`@PreAuthorize` 校验接口权限。
5. Controller → Service → Mapper → MySQL，返回统一 JSON。
6. 写操作由 AOP 异步写入操作日志；登录相关操作写入登录日志。

### 1.3 部署单元与端口

| 组件 | 版本 | 监听地址 | 端口 | 说明 |
| --- | --- | --- | --- | --- |
| OpenResty | 1Panel 提供 | 0.0.0.0 | 80 / 443 | 唯一对外入口，80 强制跳 443 |
| 前端静态资源 | Vue3 构建产物 | — | — | 放在站点根目录，由 OpenResty 直接返回 |
| 后端应用 | JDK 17 + Spring Boot 3.2.x | 127.0.0.1 | 8080 | 只监听本机，禁止公网直连 |
| MySQL | 8.0 | 127.0.0.1 | 3306 | 只允许本机与应用账号访问 |
| Knife4j | 4.x | 127.0.0.1 | 8080 | 访问 `/api/doc.html`，生产环境关闭 |

### 1.4 服务器目录约定

```
/opt/enterprise-admin/
├── app.jar                 # 后端构建产物
├── .env                    # 环境变量（权限 600，禁止提交仓库）
├── logs/                   # 应用日志
└── backup/                 # 发布前备份（可选）

/www/sites/enterprise-admin/index/   # 1Panel 站点根目录，放前端 dist 内容
├── index.html
└── assets/
```

> 1Panel 实际站点路径以面板显示为准，常见为 `/opt/1panel/apps/openresty/openresty/www/sites/<站点名>/index`，部署时以面板路径为准。

### 1.5 环境变量

| 变量 | 示例 | 说明 |
| --- | --- | --- |
| `TZ` | `Asia/Shanghai` | 容器/进程时区 |
| `SERVER_PORT` | `8080` | 后端端口 |
| `DB_HOST` | `127.0.0.1` | 数据库地址 |
| `DB_PORT` | `3306` | 数据库端口 |
| `DB_NAME` | `enterprise_admin` | 数据库名 |
| `DB_USERNAME` | `ea_app` | 应用数据库账号 |
| `DB_PASSWORD` | 随机强密码 | 应用数据库密码 |
| `JWT_SECRET` | ≥ 32 位随机串 | JWT 签名密钥，禁止写死在代码和仓库 |
| `JWT_EXPIRE_SECONDS` | `28800` | token 有效期，默认 8 小时 |
| `CORS_ALLOWED_ORIGINS` | `https://admin.example.com` | 仅开发直连时需要 |

生产环境必须通过环境变量注入，配置文件中使用 `${DB_PASSWORD}` 形式引用。

### 1.6 OpenResty 站点配置

1Panel → 网站 → 反向代理/配置文件，核心内容如下：

```nginx
server {
    listen 80;
    server_name admin.example.com;
    return 301 https://$host$request_uri;
}

server {
    listen 443 ssl http2;
    server_name admin.example.com;

    ssl_certificate     /www/sites/enterprise-admin/ssl/fullchain.pem;
    ssl_certificate_key /www/sites/enterprise-admin/ssl/privkey.pem;

    root  /www/sites/enterprise-admin/index;
    index index.html;

    gzip on;
    gzip_min_length 1k;
    gzip_types text/plain text/css application/javascript application/json image/svg+xml;

    # 前端 history 路由回退
    location / {
        try_files $uri $uri/ /index.html;
    }

    # index.html 不缓存，避免发版后白屏
    location = /index.html {
        add_header Cache-Control "no-cache, no-store, must-revalidate";
    }

    # 带 hash 的静态资源长缓存
    location /assets/ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }

    # 后端接口：proxy_pass 不带 URI，保留 /api 前缀
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_connect_timeout 10s;
        proxy_read_timeout 60s;
        client_max_body_size 10m;
    }

    # 生产环境可关闭接口文档；需要时单独放开并加 IP 白名单
    location /api/doc.html {
        allow 10.0.0.0/8;
        deny all;
        proxy_pass http://127.0.0.1:8080;
    }
}
```

要点：

- 后端 `server.servlet.context-path=/api`，因此 Controller 不重复写 `/api`。
- `proxy_pass http://127.0.0.1:8080;` 末尾**不能加斜杠**，否则 `/api` 前缀会被去掉。
- 生产环境必须启用 HTTPS；证书用 1Panel 的 Let's Encrypt 申请与自动续期。
- 防火墙只放行 22（限制来源）、80、443；8080、3306 不对公网开放。

### 1.7 后端启动方式（systemd 示例）

```ini
# /etc/systemd/system/enterprise-admin.service
[Unit]
Description=enterprise-admin backend
After=network.target mysql.service

[Service]
Type=simple
User=www
WorkingDirectory=/opt/enterprise-admin
EnvironmentFile=/opt/enterprise-admin/.env
ExecStart=/usr/bin/java -Xms512m -Xmx1024m \
  -Duser.timezone=Asia/Shanghai \
  -Dfile.encoding=UTF-8 \
  -jar /opt/enterprise-admin/app.jar --spring.profiles.active=prod
SuccessExitStatus=143
Restart=always
RestartSec=5
StandardOutput=append:/opt/enterprise-admin/logs/stdout.log
StandardError=append:/opt/enterprise-admin/logs/stderr.log

[Install]
WantedBy=multi-user.target
```

也可使用 1Panel 的"Java 运行环境"托管，启动参数保持一致。JVM 参数按服务器内存调整，`-Xmx` 不超过物理内存的 60%。

### 1.8 MySQL 初始化

```sql
CREATE DATABASE enterprise_admin
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

CREATE USER 'ea_app'@'127.0.0.1' IDENTIFIED BY '<强密码>';
GRANT SELECT, INSERT, UPDATE, DELETE ON enterprise_admin.* TO 'ea_app'@'127.0.0.1';
FLUSH PRIVILEGES;
```

- 应用账号不授予 `DROP`、`ALTER` 权限；建表和变更由发布脚本用管理账号执行。
- 1Panel 设置每日自动备份，保留 30 天。
- JDBC 连接串固定时区与编码：

```
jdbc:mysql://127.0.0.1:3306/enterprise_admin?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true
```

---

## 2. 代码结构

### 2.1 后端 Maven 坐标与依赖

```xml
<groupId>com.enterprise</groupId>
<artifactId>enterprise-admin</artifactId>
<version>1.0.0</version>
<properties>
    <java.version>17</java.version>
    <spring-boot.version>3.2.12</spring-boot.version>
    <mybatis-plus.version>3.5.7</mybatis-plus.version>
    <knife4j.version>4.4.0</knife4j.version>
    <jjwt.version>0.12.5</jjwt.version>
</properties>
```

核心依赖：

| 依赖 | 用途 |
| --- | --- |
| `spring-boot-starter-web` | Web 容器与 MVC |
| `spring-boot-starter-security` | 认证与鉴权 |
| `spring-boot-starter-validation` | 参数校验 |
| `spring-boot-starter-aop` | 操作日志切面 |
| `mybatis-plus-spring-boot3-starter` | ORM（注意是 boot3 版本） |
| `mysql-connector-j` | MySQL 驱动（版本由 Boot 管理） |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` | JWT 生成与解析 |
| `knife4j-openapi3-jakarta-spring-boot-starter` | 接口文档 |
| `lombok` | 简化样板代码（仅编译期） |

### 2.2 后端包结构

根包：`com.enterprise.admin`

```
com.enterprise.admin
├── EnterpriseAdminApplication.java          # 启动类，@MapperScan("com.enterprise.admin.mapper")
├── common
│   ├── result
│   │   ├── Result.java                      # 统一返回体
│   │   ├── PageResult.java                  # 分页返回体
│   │   └── ResultCode.java                  # 状态码枚举
│   ├── exception
│   │   ├── BusinessException.java           # 业务异常
│   │   └── GlobalExceptionHandler.java      # 全局异常处理
│   ├── constant
│   │   ├── SecurityConstants.java           # TOKEN_PREFIX、CLAIM_KEY 等
│   │   └── CommonConstants.java             # 状态值、根节点 ID 等
│   ├── enums
│   │   ├── StatusEnum.java                  # 0 停用 / 1 启用
│   │   ├── MenuTypeEnum.java                # M 目录 / C 菜单 / B 按钮
│   │   └── OperationTypeEnum.java           # 新增/编辑/删除/启停/授权/重置密码
│   ├── annotation
│   │   └── OperationLog.java                # 操作日志注解
│   ├── aspect
│   │   └── OperationLogAspect.java          # 操作日志切面（异步落库）
│   └── util
│       ├── IpUtils.java                     # 获取真实 IP（X-Forwarded-For）
│       ├── ServletUtils.java                # 当前请求、响应工具
│       └── TreeUtils.java                   # 通用树构建
├── config
│   ├── SecurityConfig.java                  # 过滤链、白名单、密码编码器
│   ├── MybatisPlusConfig.java               # 分页插件、逻辑删除
│   ├── MyMetaObjectHandler.java             # create_time/update_time 等自动填充
│   ├── Knife4jConfig.java                   # OpenAPI 信息与 Bearer 认证
│   ├── WebMvcConfig.java                    # 静态资源、跨域（仅开发）
│   ├── JacksonConfig.java                   # Long 转 String、时间格式
│   └── AsyncConfig.java                     # 日志异步线程池
├── security
│   ├── JwtTokenProvider.java                # 生成/解析 token
│   ├── JwtAuthenticationFilter.java         # 每请求解析 token、加载用户
│   ├── LoginUser.java                       # 实现 UserDetails
│   ├── UserDetailsServiceImpl.java          # 登录时加载用户
│   ├── PermissionChecker.java               # Bean 名 perm，供 @PreAuthorize 使用
│   ├── RestAuthenticationEntryPoint.java    # 401 JSON 输出
│   └── RestAccessDeniedHandler.java         # 403 JSON 输出
├── controller
│   ├── AuthController.java                  # /auth/**
│   ├── SysUserController.java               # /users/**
│   ├── SysRoleController.java               # /roles/**
│   ├── SysMenuController.java               # /menus/**
│   ├── SysDeptController.java               # /depts/**
│   ├── OperationLogController.java          # /operation-logs/**
│   └── LoginLogController.java              # /login-logs/**
├── service
│   ├── AuthService.java
│   ├── SysUserService.java
│   ├── SysRoleService.java
│   ├── SysMenuService.java
│   ├── SysDeptService.java
│   ├── OperationLogService.java
│   ├── LoginLogService.java
│   └── impl
│       ├── AuthServiceImpl.java
│       ├── SysUserServiceImpl.java
│       ├── SysRoleServiceImpl.java
│       ├── SysMenuServiceImpl.java
│       ├── SysDeptServiceImpl.java
│       ├── OperationLogServiceImpl.java
│       └── LoginLogServiceImpl.java
├── mapper
│   ├── SysUserMapper.java
│   ├── SysRoleMapper.java
│   ├── SysMenuMapper.java
│   ├── SysDeptMapper.java
│   ├── SysUserRoleMapper.java
│   ├── SysRoleMenuMapper.java
│   ├── SysOperationLogMapper.java
│   └── SysLoginLogMapper.java
├── entity
│   ├── BaseEntity.java                      # id、createBy、createTime、updateBy、updateTime、deleted
│   ├── SysUser.java
│   ├── SysRole.java
│   ├── SysMenu.java
│   ├── SysDept.java
│   ├── SysUserRole.java
│   ├── SysRoleMenu.java
│   ├── SysOperationLog.java
│   └── SysLoginLog.java
└── dto
    ├── query
    │   ├── PageQuery.java                   # pageNum/pageSize 基类
    │   ├── UserQuery.java
    │   ├── RoleQuery.java
    │   ├── OperationLogQuery.java
    │   └── LoginLogQuery.java
    ├── request
    │   ├── LoginRequest.java
    │   ├── PasswordUpdateRequest.java
    │   ├── PasswordResetRequest.java
    │   ├── StatusRequest.java
    │   ├── UserCreateRequest.java
    │   ├── UserUpdateRequest.java
    │   ├── RoleSaveRequest.java
    │   ├── RoleMenuRequest.java
    │   ├── MenuSaveRequest.java
    │   └── DeptSaveRequest.java
    └── response
        ├── LoginVO.java
        ├── UserInfoVO.java
        ├── UserVO.java
        ├── RoleVO.java
        ├── MenuVO.java                     # 含 children，用于菜单树
        ├── DeptVO.java                     # 含 children
        ├── OperationLogVO.java
        └── LoginLogVO.java
```

**依赖方向（强制）**

```
controller → service → mapper → entity
                 ↘ dto
config / security / common 可被任意层引用，但 common 不得依赖业务包
```

- Controller 不直接调用 Mapper，不写业务逻辑。
- Service 之间允许调用，但不得反向调用 Controller。
- Entity 不出现在 Controller 出入参中，一律使用 DTO/VO。

### 2.3 后端资源结构

```
src/main/resources
├── application.yml                 # 公共配置
├── application-dev.yml             # 开发环境（本地数据库、文档开启）
├── application-prod.yml            # 生产环境（文档关闭、日志级别 INFO）
├── logback-spring.xml              # 日志滚动策略
├── mapper
│   └── SysMenuMapper.xml           # 仅复杂 SQL 使用 XML
└── db
    ├── schema.sql                  # 建表脚本
    └── data.sql                    # 初始化数据（超管、角色、菜单）
```

`application.yml` 关键片段：

```yaml
server:
  port: ${SERVER_PORT:8080}
  servlet:
    context-path: /api
  address: 127.0.0.1          # 生产只监听本机；开发可改为 0.0.0.0
  forward-headers-strategy: framework

spring:
  application:
    name: enterprise-admin
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://${DB_HOST:127.0.0.1}:${DB_PORT:3306}/${DB_NAME:enterprise_admin}?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:root}
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Shanghai
    default-property-inclusion: non_null

mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl   # 生产改为 NoLoggingImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

jwt:
  secret: ${JWT_SECRET}
  expire-seconds: ${JWT_EXPIRE_SECONDS:28800}

knife4j:
  enable: true
  production: false            # 生产环境设为 true，直接关闭文档

logging:
  config: classpath:logback-spring.xml
```

### 2.4 前端目录结构

工程名：`enterprise-admin-web`

```
enterprise-admin-web
├── index.html
├── package.json
├── vite.config.ts
├── tsconfig.json
├── .env.development
├── .env.production
└── src
    ├── main.ts                       # 创建应用、注册 Element Plus、路由、Pinia
    ├── App.vue
    ├── api
    │   ├── auth.ts                   # login / logout / getUserInfo / updatePassword
    │   ├── user.ts
    │   ├── role.ts
    │   ├── menu.ts
    │   ├── dept.ts
    │   └── log.ts
    ├── assets
    │   └── images/
    ├── components
    │   ├── SvgIcon.vue
    │   ├── PageContainer.vue         # 列表页统一骨架
    │   ├── TablePagination.vue       # 分页封装
    │   └── PermissionButton.vue      # 按权限渲染按钮
    ├── directives
    │   └── permission.ts             # v-permission
    ├── layout
    │   ├── index.vue
    │   └── components
    │       ├── Sidebar.vue
    │       ├── Navbar.vue
    │       └── AppMain.vue
    ├── router
    │   ├── index.ts                  # createRouter + 静态路由
    │   ├── routes.ts                 # 静态路由表
    │   └── guard.ts                  # 登录、权限、动态路由守卫
    ├── stores
    │   ├── user.ts                   # token、用户信息、权限、登录/登出
    │   ├── permission.ts             # 菜单、动态路由
    │   └── app.ts                    # 侧边栏折叠等 UI 状态
    ├── styles
    │   ├── index.scss
    │   └── variables.scss
    ├── types
    │   ├── api.d.ts                  # Result、PageResult
    │   ├── user.ts
    │   └── role.ts
    ├── utils
    │   ├── request.ts                # Axios 实例与拦截器
    │   ├── auth.ts                   # token 读写（localStorage）
    │   ├── validate.ts               # 手机号、密码等校验
    │   └── format.ts                 # 时间格式化
    └── views
        ├── login/index.vue
        ├── dashboard/index.vue
        ├── system
        │   ├── user
        │   │   ├── index.vue
        │   │   └── components/UserFormDrawer.vue
        │   ├── role
        │   │   ├── index.vue
        │   │   └── components/RoleMenuDrawer.vue
        │   ├── menu
        │   │   ├── index.vue
        │   │   └── components/MenuFormDialog.vue
        │   └── dept
        │       ├── index.vue
        │       └── components/DeptFormDialog.vue
        ├── log
        │   ├── operation/index.vue
        │   └── login/index.vue
        ├── profile/index.vue
        └── error
            ├── 403.vue
            └── 404.vue
```

**前端环境变量**

```
# .env.development
VITE_APP_TITLE=企业管理后台
VITE_API_BASE_URL=/api

# .env.production
VITE_APP_TITLE=企业管理后台
VITE_API_BASE_URL=/api
```

**Vite 开发代理**

```ts
// vite.config.ts
export default defineConfig({
  plugins: [vue()],
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true,
      },
    },
  },
})
```

开发时前端只请求 `/api`，由 Vite 代理到后端，浏览器不产生跨域，后端无需配置 CORS。

---

## 3. 接口规范

### 3.1 基础约定

| 项 | 约定 |
| --- | --- |
| 基础路径 | `https://admin.example.com/api`，后端 `context-path=/api` |
| 数据格式 | 请求、响应统一 `application/json; charset=UTF-8` |
| 认证头 | `Authorization: Bearer <token>` |
| 路径风格 | RESTful，资源用**复数名词**，多单词用 kebab-case，如 `/operation-logs` |
| 查询参数 | camelCase，如 `pageNum`、`deptId`、`includeChildDept` |
| 时间格式 | `yyyy-MM-dd HH:mm:ss`，时区 `Asia/Shanghai` |
| 主键传输 | 后端 Long 序列化为字符串，前端按 string 处理 |
| 空值 | 无数据的字段可省略；`data` 无内容时返回 `null` |
| 幂等 | 查询天然幂等；新增不要求幂等；状态切换用 PATCH |
| 安全 | 所有非白名单接口必须登录；写接口必须校验权限标识 |

### 3.2 统一返回结构

字段固定为三个：`code`、`message`、`data`。

```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

- `code = 200` 表示业务成功，HTTP 状态码同时为 200。
- `message` 必须为可直接展示给用户的中文；成功固定为 `success`。
- 失败时 `data` 为 `null`。
- 分页数据放在 `data` 内，不改变外层结构。

**Java 实现**

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), "success", null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), "success", data);
    }

    public static <T> Result<T> fail(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
```

### 3.3 分页规范

**请求参数**

| 参数 | 类型 | 必填 | 默认 | 说明 |
| --- | --- | --- | --- | --- |
| `pageNum` | int | 否 | 1 | 从 1 开始 |
| `pageSize` | int | 否 | 10 | 最大 100，超出按 100 处理 |

**响应结构**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [],
    "total": 0,
    "pageNum": 1,
    "pageSize": 10
  }
}
```

**Java 实现**

```java
@Data
public class PageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    public long getPageNum() { return pageNum == null || pageNum < 1 ? 1 : pageNum; }
    public long getPageSize() {
        if (pageSize == null || pageSize < 1) return 10;
        return Math.min(pageSize, 100);
    }
}

@Data
@AllArgsConstructor
public class PageResult<T> {
    private List<T> list;
    private Long total;
    private Long pageNum;
    private Long pageSize;

    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}
```

### 3.4 RESTful 路径约定

| 操作 | 方法 | 路径示例 | 返回 data |
| --- | --- | --- | --- |
| 分页查询 | GET | `/users?pageNum=1&pageSize=10&username=zhang` | 分页对象 |
| 查询详情 | GET | `/users/{id}` | 详情对象 |
| 新增 | POST | `/users` | 新记录 ID（字符串） |
| 全量更新 | PUT | `/users/{id}` | `null` |
| 状态切换 | PATCH | `/users/{id}/status` | `null` |
| 删除 | DELETE | `/users/{id}` | `null` |
| 获取树 | GET | `/menus/tree`、`/depts/tree` | 树形数组 |
| 分配关联 | PUT | `/roles/{id}/menus` | `null` |

约束：

- 不使用动词路径，如 `/getUserList`、`/deleteUser`。
- 状态切换统一 `PATCH .../status`，body 为 `{ "status": 1 }`。
- 批量操作一期不做；如后续增加，路径为 `DELETE /users` + body `{ "ids": [] }`，需单独评审。
- 查询条件超过 8 个时，仍用 GET + 查询参数，不改成 POST。

### 3.5 鉴权与权限

**JWT 结构**

| Claim | 说明 |
| --- | --- |
| `sub` | 用户 ID |
| `username` | 用户名（便于排查） |
| `ver` | 用户当前 `token_version` |
| `iat` / `exp` | 签发、过期时间 |

**token 失效机制（无 Redis）**

1. `sys_user` 表增加 `token_version INT NOT NULL DEFAULT 0`。
2. 登录时把当前 `token_version` 写入 token。
3. 每次请求过滤器按用户 ID 查库，校验：用户存在、`status = 1`、token 的 `ver` 等于库中值。
4. 退出登录、修改密码、重置密码、停用用户时，`token_version + 1`，该用户所有端会话立即失效。
5. 角色/菜单权限调整不升版本：权限每次请求实时查询，下一次请求即生效，无需重新登录。

**接口权限写法**

```java
@PreAuthorize("@perm.has('system:user:list')")
@GetMapping
public Result<PageResult<UserVO>> page(UserQuery query) { ... }
```

```java
@Component("perm")
public class PermissionChecker {
    public boolean has(String permission) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser loginUser)) return false;
        return loginUser.isSuperAdmin()
            || loginUser.getPermissions().contains(permission);
    }
}
```

- 超级管理员在加载权限时直接标记 `superAdmin = true`，`PermissionChecker` 短路放行。
- 白名单接口：`/auth/login`、`/auth/captcha`、`/doc.html`、`/webjars/**`、`/v3/api-docs/**`、`/favicon.ico`。
- 401 由 `RestAuthenticationEntryPoint` 输出，403 由 `RestAccessDeniedHandler` 输出，二者均返回统一 JSON。

**登录失败锁定（无 Redis）**

- 每次登录失败写一条登录日志。
- 登录前查询：同一用户名 + IP 在最近 10 分钟内的失败次数 ≥ 5，则拒绝登录，提示"尝试次数过多，请 10 分钟后再试"。
- 登录成功后不删除历史失败记录，仅按时间窗口判断。

### 3.6 参数校验

- 所有入参 DTO 使用 `jakarta.validation` 注解：`@NotBlank`、`@NotNull`、`@Size`、`@Pattern`、`@Email`。
- Controller 方法参数加 `@Valid` 或 `@Validated`。
- 校验失败由 `GlobalExceptionHandler` 统一捕获 `MethodArgumentNotValidException`，返回 HTTP 400 + `code=400`，`message` 取第一条字段错误信息。
- 不在 Controller 中手写 if 判空；业务规则校验放 Service，抛 `BusinessException`。

### 3.7 Knife4j 约定

- 每个 Controller 加 `@Tag(name = "用户管理")`。
- 每个接口加 `@Operation(summary = "分页查询用户")`。
- 出入参使用 `@Schema(description = "...")` 标注字段含义。
- 全局安全方案为 `Bearer`，在 `Knife4jConfig` 中注册 `SecurityScheme`，便于在线调试。
- 文档地址：开发 `http://127.0.0.1:8080/api/doc.html`；生产默认关闭（`knife4j.production=true`）。

### 3.8 示例

**登录**

```http
POST /api/auth/login
Content-Type: application/json

{ "username": "admin", "password": "Admin123" }
```

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 28800,
    "user": {
      "id": "1",
      "username": "admin",
      "nickname": "超级管理员",
      "deptName": "总部",
      "roles": ["SUPER_ADMIN"]
    }
  }
}
```

**分页查询**

```http
GET /api/users?pageNum=1&pageSize=10&username=zhang&status=1
Authorization: Bearer <token>
```

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": "2",
        "username": "zhangsan",
        "nickname": "张三",
        "deptId": "3",
        "deptName": "人事部",
        "mobile": "138****1234",
        "status": 1,
        "lastLoginTime": "2026-12-03 09:12:30",
        "createTime": "2026-11-20 10:00:00"
      }
    ],
    "total": 1,
    "pageNum": 1,
    "pageSize": 10
  }
}
```

**失败响应**

```json
{
  "code": 403,
  "message": "无操作权限",
  "data": null
}
```

### 3.9 前端请求封装基线

```ts
// src/utils/request.ts
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,   // /api
  timeout: 15000,
})

service.interceptors.request.use((config) => {
  const token = getToken()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) return res.data
    if (res.code === 401) {
      userStore.reset()
      router.replace('/login')
    } else {
      ElMessage.error(res.message || '请求失败')
    }
    return Promise.reject(new Error(res.message))
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      userStore.reset()
      router.replace('/login')
      ElMessage.warning('登录已过期，请重新登录')
    } else if (status === 403) {
      ElMessage.error('无操作权限')
    } else if (status >= 500) {
      ElMessage.error('系统繁忙，请稍后重试')
    } else {
      ElMessage.error(error.message || '网络异常')
    }
    return Promise.reject(error)
  },
)
```

- 所有接口必须通过 `request.ts` 调用，禁止在组件中直接使用 `axios`。
- API 函数统一返回业务 `data`，类型在 `src/types` 中定义。
- 文件上传一期不做，如后续需要单独封装 multipart 请求。

---

## 4. 命名与注释规范

### 4.1 Java 命名

| 对象 | 规则 | 示例 |
| --- | --- | --- |
| 包 | 全小写 | `com.enterprise.admin.controller` |
| 类/接口 | 大驼峰 | `SysUserController`、`JwtTokenProvider` |
| 方法/变量 | 小驼峰 | `pageUsers`、`tokenVersion` |
| 常量 | 全大写 + 下划线 | `TOKEN_PREFIX`、`ROOT_DEPT_ID` |
| 布尔字段 | `is` / `has` / `enabled` 前缀 | `enabled`、`builtIn` |
| Entity | `Sys` + 业务名 | `SysUser` |
| DTO | 按用途加后缀 | `UserQuery`、`UserCreateRequest`、`UserVO` |
| Mapper | `SysXxxMapper` | `SysUserMapper` |
| Service | 接口 `SysXxxService`，实现 `SysXxxServiceImpl` | `SysRoleServiceImpl` |
| 枚举 | `XxxEnum`，枚举值全大写 | `MenuTypeEnum.DIRECTORY` |

### 4.2 数据库命名

| 对象 | 规则 | 示例 |
| --- | --- | --- |
| 表 | 小写下划线，业务表前缀 `sys_` | `sys_user`、`sys_operation_log` |
| 字段 | 小写下划线 | `dept_id`、`create_time` |
| 主键 | 统一 `id`，BIGINT 自增 | `id` |
| 布尔/状态 | `status`、`deleted`、`built_in` | `status TINYINT` |
| 唯一索引 | `uk_字段` | `uk_username` |
| 普通索引 | `idx_字段` | `idx_dept_id` |
| 外键 | 不建物理外键，应用层保证 | — |
| 字符集 | 表级 `utf8mb4`，排序 `utf8mb4_0900_ai_ci` | — |

### 4.3 前端命名

| 对象 | 规则 | 示例 |
| --- | --- | --- |
| 组件文件 | 大驼峰 | `UserFormDrawer.vue` |
| 页面目录 | 小写 | `views/system/user/index.vue` |
| 组合式函数 | `use` 前缀 | `useUserStore`、`useTable` |
| Store | `useXxxStore` | `usePermissionStore` |
| API 函数 | 动词 + 资源 | `getUserPage`、`createUser`、`updateUserStatus` |
| 变量/方法 | 小驼峰 | `pageNum`、`loadUserList` |
| 常量 | 全大写 + 下划线 | `PAGE_SIZE_OPTIONS` |
| 类型/接口 | 大驼峰 | `UserVO`、`PageResult<T>` |
| CSS 类 | 小写中划线，页面内加前缀 | `user-page`、`user-form` |
| 事件 | 小写中划线 | `@update-success`、`@page-change` |

### 4.4 注释规范

**Java**

- 类、接口、公共方法必须有 Javadoc，写清"做什么、参数、返回值、异常"，用中文。
- 复杂业务分支加行内注释说明原因，不复述代码。
- Controller 接口必须有 `@Operation`，出入参字段有 `@Schema`。
- 禁止无意义注释（如 `// 设置名称` 紧跟在 `setName()` 上方）。
- 禁止提交大段注释掉的代码；临时逻辑用 `// TODO(姓名): 说明` 标记，并在上线前清理。
- 文件头不强制写作者和日期，避免多人协作冲突；由 Git 记录变更。

示例：

```java
/**
 * 分页查询用户列表。
 *
 * @param query 查询条件，包含分页参数与筛选条件
 * @return 用户分页数据（手机号按权限脱敏）
 */
public PageResult<UserVO> pageUsers(UserQuery query) { ... }
```

**前端**

- 页面组件顶部用一行注释说明页面用途。
- 复杂计算、权限判断、动态路由转换必须加注释。
- 模板中适当使用 `<!-- 权限分配抽屉 -->` 标注区块。
- 不保留调试用的 `console.log`；不提交注释掉的代码。

**Git 提交**

格式：`type(scope): 描述`，type 取 `feat`、`fix`、`refactor`、`docs`、`style`、`test`、`chore`。

示例：`feat(user): 新增用户停用接口`、`fix(auth): 修复 token 过期未跳转登录页`。

---

## 5. 异常码约定

### 5.1 码表

| code | HTTP 状态 | message | 触发场景 |
| --- | --- | --- | --- |
| 200 | 200 | success | 业务成功 |
| 400 | 400 | 请求参数错误 | 参数绑定失败、校验不通过 |
| 401 | 401 | 未登录或登录已过期 | 无 token、token 非法/过期、用户被停用、token 版本不匹配 |
| 403 | 403 | 无操作权限 | 已登录但缺少接口权限 |
| 404 | 404 | 请求的资源不存在 | 路径不存在、按 ID 查不到数据 |
| 405 | 405 | 请求方式不支持 | GET/POST 用错 |
| 409 | 409 | 数据冲突 | 用户名、角色编码、菜单权限标识重复 |
| 1000 | 200 | 业务处理失败 | 通用业务异常，message 给出具体原因 |
| 1001 | 200 | 账号或密码错误 | 登录失败，统一话术不暴露账号是否存在 |
| 1002 | 200 | 账号已停用 | 停用用户尝试登录 |
| 1003 | 200 | 尝试次数过多，请 10 分钟后再试 | 连续失败 5 次 |
| 1004 | 200 | 旧密码错误 | 个人中心修改密码 |
| 1005 | 200 | 存在关联数据，无法操作 | 删除有用户的角色、有子级的菜单等 |
| 500 | 500 | 系统繁忙，请稍后重试 | 未捕获异常 |

约定：

- `code` 在 1000~1999 为业务错误，HTTP 状态保持 200，前端按 `message` 提示。
- 401 / 403 / 500 必须同时体现在 HTTP 状态码上，便于网关、监控和浏览器标准处理。
- 不允许自定义与上表冲突的码；新增业务码先在 `ResultCode` 枚举登记。
- `message` 不返回堆栈、SQL、类名等内部信息；排查用日志中的 `traceId`。

**Java 枚举骨架**

```java
@Getter
@AllArgsConstructor
public enum ResultCode {
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无操作权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),
    CONFLICT(409, "数据冲突"),
    BUSINESS_ERROR(1000, "业务处理失败"),
    LOGIN_FAILED(1001, "账号或密码错误"),
    ACCOUNT_DISABLED(1002, "账号已停用"),
    LOGIN_LOCKED(1003, "尝试次数过多，请 10 分钟后再试"),
    OLD_PASSWORD_ERROR(1004, "旧密码错误"),
    RELATED_DATA_EXISTS(1005, "存在关联数据，无法操作"),
    SYSTEM_ERROR(500, "系统繁忙，请稍后重试");

    private final Integer code;
    private final String message;
}
```

### 5.2 后端统一处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException e) {
        return ResponseEntity.ok(Result.fail(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
            .findFirst().map(FieldError::getDefaultMessage).orElse("请求参数错误");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Result.fail(ResultCode.BAD_REQUEST.getCode(), msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        log.error("系统异常 traceId={}", MDC.get("traceId"), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Result.fail(ResultCode.SYSTEM_ERROR));
    }
}
```

- 业务异常不打印 error 堆栈，记录 warn 即可。
- 系统异常必须打印完整堆栈并带 `traceId`，响应中不暴露细节。
- 401 / 403 由 Security 的 EntryPoint 与 AccessDeniedHandler 输出，不经过全局异常处理器。

### 5.3 前端处理

| 场景 | 处理 |
| --- | --- |
| `code = 200` | 返回 `data`，业务代码直接使用 |
| `code = 1000~1999` | `ElMessage.error(message)`，不跳转 |
| `code = 401` 或 HTTP 401 | 清 token、清用户 store、跳 `/login` |
| `code = 403` 或 HTTP 403 | 提示"无操作权限"，停留在当前页 |
| HTTP 404 | 提示"请求的资源不存在" |
| HTTP 500 | 提示"系统繁忙，请稍后重试" |
| 网络超时/断网 | 提示"网络异常，请检查网络连接" |

- 不在页面组件里写错误提示，统一在 `request.ts` 处理。
- 特殊业务需要自定义提示时，捕获后覆盖提示，但不得吞掉 401 跳转逻辑。

---

## 6. 关键实现约定（代码生成必读）

### 6.1 登录流程

1. `AuthController.login` 接收 `LoginRequest`，调用 `AuthService.login`。
2. 按用户名查 `sys_user`；不存在与密码错误统一返回 `1001`。
3. 检查 `status`，停用返回 `1002`。
4. 统计近 10 分钟同用户名 + IP 的失败登录日志，≥ 5 返回 `1003`。
5. `BCryptPasswordEncoder.matches` 校验密码。
6. 生成 JWT（含 `sub`、`username`、`ver`），写成功登录日志，更新 `last_login_time`、`last_login_ip`。
7. 返回 `LoginVO`：token、expiresIn、用户基础信息、角色编码。
8. 失败时写失败登录日志（原因写具体，但响应话术统一）。

### 6.2 用户信息与菜单

- `GET /auth/user-info` 返回：用户信息、角色列表、权限标识数组、菜单树。
- 超管权限数组返回 `["*:*:*"]`；`PermissionChecker` 同时以 `superAdmin` 标记为准。
- 菜单树只包含启用状态的目录和菜单，按钮不返回给侧边栏，但权限标识参与前端按钮控制。
- 前端根据菜单树生成动态路由，组件路径约定为 `system/user/index`，映射到 `src/views/system/user/index.vue`。

### 6.3 操作日志

- 注解：`@OperationLog(module = "用户管理", type = OperationType.CREATE)`。
- 切面拦截标注方法，成功后异步落库；失败也记录，`status = 0` 并写 `error_msg`。
- 记录字段：模块、类型、操作人、部门、请求方式、URL、参数（脱敏）、IP、UA、状态、耗时、异常。
- 脱敏字段名固定包含：`password`、`oldPassword`、`newPassword`、`token`，值替换为 `******`。
- 日志写入走独立线程池，禁止因日志失败影响主流程。

### 6.4 MyBatis-Plus 使用约定

- 单表 CRUD 用 `BaseMapper` / `IService`，不写 XML。
- 多表关联、复杂筛选用 XML，SQL 必须参数化，禁止 `${}` 拼接（排序字段用白名单校验）。
- 逻辑删除统一由全局配置处理，业务代码不手写 `deleted = 0`。
- 分页统一用 `Page<T>` + `PaginationInnerInterceptor(DbType.MYSQL)`。
- 自动填充 `create_time`、`update_time`、`create_by`、`update_by`，由 `MyMetaObjectHandler` 从 SecurityContext 取值。
- 禁止在 Entity 上写业务方法；禁止 Controller 直接返回 Entity。

### 6.5 事务

- 写操作 Service 方法加 `@Transactional(rollbackFor = Exception.class)`。
- 事务只包数据库操作，不发消息、不打远程请求（本期无远程调用）。
- 角色授权、用户角色绑定等多表写入必须在同一事务内。

### 6.6 安全基线

- 密码 bcrypt（cost 10），任何接口和日志不得输出明文或密文。
- JWT 密钥只从环境变量读取，代码中不得出现默认生产密钥。
- 后端必须校验权限，不能只靠前端隐藏按钮。
- 按 ID 操作前先查数据是否存在；删除、停用等操作校验内置数据和当前登录人限制。
- 生产关闭 Knife4j，关闭 SQL 日志，`logging.level.root=INFO`。
- 生产只开放 80/443，后端和数据库只监听 127.0.0.1。
- 接口返回不得包含堆栈、SQL、服务器路径。

---

## 7. 代码生成约束清单

后续生成代码必须满足：

1. 包名、目录、类名严格按第 2 章，不新增未定义的顶层包。
2. 所有接口返回 `Result<T>`，分页返回 `Result<PageResult<T>>`，成功 `code=200`。
3. Controller 只做参数接收、`@Valid` 校验、调用 Service、包装返回；单个方法不超过 15 行。
4. Service 接口 + 实现分离；实现类加 `@Service`、`@RequiredArgsConstructor`；写方法加事务。
5. Mapper 继承 `BaseMapper<T>`；复杂 SQL 放 `resources/mapper`，禁止字符串拼接 SQL。
6. Entity 继承 `BaseEntity`，加 `@TableName`；字段与表一一对应，不额外加展示字段。
7. 入参用 DTO 并加校验注解；出参用 VO；禁止 Entity 透传。
8. 所有时间字段使用 `LocalDateTime`，JSON 统一 `yyyy-MM-dd HH:mm:ss`。
9. 所有 Long 主键 JSON 序列化为字符串。
10. 统一异常：业务错误抛 `BusinessException`，禁止返回 `Result.fail` 后继续执行。
11. 新增权限接口必须加 `@PreAuthorize("@perm.has('...')")`，权限标识与菜单初始化数据一致。
12. 写操作必须加 `@OperationLog`，模块名与类型使用约定枚举值。
13. 前端接口统一走 `utils/request.ts`；页面使用 Element Plus；按钮使用 `v-permission`。
14. 前端路由与菜单数据由后端下发，不在前端硬编码业务菜单。
15. 不引入技术栈之外的中间件（Redis、MQ、ES 等）；确需引入先更新本文档。
16. 注释使用中文，公共方法必须有 Javadoc，接口必须有 Knife4j 注解。
17. 不提交密钥、密码、数据库连接串明文；统一走环境变量。
18. 代码格式：Java 4 空格缩进，前端 2 空格缩进，行宽不超过 120。

---

## 8. 上线自检清单

- [ ] 前端 `npm run build` 产物已替换站点根目录，`index.html` 不缓存。
- [ ] 后端 `application-prod.yml` 生效，Knife4j 已关闭，SQL 日志已关闭。
- [ ] 环境变量齐全，`JWT_SECRET` 为随机强密码，`.env` 权限 600。
- [ ] 后端仅监听 127.0.0.1:8080，8080/3306 未对公网开放。
- [ ] HTTPS 证书有效，HTTP 自动跳转 HTTPS。
- [ ] 数据库账号仅有增删改查权限，已配置每日备份。
- [ ] 登录、退出、401、403、500 响应均为统一 JSON 结构。
- [ ] 停用用户后，其旧 token 立即失效。
- [ ] 操作日志、登录日志可正常写入和查询。
- [ ] 前端刷新任意子路由不出现 404。
