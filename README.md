# 小店账本 · 小型店铺收支记账与库存管理系统

面向小便利店、杂货店、奶茶店等小型店铺的轻量级 Web 管理系统，覆盖**收支记账、商品档案、库存流水、经营报表、提醒待办**五个核心场景。

项目使用 **JavaEE8（`javax.*`，Servlet + JSP + JDBC）** 开发，前端为本地化的 Bootstrap 5 + Chart.js，不依赖任何 CDN，可离线运行。

## 功能

- **经营总览**：今日收入/支出、本月结余、库存成本价值、近 14 天收支趋势、本月支出结构、最近收支、库存预警、待办提醒、本月热销。
- **收支记账**：收入/支出新增、编辑、删除；按类型、分类、日期、关键字筛选；本月快捷筛选；分页；金额汇总。
- **商品管理**：商品档案（SKU、分类、单位、进价、售价、库存、预警值）；新增/编辑/停用/删除；低库存筛选；毛利展示；新增商品可录入期初库存并自动生成入库流水。
- **库存管理**：入库、出库、盘点（ADJUST）；流水查询与分页；出库时可同步生成一笔“销售收入”；入库时默认同步生成一笔“进货支出”（计入今日支出与最近收支）；库存不足校验；库存成本与流水汇总。
- **报表分析**：日期区间汇总、每日收支趋势、支出构成、近 6 个月趋势、商品热销榜、收入/支出分类构成；一键导出 UTF-8 BOM 的 CSV（Excel 可直接打开）；支持打印。
- **提醒待办**：新增/编辑/删除提醒，设置截止日期与优先级，标记完成/恢复待办；总览可直接勾选完成；按待办/已完成/全部筛选；逾期高亮；库存恢复充足后，遗留的“补货”待办会自动完成；完成“房租”等与支出分类同名的提醒时，会提示本月该分类已记支出，并在条目下提供关联支出链接，避免重复记账。
- **分类管理**：收入/支出分类的新增、改名、排序、删除；已被使用的分类禁止删除、禁止修改收支类型。
- **每日模拟流水**：应用启动及每天第一次访问时，自动补齐从上次生成日到当天的所有缺失日期（同一天只生成一次），没登录过的日子在下次启动或访问时也会补上零售收入与日常支出；模拟销售会同时写入库存出库流水并扣减库存，库存不足时先生成一笔“模拟补货”入库和对应进货支出；补货默认同时记一笔“进货”支出。
- **账户与安全**：登录/退出、PBKDF2 密码哈希、会话 60 分钟、登录后更换 Session、AuthFilter 统一拦截、JSP 默认转义、预编译 SQL。

首次启动会执行建表脚本并写入一套演示数据（16 个商品、近 90 天收支与库存流水、5 条提醒）。之后应用启动或每天首次访问会补齐上次生成日到当天的模拟收支（中间没登录的日期也会补）；模拟销售会同步写入出库流水并扣减库存，真实库存仍可通过入库/出库/盘点维护。

## 界面预览

**经营总览**

![经营总览](docs/screenshots/dashboard.png)

**收支记账**

![收支记账](docs/screenshots/transactions.png)

**经营报表**

![经营报表](docs/screenshots/reports.png)

**手机端**（侧栏自动收起，表格支持横向滑动）

<img src="docs/screenshots/dashboard-mobile.png" alt="手机端总览" width="320">

## 技术栈

| 层次 | 技术 |
| --- | --- |
| Web 层 | Servlet 4.0（`javax.servlet`）、JSP 2.3、JSTL 1.2、Filter、Listener |
| 持久层 | JDBC、HikariCP 4.0.3、MySQL Connector/J 8.0.33 |
| 数据库 | MySQL 5.7 / 8.x / 9.x |
| JSON | Gson 2.10.1 |
| 前端 | Bootstrap 5.3.3、Bootstrap Icons 1.11.3、Chart.js 4.4.1（全部本地静态资源） |
| 构建 | Maven 3.6+，打包为 WAR |
| 运行 | **Tomcat 9.0.x**（`javax.servlet`），JDK 8 / 11 |

> 本项目使用 `javax.*` 命名空间，要求 Tomcat 9（不要用 Tomcat 10+，也不要把依赖换成 `jakarta.*`）。

## 系统架构

```text
浏览器
  │
  ├─ EncodingFilter（UTF-8）
  ├─ AuthFilter（登录拦截）
  │
  ▼
Servlet（Dashboard / Transaction / Product / Stock / Report / Reminder / Category）
  │
  ▼
Service（业务规则、统计、演示数据、每日模拟流水）
  │
  ▼
DAO（JDBC + 预编译 SQL）
  │
  ▼
MySQL（HikariCP 连接池）

视图层：JSP + JSTL + Bootstrap 5 + Chart.js
```

项目采用原生 Servlet/JSP MVC，没有引入 Spring、Struts、JPA 等框架。Java EE 在这里是一组 Web 规范，而不是某个具体框架。

## 目录结构

```text
小型店铺收支记账与库存/
├── pom.xml
├── README.md
├── DEPLOY.md
├── Dockerfile
├── docker-compose.yml
├── AI_LOG.md                    # AI 协作记录
├── db/
│   ├── 01_create_database.sql   # 建库、专用账号、授权
│   ├── 02_schema.sql            # 建表脚本（与 resources/schema.sql 一致）
│   ├── 03_init_data.sql         # 初始化演示数据（90 天）
│   └── init.sh                  # 一键建库、建表、导入初始化数据
├── docs/
│   ├── 需求/
│   │   └── 需求规格说明书.docx
│   ├── 设计/
│   │   ├── 架构设计说明书.docx
│   │   ├── 数据库设计说明书.docx
│   │   └── 接口清单.docx
│   ├── 测试/
│   │   ├── 测试用例集.docx
│   │   ├── 测试报告.docx
│   │   └── 缺陷登记与回归记录.docx
│   └── screenshots/             # 界面截图
├── scripts/
│   └── smoke.sh                 # 部署后冒烟脚本
└── src/main/
    ├── java/com/shopledger/
    │   ├── model/               # User / Category / Transaction / Product / StockMovement / Reminder
    │   ├── dao/                 # JDBC 数据访问
    │   ├── service/             # 业务逻辑、统计报表、演示数据
    │   ├── util/                # Db、PasswordUtil、WebUtil、Page、JsonUtil
    │   └── web/                 # Servlet、Filter、Listener
    ├── resources/
    │   ├── db.properties.example # 数据库配置模板（复制为 db.properties）
    │   ├── db.properties         # 本地配置，包含密码，不提交
    │   └── schema.sql            # 建表脚本（应用启动时自动执行）
    └── webapp/
        ├── assets/              # 本地 Bootstrap / Icons / Chart.js / 自定义样式脚本
        └── WEB-INF/
            ├── web.xml
            └── views/           # JSP 页面
```

## 快速开始

### 1. 环境要求

- JDK 8 或 11（开发机为 Oracle JDK 1.8.0_503）
- Maven 3.8+
- MySQL 8.0+（本机为 9.7.0，可正常运行）
- Tomcat 9.0.x（已用 Tomcat 9.0.122 验证）

### 2. 获取代码

```bash
git clone https://github.com/zsj4416/javaee-cd-2025-24110741005-zhengsaijie.git
cd javaee-cd-2025-24110741005-zhengsaijie
```

### 3. 初始化数据库

仓库的 `db/` 目录提供完整初始化脚本：`01_create_database.sql` 建库和专用账号，`02_schema.sql` 建表，`03_init_data.sql` 写入 90 天演示数据，`init.sh` 把三步串起来。

macOS / Linux（或 WSL）推荐直接执行：

```bash
export SHOP_DB_PASSWORD='你的应用数据库密码'
export MYSQL_ROOT_PASSWORD='你的 MySQL root 密码'
bash db/init.sh
```

脚本会创建数据库 `shop_ledger`（utf8mb4）、账号 `shop_ledger_app`（`localhost` 与 `127.0.0.1`）、授予该库的增删改查与建表权限，导入 7 张表的表结构和初始化数据；如果 `users` 表已有数据，第 3 步会跳过，不会清空已有数据。`MYSQL_ROOT_PASSWORD` 不设置时脚本会交互式询问，不会把密码写进文件；`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_ROOT_USER`、`MYSQL_BIN` 也可通过环境变量覆盖，默认连接本机 root 和 3306 端口。

也可以手工执行：

```bash
# 先把 db/01_create_database.sql 中的所有 CHANGE_ME 改成自己的应用密码
vim db/01_create_database.sql
mysql -uroot -p < db/01_create_database.sql
mysql -uroot -p shop_ledger < db/02_schema.sql
mysql -uroot -p shop_ledger < db/03_init_data.sql
```

`02_schema.sql` 与 `src/main/resources/schema.sql` 内容一致；`03_init_data.sql` 是当前演示库的快照，包括 `admin` / `admin123`、9 个分类、16 个商品、90 天收支与库存流水和 5 条提醒。如果手工方式跳过了 `02_schema.sql` 或 `03_init_data.sql`，应用启动时仍会自动建表，并在 `users` 为空时由 `SeedData` 写入同样的演示数据。

然后复制配置模板，把**同一个应用密码**写入 `db.properties`：

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

```properties
jdbc.url=jdbc:mysql://localhost:3306/shop_ledger?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=shop_ledger_app
jdbc.password=你的密码
```

> `db.properties` 已加入 `.gitignore`，不要提交真实密码。仓库里只保留 `db.properties.example` 和 SQL 中的 `CHANGE_ME` 占位符。

### 4. 构建

```bash
mvn clean package
```

产物：`target/shop-ledger.war`。

> 如果 Maven 使用了 JRE 而不是 JDK，会提示 “No compiler is provided in this environment”，请把 `JAVA_HOME` 指向 JDK，例如：
> `export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-1.8.jdk/Contents/Home`

### 5. 部署到 Tomcat 9

把 `target/shop-ledger.war` 复制到 Tomcat 的 `webapps/` 目录，启动 Tomcat：

```bash
cp target/shop-ledger.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/startup.sh"
```

访问 <http://localhost:8080/shop-ledger/>。

### 6. 在 IntelliJ IDEA 中运行

1. `File → Open`，选择本项目的 `pom.xml`（或项目根目录），以 Maven 项目打开。
2. `File → Project Structure → Project`，SDK 选择 **JDK 1.8 或 11**，Language level 选择 **8**。
3. 确认 `src/main/resources/db.properties` 已按上面的步骤创建。
4. 等待 Maven 依赖下载完成（`pom.xml` 右键 → Maven → Reload project）。
5. 新建 Tomcat 运行配置：
   - Application server：**Tomcat 9.0.122**；
   - Deployment：`shop-ledger:war exploded`；
   - Application context：`/shop-ledger`；
   - HTTP port：`8080`。
6. 启动后访问 `http://localhost:8080/shop-ledger/`。

> `.idea/` 不提交到 Git，因此从 GitHub 克隆后需要按上面步骤手动添加 Tomcat 运行配置。

### 7. 默认账号

| 用户名 | 密码 |
| --- | --- |
| `admin` | `admin123` |

首次登录后可在数据库 `users` 表中替换账号（密码使用 PBKDF2 哈希，建议通过代码生成，不要直接存明文）。


## 部署

脱离 IDE 的完整部署步骤（环境前提、数据库初始化、构建、部署、验证、故障排查）见
[DEPLOY.md](DEPLOY.md)。部署完成后可以先跑健康检查与冒烟脚本：

```bash
curl -s http://localhost:8080/shop-ledger/health
./scripts/smoke.sh
```

仓库同时提供 `Dockerfile` 与 `docker-compose.yml`；先设置 `SHOP_DB_PASSWORD` 和 `MYSQL_ROOT_PASSWORD`，再运行 `docker compose up -d --build`
即可启动 MySQL 8 与应用（端口 8081），详见 DEPLOY.md 第 11 节。

## 使用提示

- **记一笔**：顶栏「记一笔」或收支页右上角「新增收支」。
- **入库/出库**：库存页「入库 / 出库 / 盘点」。入库默认勾选“同时记一笔进货支出”，会按进价 × 数量写入“进货”支出，今日支出和最近收支立即变化；出库时可勾选“同时记一笔销售收入”联动记账。
- **每日模拟数据**：应用启动或每天第一次打开系统时，会自动补齐上次生成日到当天的零售收入和日常支出，没登录的日期也会一起补；同一天刷新或重启不会重复生成。
- **库存预警**：商品库存 ≤ 预警值时，会出现在总览与库存页的预警区，可直接点「补货」跳转到入库弹窗。
- **报表导出**：报表页选择日期区间后点「导出 CSV」，文件带 BOM，Excel 打开中文不乱码。
- **数据重置**：停止应用后由 MySQL 管理员执行 `DROP DATABASE shop_ledger;`，再执行 `bash db/init.sh` 重建数据库、表结构和演示数据，最后启动应用。

## 数据库表

`users`、`categories`、`transactions`、`products`、`stock_movements`、`reminders`、`settings`，均为 InnoDB + utf8mb4，字段、索引与外键见 `src/main/resources/schema.sql`。

## 安全说明

- 数据库密码只保存在本地 `db.properties`，该文件不会提交到 Git。
- 仓库中的 `db/01_create_database.sql` 和 `db.properties.example` 使用 `CHANGE_ME` 占位，使用前必须替换。
- 应用密码使用 PBKDF2 哈希存储，登录后更换 Session，所有 SQL 使用预编译参数。
- 如果要把项目公开，请不要在 README、截图或提交记录中出现真实数据库密码。
- 生产环境建议通过环境变量或容器 Secret 注入数据库配置，而不是把密码写进 WAR。

## 常见问题

**Q：部署后 404，或启动报 `ClassNotFoundException: javax.servlet.*`？**

Tomcat 版本不对。请使用 **Tomcat 9.0.x**；Tomcat 10+ 用的是 `jakarta.servlet`，部署本项目会报 `NoClassDefFoundError`。

**Q：启动报“数据库初始化失败”或“Access denied”？**

检查：

1. MySQL 是否已启动；
2. 是否执行过 `db/init.sh`（或等效地执行了 `db/01_create_database.sql`）；
3. `db.properties` 中的用户名、密码是否与 SQL 中一致；
4. 数据库 `shop_ledger` 是否存在。

**Q：8080 端口被占用？**

修改 Tomcat `conf/server.xml` 中的 Connector 端口，或停止占用 8080 的进程。

**Q：页面中文乱码？**

项目已统一 UTF-8；请确认数据库、Tomcat 连接器和 JSP 都使用 UTF-8，且 `db.properties` 中的 `characterEncoding=utf8` 未被改掉。

## 已验证项

已在 Tomcat 9.0.122 + JDK 1.8.0_503 + MySQL 9.7.0 环境完成：

- 登录/退出、未登录拦截、登录后跳回原页面、404 错误页；
- 总览、收支、商品、库存、报表、提醒、分类全部页面渲染；
- 收支新增/修改/删除，商品新增（含期初库存）/停用/删除保护，入库/出库/盘点，出库联动收入，入库联动“进货”支出，提醒新增/完成/删除，分类新增/修改/删除保护；
- 每日模拟流水：首次访问及启动时补齐所有缺失日期、同日重复访问不重复生成、模拟销售同步生成库存出库流水并扣减库存、库存不足自动生成“模拟补货”入库和进货支出；
- 待办：总览直接勾选/点“完成”可标记完成；库存恢复充足后，遗留的“补货”待办自动完成；完成房租提醒后会提示并链接到本月已记的房租支出；
- CSV 导出（UTF-8 BOM）、分页与筛选、Chart.js 数据注入；
- `mvn package` 构建通过；
- 桌面端（1440px）与手机端（390px）截图检查，无控制台报错与横向溢出，手机端表格可横向滑动。

## AI 工具使用声明

本项目在需求梳理、架构与数据库设计、接口整理、代码实现、测试用例和文档排版过程中使用了 AI 编程助手辅助，工具为 **DeepSeek Harness（DeepSeek 系列模型）**。用途包括生成设计文档初稿、补充演示数据与测试脚本、排查构建和运行问题。各次协作的提示要点、产出摘要、采纳与修改情况按实际提交逐条记录在 [AI_LOG.md](AI_LOG.md)；AI 生成内容在提交前均经过本地构建、数据库导入、部署或接口测试验证。仓库中的数据库密码均为占位符或演示配置，真实数据库密码只保存在未提交的本地 `db.properties` 中。


## 分支与提交规范

仓库采用简化的分支模型，日常改动不直接在 `main` 上提交：

- `main`：可运行主干，只接受节点验收后的合入。
- `dev`：集成分支，功能分支通过 Pull Request 合入这里。
- `feature/功能名`：功能分支，从 `dev` 拉出，一项功能完成后提 PR。

一次功能开发的基本流程：

1. 从 `dev` 拉功能分支：先 `git switch dev`、`git pull origin dev`，再 `git switch -c feature/功能名`。
2. 在功能分支上开发、构建和验证，然后提交。
3. 推送功能分支，在 GitHub 上向 `dev` 发起 Pull Request；评审通过后合入 `dev`。
4. 节点验收通过后，再把 `dev` 合入 `main`。

提交信息统一写成 `类型(范围): 说明`：

- 类型取 `feat`、`fix`、`refactor`、`docs`、`test`、`chore` 之一。
- 范围写改动涉及的模块，例如 `transactions`、`stock`、`products`、`readme`。
- 说明写清做了什么、为什么做，不要只写"更新"或"修改"。

示例：

- `feat(transactions): 增加支付方式筛选，方便月底核对收支`
- `fix(stock): 修正出库数量校验，避免库存出现负数`
- `docs(readme): 补充分支与提交规范，方便后续协作`

历史提交不追溯改写；从这套规范启用之后的提交开始执行。

## 说明

本项目为课程/学习用途的 Java Web 实践项目，使用原生 JavaEE8 Web 技术实现，适合作为 Servlet/JSP/JDBC 综合练习。
