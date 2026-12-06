# 校园失物招领系统（A 基础档）

基于 Spring Boot 2.7.6 + Thymeleaf + Bootstrap 5 + MyBatis + PageHelper + MySQL 的单业务主题管理系统，对应《Java 企业级应用开发》期末考核 A 档要求。

## 1. 环境与启动

- JDK：建议 17/21；本项目亦可在 JDK 26 下编译（pom 已显式声明 Lombok 注解处理器）。
- MySQL：8.x，数据库 `springbootdata`，仅使用 `sys_user`、`lost_item`、`found_item`、`claim_record` 四张业务表。
- 数据库账号密码直接写在 `src/main/resources/application.properties` 里（root / 123456），不用配环境变量。
- 配置文件只有一个 `application.properties`，直接在 IDEA 里点运行按钮就能启动；命令行也行：

```bash
mvn spring-boot:run
```

默认访问：<http://localhost:8080/>

打包运行：

```bash
mvn clean package
java -jar target/springclass-0.0.1-SNAPSHOT.jar
```

> 注意：本机实测 MySQL 的 root 密码是 `123456`。如果你把数据库密码改了，记得同步改 `application.properties` 里 `spring.datasource.password` 那一行，否则会报 `Access denied for user 'root'@'localhost'`。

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
| ≥8 个 RESTful 接口 | 实际 20 个，见 `docs/API.md` |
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
