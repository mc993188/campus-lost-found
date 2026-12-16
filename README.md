# 校园失物招领系统（A 基础档）

基于 Spring Boot 2.7.6 + Thymeleaf + Bootstrap 5 + MyBatis + PageHelper + MySQL 的单业务主题管理系统，对应《Java 企业级应用开发》期末考核 A 档要求。

## 1. 环境与启动

- JDK：建议 17/21；本项目亦可在 JDK 26 下编译（pom 已显式声明 Lombok 注解处理器）。
- MySQL：8.x，数据库 `springbootdata`，仅使用 `sys_user`、`lost_item`、`found_item`、`claim_record` 四张业务表。
- **数据库口令不写在源码里**，按下面的顺序读取，命中哪一个用哪一个：
  1. 环境变量 `DB_PASSWORD`
  2. 本地未入库的 `local.properties` 里的 `local.db.password`（已加入 `.gitignore`，不会提交），候选位置有三个，命中任意一个即可：
     - `./config/local.properties` —— 在 `FinalExamProject` 目录内执行 `mvn spring-boot:run` 时命中
     - `./FinalExamProject/config/local.properties` —— **IDEA 直接点运行按钮时命中**（IDEA 的工作目录是外层目录）
     - `~/.campus-lostfound/local.properties` —— 兜底，换机器、换启动方式都不受影响
  3. 都没有 → 用空口令，启动后访问页面会报数据库连接失败

  设置方式（任选一种）：

  ```bash
  # 方式一：环境变量（推荐，最不容易出错）
  # Windows CMD
  set DB_PASSWORD=你的密码
  # PowerShell
  $env:DB_PASSWORD="你的密码"
  # IDEA：Run/Debug Configurations → Environment variables 填 DB_PASSWORD=你的密码

  # 方式二：本地文件（已有一份，密码按本机实际改）
  # config/local.properties 里写 local.db.password=你的密码
  # 没有这个文件就复制 config/local.properties.example 改名
  ```

  > **排查提示**：如果配好了仍然报 `Access denied for user 'root'@'localhost' (using password: NO)`，
  > 说明 `local.properties` 没被读到（`NO` 表示用了空口令）。最省事的办法是改用环境变量 `DB_PASSWORD`。

- 配置文件分环境：`application.properties`（公共）+ `application-dev.properties`（默认激活）+ `application-prod.properties`。
  默认跑 dev；切生产用 `--spring.profiles.active=prod` 或环境变量 `SPRING_PROFILES_ACTIVE=prod`。

启动：

```bash
mvn spring-boot:run
```

默认访问：<http://localhost:8080/>

打包运行：

```bash
mvn clean package
java -jar target/springclass-0.0.1-SNAPSHOT.jar
```

> 如果启动后报 `Access denied for user 'root'@'localhost'`，说明口令没给对：
> 检查环境变量 `DB_PASSWORD` 或 `config/local.properties` 里的 `local.db.password`。

## 2. 演示账号

| 账号 | 密码 | 角色 | 说明 |
|---|---|---|---|
| admin | 123456 | ADMIN | 可审核全部认领申请、管理全部信息 |
| zhangsan | 123456 | USER | 普通用户 |
| lisi | 123456 | USER | 普通用户 |

密码在数据库中为 BCrypt 密文；注册功能使用同一加密器写入。

## 3. A 档要求落实

| 要求 | 实现 |
|---|---|
| 单业务主题 + Thymeleaf/Bootstrap/MyBatis/MySQL | 校园失物招领，10 个 Thymeleaf 页面，Bootstrap 5 本地资源 |
| ≥3 张业务表完整 CRUD | 4 张表：`sys_user`、`lost_item`、`found_item`、`claim_record` |
| ≥8 个 RESTful 接口 | 实际 22 个（含 2 个导出接口），见 `docs/API.md` |
| ≥3 条件组合查询 | 关键字 + 分类 + 状态 + 起止日期，动态 SQL 全部参数化 |
| 分页且翻页保留条件 | PageHelper；分页链接携带完整查询串，首页/末页/越界处理 |
| 登录拦截 + 参数校验 | 拦截器区分登录态与 ADMIN 角色；Service 层统一校验 |
| 安全 | BCrypt 密码、Session 登录、CSRF Token、联系方式脱敏、统一异常返回 |
| 分层架构 | Controller / Service / Mapper / Entity，配置集中在一个 application.properties |
| 加分项 | `@Scheduled` 定时统计任务；可按需启用/关闭 |

## 4. 目录说明

```text
src/main/java/org/example/springboottext/lostfound/
  common/      统一返回、异常、脱敏、拦截与安全配置
  entity/      实体与表单 DTO
  mapper/      MyBatis 接口
  service/     业务逻辑
  controller/  REST 接口与页面控制器
  task/        @Scheduled 定时统计
src/main/resources/
  Mapper/      MyBatis XML 动态 SQL
  templates/   Thymeleaf 页面
  static/      Bootstrap 5 与自定义样式
  application.properties  全部配置都在这一个文件
sql/           schema.sql、data.sql（均不改动现有数据）
docs/          接口清单、字段字典、架构说明、测试记录
```

## 5. 数据安全说明

- 所有业务 SQL 均为参数化写法，Mapper XML 中无字符串拼接。
- `schema.sql` 使用 `CREATE TABLE IF NOT EXISTS`，`data.sql` 使用 `INSERT IGNORE` + 显式主键，在现有库执行不会覆盖任何已有记录。
- 系统只访问题目给出的 4 张业务表，不读写 `air_quality`、`t_article`、`t_category`、`t_comment`、`t_product`。
- 页面与 API 对非权利人展示脱敏联系方式；用户密码不会出现在任何页面或接口返回体中。
