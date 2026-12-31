# 星海智伴 · 智慧养老院管理平台（xhzb）

<p>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.0-brightgreen" alt="Spring Boot">
  <img src="https://img.shields.io/badge/JDK-17-orange" alt="JDK 17">
  <img src="https://img.shields.io/badge/Vue-3-42b883" alt="Vue 3">
  <img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT">
</p>

## 项目简介

**星海智伴（xhzb）** 是一套面向养老机构（养老院、护理院、康养中心）的一体化后台管理系统。项目基于 [RuoYi-Vue v3.9.0](https://gitee.com/y_project/RuoYi-Vue) 前后端分离架构二次开发，在通用权限与系统管理能力之上，围绕 **“老人入住 — 健康评估 — 护理计划 — 日常照护 — 智能问答 — 物联监护”** 的业务闭环，提供老人档案、床位房型、入住合同、护理等级与计划、AI 健康评估、知识库问答、IoT 设备接入与异常告警等能力。

一句话简介（可用于仓库 About / 项目描述）：

> 基于 Spring Boot 3 + Vue 3 + Spring AI + 华为云 IoTDA 的智慧养老院管理平台，覆盖老人入住、健康评估、护理计划、AI 问答与物联设备监护全流程。

## 功能特性

### 业务模块（xhzb-nursing-platform）

- **老人与入住管理**：老人档案、家属成员、入住办理（CheckIn）、合同管理；支持楼层、房间、房型、床位的一体化床位管理。
- **健康评估**：采集老人基本信息、疾病史、近 30 天意外事件、日常生活活动能力等数据，结合 AI 生成健康评估与入住建议报告。
- **护理管理**：护理等级、护理项目、护理计划维护，支持按老人制定个性化照护方案。
- **AI 智能助手**：基于 Spring AI 接入大模型，支持流式对话、多会话历史记录；内置护理知识库（文件上传、向量化检索）实现 RAG 问答，并通过 Function Calling（`NursingProjectTool`）查询护理项目。
- **IoT 物联监护**：对接华为云 IoTDA，支持产品列表同步、设备注册（随身设备绑定老人，固定设备绑定房间/床位）、设备数据查询；通过 AMQP 消费设备上报数据，用于跌倒/走失/烟雾/睡眠等场景的监测与告警。
- **微信生态**：支持微信小程序登录（code 换取 openid、手机号解密）与入住打卡。
- **文件存储**：集成阿里云 OSS，统一上传与管理图片、报告等文件。

### 系统能力（RuoYi 基础）

用户管理、部门管理、岗位管理、菜单与按钮权限、角色与数据权限、字典管理、参数配置、通知公告、操作日志、登录日志、在线用户、定时任务、代码生成、服务监控、缓存监控、连接池监视等。

## 技术栈

| 类别 | 技术选型 |
| --- | --- |
| 后端框架 | Spring Boot 3.5.0、Spring Security、JWT、JDK 17 |
| 持久层 | MyBatis-Plus 3.5.7、PageHelper、MySQL 8、Druid |
| 缓存 | Redis |
| AI 能力 | Spring AI、OpenAI 兼容接口（通义千问 qwen3.7-max / text-embedding-v3，支持 DeepSeek 配置） |
| 物联网 | 华为云 IoTDA（设备管理 + AMQP 数据订阅） |
| 云服务 | 阿里云 OSS、微信开放接口 |
| 接口文档 | Springdoc OpenAPI 3 / Swagger UI |
| 前端 | Vue 3、Element Plus、Vite（RuoYi-Vue3，独立仓库） |
| 构建部署 | Maven、Docker、Jenkins、Shell |

## 项目结构

```text
ai_xhzb_1
├── xhzb-admin                 # 启动模块：Web 入口、全局配置、系统管理 Controller
├── xhzb-framework             # 框架核心：Security、JWT、拦截器、数据源、AOP 等
├── xhzb-system                # 系统模块：用户、角色、菜单、字典、日志、参数等
├── xhzb-common                # 通用工具、常量、异常、注解、基础实体
├── xhzb-nursing-platform      # 养老业务模块：老人、床位、评估、护理、AI、设备、微信
├── xhzb-oss                   # 阿里云 OSS 文件存储封装
├── xhzb-quartz                # 定时任务调度
├── xhzb-generator             # 代码生成器
├── doc                        # 业务接口文档（AI 评估、入住、IoT 设备等）
├── sql/xhzb.sql               # 初始化数据库脚本
├── Jenkinsfile                # Jenkins 流水线（打包、构建镜像、部署）
└── xhzb-admin/Dockerfile      # 后端镜像构建文件
```

## 快速开始

### 1. 环境要求

- JDK 17
- Maven 3.8+
- MySQL 8.0+
- Redis 5.0+
- Node.js 18+（前端项目单独运行）

### 2. 初始化数据库

```sql
CREATE DATABASE xhzb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

导入 `sql/xhzb.sql` 到 `xhzb` 数据库。

### 3. 配置环境变量

项目中的敏感配置均通过环境变量注入，请勿写入代码仓库：

```bash
# 阿里云 OSS
export OSS_ACCESS_KEY_ID=your_access_key_id
export OSS_ACCESS_KEY_SECRET=your_access_key_secret

# AI 模型（Spring AI，OpenAI 兼容模式）
export OPENAI_API_KEY=your_dashscope_api_key
export DEEPSEEK_API_KEY=your_deepseek_api_key
```

### 4. 修改配置文件

编辑 `xhzb-admin/src/main/resources/application-dev.yml`（或 `application-prod.yml`），按实际环境修改：

- MySQL 连接地址、库名、账号密码
- Redis 地址与密码
- 华为云 IoTDA 接入参数
- 微信小程序 appid / secret
- 文件上传路径 `ruoyi.profile`

### 5. 启动项目

运行 `xhzb-admin` 模块下的 `com.xhzb.XhzbApplication`，或执行：

```bash
mvn clean package -DskipTests
java -jar xhzb-admin/target/xhzb-admin.jar
```

- 开发环境默认端口：`8080`
- 生产环境默认端口：`9000`
- 接口文档：`http://localhost:8080/swagger-ui.html`

## 部署

### Docker

```bash
# 在 xhzb-admin/target 目录下构建镜像
docker build -t xhzb-admin:latest -f ../Dockerfile .

# 在服务器准备敏感配置（不入库）
cat > /usr/local/xhzb-admin/.env <<'EOF'
OSS_ACCESS_KEY_ID=your_access_key_id
OSS_ACCESS_KEY_SECRET=your_access_key_secret
OPENAI_API_KEY=your_api_key
EOF

# 部署（deploy.sh 会自动读取 /usr/local/xhzb-admin/.env）
sh xhzb-admin/deploy.sh xhzb-admin latest
```

### Jenkins

仓库根目录提供 `Jenkinsfile`，流水线包含：清理工作空间 → 拉取代码 → Maven 打包 → Docker 构建镜像 → 执行 `deploy.sh` 部署服务。

## 接口文档

`doc/` 目录下提供部分核心业务接口说明：

- `doc/AI评估API.md`：健康评估数据采集与 AI 评估接口
- `doc/入住相关API.md`：老人信息详情、护理等级、入住办理相关接口
- `doc/IOT-注册设备API.md`：随身设备 / 固定设备注册接口
- `doc/AI评估API 两个参考的prompt.md`：AI 评估 Prompt 参考

## 安全说明

- 仓库中不得提交任何 AccessKey、API Key、数据库密码、微信 secret 等敏感信息。
- 本地使用 `.env` 文件保存密钥（已在 `.gitignore` 中忽略），线上通过环境变量或配置中心注入。
- 若密钥不慎泄露，请第一时间在对应云平台禁用并轮换。

## 许可证

本项目基于 RuoYi 二次开发，遵循 [MIT License](LICENSE)。
