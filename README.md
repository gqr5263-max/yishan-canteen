# 颐膳 · 社区长者饭堂助餐预约系统

> 面向社区长者饭堂的助餐预约与配送管理平台。长者或家属在线预约用餐，系统自动核算助餐补贴，饭堂接单后由配送员送餐上门并完成核销，全流程可追踪。

`JDK 17` · `Spring Boot 3.2` · `MyBatis-Plus` · `Vue 3` · `MySQL / H2` · `JWT`

个人独立开发项目（软件工程课程实践），覆盖需求分析、数据库设计、后端接口、前端页面、接口文档与测试的完整交付流程。

---

## 项目亮点

- **补贴自动核算**：按长者补贴类别上限、菜品小计、账户余额三者取小，BigDecimal 定点运算，逐笔写入补贴流水支持对账，替代人工核账。
- **并发安全**：库存采用 `UPDATE ... WHERE stock >= n` 条件原子扣减防超卖；订单状态机校验流转；同一长者同日同餐次查重，取消订单在同一事务内退回库存与补贴。
- **双层权限校验**：JWT 仅存用户 ID + `@RequireRole` 注解拦截做角色管控，Service 层再按 `user_id` 收窄可见数据；资源归属校验防水平越权；密码 BCrypt 加盐存储，登录失败锁定。
- **零配置演示**：默认使用 H2 内存数据库，克隆后无需安装 MySQL 即可一键启动并自动写入演示数据；也可切到 MySQL profile 连接真实数据库。
- **适老化前端**：大字号、暖色调、少层级，三步式下单 + 右侧实时结算面板；ECharts 运营看板展示 7 日趋势与套餐销量排行。

---

## 界面预览

| 运营看板 | 三步式预约订餐 |
| --- | --- |
| ![运营看板](docs/images/dashboard.png) | ![预约订餐](docs/images/order-create.png) |

![Swagger 接口文档](docs/images/swagger.png)

---

## 技术栈

| 层次 | 技术选型 |
| --- | --- |
| 运行环境 | JDK 17 |
| 后端框架 | Spring Boot 3.2.5、Spring MVC、Bean Validation |
| 持久层 | MyBatis-Plus 3.5.5、MySQL 8.0 / H2 2.x |
| 安全 | JWT（jjwt 0.12.5）+ 拦截器鉴权 + BCrypt 密码哈希 |
| 接口文档 | springdoc-openapi 2.3.0（Swagger UI） |
| 前端框架 | Vue 3.5、Vite 5、Vue Router 4、Pinia 2 |
| 前端 UI | Element Plus 2.8、ECharts 5 |
| 构建 | Maven 3.9、npm |

---

## 功能模块

| 模块 | 主要能力 |
| --- | --- |
| 1. 账号与权限 | 登录、注册、五种角色（管理员 / 饭堂员工 / 配送员 / 长者本人 / 长者家属）、JWT 鉴权、角色级接口管控 |
| 2. 长者档案 | 建档、修改、按社区与关键词检索，含饮食禁忌标签、助餐补贴资格、紧急联系人 |
| 3. 助餐套餐 | 套餐列表、新增套餐、上架 / 下架，按早餐 / 午餐 / 晚餐分类，标注热量与适宜人群 |
| 4. 预约订餐 | 三步式下单（选长者 → 选时间餐次 → 选套餐），自动核算补贴与配送费，防重复预约，库存原子扣减 |
| 5. 配送核销 | 配送工作台（待配送池 / 今日已送达）、送达核销、堂食取餐码核销 |
| 6. 服务评价 | 一单一评、星级评分、评语，长者姓名脱敏展示 |
| 7. 运营看板 | 今日订单、助餐份数、实收金额、近 7 日趋势图、套餐销量排行、公告与补贴支出 |

---

## 快速开始

### 1. 启动后端（默认 H2，零配置）

```bash
cd backend
mvn spring-boot:run
```

启动后自动建表并写入演示数据，无需安装 MySQL。

- 后端地址：<http://localhost:8080/api>
- Swagger UI：<http://localhost:8080/api/swagger-ui.html>（右上角 Authorize 粘贴 token 即可调试）
- OpenAPI JSON：<http://localhost:8080/api/v3/api-docs>
- H2 控制台：<http://localhost:8080/api/h2-console>（JDBC URL `jdbc:h2:mem:yishan`，用户名 `sa`，密码留空）

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 <http://localhost:5173>。Vite 已配置 `/api` 代理到 `localhost:8080`。

### 3. 可选：连接 MySQL

1. 导入建库脚本 `db/yishan_canteen.sql`。
2. 把 `backend/src/main/resources/application.yml` 的 `spring.profiles.active` 改为 `mysql`。
3. 通过环境变量提供数据库密码（不要把真实密码写进配置文件）：

```bash
# Windows PowerShell
$env:MYSQL_USER="root"; $env:MYSQL_PASSWORD="你的密码"
mvn spring-boot:run

# macOS / Linux
MYSQL_USER=root MYSQL_PASSWORD=你的密码 mvn spring-boot:run
```

如需自定义 JWT 密钥，同样通过环境变量 `YISHAN_JWT_SECRET` 注入（不少于 32 字节）。

---

## 演示账号

演示数据密码统一为 `123456`，仅用于本地功能体验，请勿用于真实环境。

| 账号 | 角色 | 可体验功能 |
| --- | --- | --- |
| `admin` | 系统管理员 | 全部功能 |
| `staff01` | 饭堂员工 | 看板、接单、核销、套餐维护 |
| `courier01` | 配送员 | 配送工作台、送达核销 |
| `elder01` | 长者本人 | 订餐、订单、评价 |
| `family01` | 长者家属 | 代订、建档、评价 |

---

## 数据库设计

8 张表，包含索引、唯一约束与外键关系。完整建表语句见 [`db/yishan_canteen.sql`](db/yishan_canteen.sql)。

```
sys_user (用户)
   ├─1:N─> elder_profile (长者档案)      user_id
   ├─1:N─> notice (公告)                 publisher_id
   └─1:N─> delivery_task (配送任务)      courier_id
                  │
elder_profile ─1:N─> meal_order <─N:1─ meal_package
                  │        │
                  │        ├─1:1─> delivery_task
                  ├─1:1─> review
                  └─1:N─> subsidy_record
```

| 表名 | 说明 |
| --- | --- |
| `sys_user` | 系统用户，五种角色统一存放 |
| `elder_profile` | 长者档案 |
| `meal_package` | 助餐套餐 |
| `meal_order` | 预约订单（核心表） |
| `delivery_task` | 配送任务，与订单 1:1 |
| `subsidy_record` | 补贴流水，可审计 |
| `review` | 服务评价，一单一评 |
| `notice` | 饭堂公告 |

**订单状态机**

```
PENDING(待接单) ──接单──> ACCEPTED(已接单) ──送达核销──> COMPLETED(已完成)
      │                       │
      └──────取消─────────────┘──> CANCELLED(已取消)
```

---

## 接口与安全

后端共 **18 个 REST 接口**，统一前缀 `/api`，统一响应结构 `{ code, message, data }`。

| 风险点 | 处置方式 |
| --- | --- |
| 明文密码 | BCrypt 加盐哈希存储；启动时自动把演示明文密码加密迁移 |
| 越权访问 | JWT 仅存用户 ID，每次请求回查账号状态；`@RequireRole` 做角色校验；数据层再按 `user_id` 收窄可见范围 |
| 水平越权 | 修改档案、取消订单、提交评价均校验资源归属，非本人直接 403 |
| 账号枚举 | 账号不存在与密码错误返回同一提示 |
| 暴力破解 | 同一账号 5 分钟内连续 5 次失败锁定，返回 429 |
| 参数攻击 | 全部入参使用 Bean Validation 校验，异常统一拦截 |
| 敏感信息泄露 | 身份证号脱敏为 `1101**********7721`，长者姓名脱敏为 `陈*芳`，异常不回传堆栈 |
| 并发超卖 | `UPDATE ... WHERE stock >= n` 条件更新，影响行数为 0 即失败回滚 |
| 重复下单 | 同一长者 + 同一日期 + 同一餐次限制一单（已取消除外） |
| 跨域滥用 | CORS 仅放行 `localhost` / `127.0.0.1`，不使用 `*` |
| SQL 注入 | 全程 MyBatis-Plus 参数化查询，无字符串拼接 |
| 分页攻击 | 单页最大 100 条，超出由插件截断 |

接口清单、请求示例与异常用例见 [`docs/Apifox接口测试指南.md`](docs/Apifox接口测试指南.md)，OpenAPI 文件 [`docs/apifox-openapi.json`](docs/apifox-openapi.json) 可直接导入 Apifox / Postman。

---

## 目录结构

```
.
├── db/
│   └── yishan_canteen.sql          # MySQL 建表 + 初始数据
├── docs/
│   ├── 设计说明书.md                # 详细设计文档
│   ├── Apifox接口测试指南.md         # 18 个接口 + 异常用例调试步骤
│   └── apifox-openapi.json         # OpenAPI 文档
├── backend/                        # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/yishan/canteen/
│       │   ├── common/             # 统一响应、异常、字典
│       │   ├── config/             # Web 配置、MyBatis-Plus、数据初始化
│       │   ├── security/           # JWT、拦截器、角色注解、上下文
│       │   ├── entity/             # 8 个实体
│       │   ├── mapper/             # 8 个 Mapper
│       │   ├── service/            # 7 个业务服务
│       │   ├── controller/         # 7 个控制器 / 18 个接口
│       │   ├── dto/                # 请求对象（含校验注解）
│       │   └── vo/                 # 响应对象
│       └── resources/
│           ├── application*.yml
│           └── db/                 # H2 演示建表与数据
└── frontend/                       # Vue 3 前端
    ├── vite.config.js
    └── src/
        ├── api/                    # axios 封装与接口定义
        ├── constants.js            # 全局字典
        ├── layout/                 # 主框架布局
        ├── router/                 # 路由与角色守卫
        ├── store/                  # Pinia 用户状态
        ├── styles/                 # 全局样式与主题变量
        └── views/                  # 8 个页面
```

---

## License

[MIT](LICENSE)
