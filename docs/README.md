# FruitStore（伟雄鲜果园）项目简介

FruitStore 是一个面向水果门店的管理系统项目，包含 Java 管理后台和 Android 客户端。目前可从后台的用户、角色、菜单和日志管理功能了解项目结构。商品、库存、销售订单等门店业务尚未实现，Android 端也还没有接入后台。

## 目录与开发进度

| 目录 | 用途 | 当前状态 |
| --- | --- | --- |
| [server](../server/) | 管理后台 | 秋河管理系统提供权限管理、系统监控、定时任务和代码生成接口 |
| [android](../android/) | Android 客户端 | 已有 Compose 登录和首页界面，登录状态由客户端模拟 |
| `web/` | 独立 Web 前端预留目录 | 前端独立开发，通过 HTTP 接口访问后台 |
| `deploy/` | 部署文件预留目录 | 暂无部署脚本 |

## 后台代码从哪里看

后台使用 Maven 管理模块，基于 Spring Boot、Spring Security、JWT、Redis、MyBatis-Plus、Druid 和 MySQL。版本及模块清单见 [server/pom.xml](../server/pom.xml)。

| 模块 | 主要职责 |
| --- | --- |
| [qiuhe-admin](../server/qiuhe-admin/) | [应用启动入口](../server/qiuhe-admin/src/main/java/com/qiuhe/QiuHeApplication.java)、REST 控制器和接口文档配置 |
| [qiuhe-framework](../server/qiuhe-framework/) | 身份认证、权限校验、数据源和 Web 配置 |
| [qiuhe-system](../server/qiuhe-system/) | 用户、角色、部门、字典等系统功能的服务和数据访问 |
| [qiuhe-common](../server/qiuhe-common/) | 公共模型、通用工具和异常处理 |
| [qiuhe-quartz](../server/qiuhe-quartz/) | 定时任务配置、执行和日志 |
| [qiuhe-generator](../server/qiuhe-generator/) | 根据数据库表结构生成代码 |

以查询用户列表为例，可以沿下面的顺序阅读一次完整请求。

1. 客户端向 `GET /system/user/list` 发送带有登录令牌和查询条件的请求。
2. [SysUserController](../server/qiuhe-admin/src/main/java/com/qiuhe/web/controller/system/SysUserController.java)处理分页，调用用户服务。
3. [SysUserServiceImpl](../server/qiuhe-system/src/main/java/com/qiuhe/system/service/impl/SysUserServiceImpl.java)通过 `selectUserList` 调用 Mapper。
4. [SysUserMapper.xml](../server/qiuhe-system/src/main/resources/mapper/system/SysUserMapper.xml)定义查询 SQL，结果经服务和控制器以 JSON 格式返回客户端。

### 后端测试与持久层约定

在仓库根目录执行 `mvn -f server/pom.xml test`。测试使用 JUnit 和 H2 的 MySQL 模式，加载实际的 Mapper XML，并编译单表、树表和主子表的生成代码。无需启动本地 MySQL 或 Redis。

- 新生成的列表接口传入 MP 的 `IPage`，导出和树形列表不分页。已有后台接口继续使用 PageHelper 的 `startPage()`。同一查询只使用一种分页方式。
- 通过 MP 写入继承 `BaseEntity` 的对象时，创建和更新操作分别填充用户名及时间。无登录身份时使用 `system`。原有手写 XML 仍需自行维护审计列。
- 主表包含映射为 `Integer` 或 `Long` 的 `version` 字段时，生成器启用乐观锁。新增时初始化为 0，修改时须回传读取的版本号。并发更新失败时重新查询后再提交。
- MP 拦截无条件的 UPDATE 和 DELETE。现有日志清理功能使用 TRUNCATE，不受该插件限制。

## 本地启动后台

准备 JDK 17 或更高版本、Maven、MySQL 和 Redis。以下命令只构建后台入口及其依赖，均从仓库根目录执行。

### 1. 初始化开发数据库

**两个脚本都包含 `DROP TABLE IF EXISTS`，会删除同名表及其数据。请只在新建的空开发库中执行。** 以下示例使用 `fruit_store_dev` 作为本地库名。

在仓库根目录启动 MySQL 客户端，将 `dev_user` 换成本地有建库权限的用户名。

```powershell
mysql -u dev_user -p --default-character-set=utf8mb4
```

在 MySQL 客户端中逐行执行。若建库提示数据库已存在，请另选一个新库名再继续。

```sql
CREATE DATABASE fruit_store_dev CHARACTER SET utf8mb4;
USE fruit_store_dev;
SOURCE server/sql/qiuhe_20261117.sql
SOURCE server/sql/quartz.sql
SHOW TABLES;
```

[系统脚本](../server/sql/qiuhe_20261117.sql)创建用户、权限、日志和代码生成等表，[调度脚本](../server/sql/quartz.sql)创建 Quartz 使用的表。导入后可检查 `sys_user`、`sys_role` 和 `QRTZ_TRIGGERS` 是否存在。

### 2. 配置并启动

- [application.yml](../server/qiuhe-admin/src/main/resources/application.yml) 保存公共配置，包括 Druid 和 Redis 连接池参数。未指定环境时默认使用 `dev`。
- 本地使用 [application-dev.yml](../server/qiuhe-admin/src/main/resources/application-dev.yml)。在 IDEA 运行配置或启动服务的终端设置 `DB_USERNAME`、`DB_PASSWORD` 和独立的开发用 `TOKEN_SECRET`。默认连接 `localhost:3306/fruit_store_dev` 和 `localhost:6379`，可用 `DB_URL`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD` 覆盖。默认 HTTP 端口为 `8080`。请勿提交真实凭据。
- 如需访问本机 Druid 控制台，请设置 `DRUID_PASSWORD`，否则密码由 Spring 随机生成。`DRUID_USERNAME` 默认是 `admin`。
- 生产部署使用 [application-prod.yml](../server/qiuhe-admin/src/main/resources/application-prod.yml)。设置 `SPRING_PROFILES_ACTIVE=prod`，并提供 `DB_URL`（完整 JDBC 地址）、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`REDIS_PASSWORD` 和 `TOKEN_SECRET`。生产环境关闭 Swagger、OpenAPI 文档和 Druid 控制台。
- 确认上传目录和 [logback.xml](../server/qiuhe-admin/src/main/resources/logback.xml) 中的日志目录可写。

```powershell
mvn -f server/pom.xml -pl qiuhe-admin -am clean package
java -jar server/qiuhe-admin/target/qiuhe-admin.jar
```

启动后访问[后台服务首页](http://localhost:8080/)查看系统名称和版本。服务端不提供登录页面，客户端通过 `POST /login` 登录。

### 可选的 Logstash 采集

[logback.xml](../server/qiuhe-admin/src/main/resources/logback.xml) 默认只输出控制台和本地文件，可用 `LOG_PATH` 指定日志目录。启用采集时，在启动进程前设置以下环境变量。接收端使用 TCP 和 `json_lines` 编解码器，按行接收带有 `service=qiuhe-admin` 的 JSON 日志。下面的地址用于本机联调。

```powershell
$env:LOGSTASH_ENABLED = "true"
$env:LOGSTASH_DESTINATION = "127.0.0.1:5000"
```

## Android 客户端

使用 Android Studio 打开 [android](../android/) 目录。[模块清单](../android/settings.gradle.kts)中，`app` 是应用入口，`feature:login` 和 `feature:home` 分别负责登录和首页，`core` 下的模块用于共享 UI、数据、网络、存储和测试代码。

[版本配置](../android/gradle/libs.versions.toml)指定编译和目标 SDK 为 37，最低支持 API 26。[Gradle 守护进程](../android/gradle/gradle-daemon-jvm.properties)指定 JDK 25。安装相应 SDK 后，可从仓库根目录执行构建检查。

```powershell
.\android\gradlew.bat -p android :app:assembleDebug
```

应用从 [MainActivity.kt](../android/app/src/main/java/com/tenbing/fruitstore/MainActivity.kt) 启动，通过 `FruitStoreApp()` 加载 Compose 界面。
