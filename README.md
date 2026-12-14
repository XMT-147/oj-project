# 分布式高并发代码评测引擎（OJ）

> 基于 Spring Cloud Alibaba 微服务架构的在线判题系统，核心解决两个问题：**判题任务如何异步解耦**、**用户代码如何安全隔离执行**。

包含用户系统、题目管理、代码提交与判题、好友/社交、定时任务等模块，网关统一接入，Nacos 做服务注册与配置中心。

## 技术栈

`Spring Cloud Alibaba` · `Nacos` · `Spring Cloud Gateway` · `OpenFeign` · `MyBatis-Plus` · `Redis` · `RabbitMQ` · `Docker` · `Elasticsearch` · `JWT` · `阿里云 OSS / 短信`

## 模块结构

```
oj-gateway    网关：统一入口、鉴权、限流、路由转发
oj-module
  oj-system   用户与系统模块：注册登录、权限、题目管理
  oj-judge    判题模块：消费判题任务、Docker 沙箱执行、结果回写
  oj-friend   社交模块：好友关系、动态
  oj-job      定时任务模块
oj-common     公共组件：core / redis / rabbitmq / security / mybatis / elasticsearch / file / message / swagger
oj-api        服务间调用接口定义（OpenFeign）
deploy        部署资源：SQL 初始化脚本、Elasticsearch IK 分词插件
```

## 设计亮点

### 判题异步解耦（RabbitMQ）

判题是耗时操作，用户提交代码后不能同步等待。提交接口只负责落库并把判题任务投递到 RabbitMQ，立即返回；判题服务异步消费、执行、回写结果。高并发提交时靠消息队列削峰，判题服务可以水平扩展消费能力。

### Docker 沙箱隔离执行

用户提交的代码是不可信的，直接在服务器上运行有安全风险。判题时为每次执行创建独立 Docker 容器，限制 CPU、内存、运行时间和网络访问，执行完销毁容器，防止恶意代码影响宿主机和其他用户。

### 网关统一鉴权与限流

所有请求经 Spring Cloud Gateway 进入，网关层做 JWT 鉴权和令牌桶限流，非法请求在入口就被拦下，不打到后端服务；服务间通过 OpenFeign 调用，Nacos 做注册发现和配置管理。

### 多级缓存与搜索

热点题目、排行榜等读多写少的数据走 Redis 缓存，降低数据库压力，并针对缓存穿透、击穿做了防护；题目搜索接入 Elasticsearch + IK 分词，支持中文分词检索。

## 核心流程

```
用户提交代码 → 网关鉴权/限流 → 系统模块落库 → 投递RabbitMQ判题任务
→ 判题服务消费 → Docker沙箱编译运行 → 比对输出 → 结果回写 → 用户查询判题结果
```

## 快速开始

环境：JDK 17+ / MySQL 8.0+ / Redis / RabbitMQ / Nacos / Docker / Elasticsearch 8.5

1. 执行 `deploy/sql/init.sql` 初始化数据库
2. 启动 Nacos、Redis、RabbitMQ、Elasticsearch（IK 插件在 `deploy/elasticSearch`）
3. 在 Nacos 配置中心填写各服务配置（数据库、Redis、MQ 等，密钥请勿提交仓库）
4. 依次启动 oj-gateway 与 oj-module 下各服务

## 作者

dora
