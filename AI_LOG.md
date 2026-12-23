# AI 协作记录

本项目使用 **DeepSeek Harness（DeepSeek 系列模型）** 作为 AI 编程助手。下表按仓库实际提交逐条记录协作过程；“提示要点”根据当时的对话和改动内容概括，不是逐字引用。提交哈希取自 `git log`，第 24 条对应本次提交。

| 序号 | 时间 | 提交 | 工具 | 目的 | 提示要点 | 产出摘要 | 采纳与修改情况 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | 2026-11-03 13:44 | 7fce179 | DeepSeek Harness | 创建项目本体 | 用 JavaEE8 做一个小型店铺收支记账与库存管理系统，包含收支、商品、库存、报表和提醒 | 生成 Maven 工程、Servlet/JSP/JDBC 分层代码、SQL 建表脚本和初始页面 | 采纳，作为项目首次提交 |
| 2 | 2026-11-03 13:54 | 12586b5 | DeepSeek Harness | 补充获取方式 | 在 README 中补充 GitHub 克隆地址和启动说明 | 更新 README 的克隆与访问地址 | 采纳 |
| 3 | 2026-11-29 13:01 | 598e3ff | DeepSeek Harness | 技术栈对齐课程要求 | 把 Jakarta EE 依赖改为 JavaEE8（javax.servlet 4.0.1、JSP 2.3、JSTL 1.2） | 修改 pom.xml 依赖和构建配置 | 采纳，后续继续拆分提交 |
| 4 | 2026-11-29 13:01 | 43f109e | DeepSeek Harness | 源码命名空间迁移 | 将 Java 源码中的 jakarta.servlet 引用迁回 javax.servlet | 批量替换 Servlet、Filter、Listener 导入并检查编译 | 采纳 |
| 5 | 2026-11-29 13:01 | a99c5b8 | DeepSeek Harness | JSP 标签库迁移 | 将 JSP 页面从 Jakarta JSTL 迁回 JSTL 1.2 URI | 修改 JSP taglib 声明并检查页面 | 采纳 |
| 6 | 2026-11-29 13:01 | bcd0e00 | DeepSeek Harness | 文档同步技术栈 | README 补充 JavaEE8、Tomcat 9 的部署与排错说明 | 更新 README 环境说明和常见问题 | 采纳 |
| 7 | 2026-11-29 13:03 | 8887ac1 | DeepSeek Harness | 环境要求统一 | 环境要求改为 JDK 8/11 和 Tomcat 9 | 修改 README 的环境章节 | 采纳 |
| 8 | 2026-11-29 13:32 | 2b4cb06 | DeepSeek Harness | 补充独立部署文档 | 新增 DEPLOY.md，记录从零部署到 Tomcat 9 的完整步骤 | 新增部署文档，覆盖数据库、构建、部署和验证 | 采纳 |
| 9 | 2026-11-29 13:47 | 2497fd7 | DeepSeek Harness | 增加健康检查 | 新增 /health 接口，并让登录过滤器放行健康检查 | 新增 HealthServlet、数据库连通性检查和白名单配置 | 采纳 |
| 10 | 2026-11-29 13:47 | 0dc6d65 | DeepSeek Harness | 容器部署配置支持 | 数据库连接支持 SHOP_DB_URL、SHOP_DB_USERNAME、SHOP_DB_PASSWORD 环境变量覆盖 | 修改 Db 配置读取逻辑，保留 db.properties 回退 | 采纳 |
| 11 | 2026-11-29 13:47 | d0b9cd5 | DeepSeek Harness | 增加一键启动 | 新增 Tomcat 9 镜像和 MySQL 8 的 Docker Compose 配置 | 新增 Dockerfile、docker-compose.yml 和健康检查 | 采纳，密码配置在交付检查时改为必须由环境变量提供 |
| 12 | 2026-11-29 13:47 | 052d187 | DeepSeek Harness | 部署后冒烟检查 | 新增部署后自动检查健康检查和主要页面的脚本 | 新增 scripts/smoke.sh | 采纳 |
| 13 | 2026-11-29 13:47 | 18454dc | DeepSeek Harness | 部署文档完善 | 补充健康检查、Compose 启动和 F1–F5 故障分支 | 扩充 DEPLOY.md | 采纳 |
| 14 | 2026-11-29 13:47 | 1241197 | DeepSeek Harness | README 部署入口 | 在 README 中增加部署入口和部署说明 | 更新 README 部署说明 | 采纳 |
| 15 | 2026-11-29 13:53 | 2a3dda8 | DeepSeek Harness | 报表导出 | 收支列表按当前筛选条件导出 CSV，字段带 UTF-8 BOM 方便 Excel 打开 | 增加 TransactionServlet 的 export 分支和下载响应头 | 采纳 |
| 16 | 2026-12-01 14:15 | febcdf1 | DeepSeek Harness | 归档课程实验报告 | 将桌面上的 JavaEE 实验一至八报告放入仓库 | 新增 docs/实验报告/ 系列文件 | 采纳；后续按用户要求删除，见第 20 条 |
| 17 | 2026-12-23 08:50 | b28bd00 | DeepSeek Harness | 编写需求文档 | 依据项目和同类小型店铺系统编写需求规格说明书与用例模型，内容不照抄成品，不要求渲染，语言不要过于 AI 化，放到桌面 | 生成需求规格说明书.docx，包含功能清单、非功能需求、验收标准和用例模型 | 采纳；交付检查阶段未修改需求说明书 |
| 18 | 2026-12-23 09:16 | 6199f2b | DeepSeek Harness | 修复模拟流水并更换数据 | 重新初始化数据库并更换演示数据；没有登录的日期也要补齐收入和支出，不能只生成访问当天的数据 | 修改 DailyActivityService 补齐缺失日期，修改 SeedData 重新生成 90 天数据和 16 个商品；验证 2026-09-25 至 2026-12-23 数据完整 | 采纳 |
| 19 | 2026-12-23 09:23 | 621b776 | DeepSeek Harness | 更新预览截图 | 更新 README 中的界面预览截图，保持与实际页面一致 | 替换 docs/screenshots 下的总览和手机端截图 | 采纳 |
| 20 | 2026-12-23 13:02 | feadea8 | DeepSeek Harness | 清理仓库中的实验报告 | 删除仓库里实验报告的部分，其它不动 | 删除 docs/实验报告/ 下 8 个报告和对应 README 引用 | 采纳 |
| 21 | 2026-12-23 13:39 | bb4517c | DeepSeek Harness | 编写设计文档 | 依据当前代码编写架构设计说明书（分层图、模块图、部署图、ADR）、数据库设计说明书和接口清单；要求文案与代码一致，语言不要过于 AI 化 | 生成 3 份 docx，包含架构图和 ADR、7 张表的字段与约束、全部 Servlet 地址与错误处理说明 | 采纳；交付检查时同步 db 初始化脚本路径，详见第 23 条 |
| 22 | 2026-12-23 14:10 | e811be7 | DeepSeek Harness | 编写测试文档 | 编写测试用例集、测试报告、缺陷登记与回归记录，覆盖主要业务路径和异常路径，放到桌面 | 生成 3 份 docx 和 62 条自动化测试用例；记录 58 条通过、4 条失败及 BUG-001～003，回归 3 项通过 | 采纳 |
| 23 | 2026-12-23 20:42 | 91dc049 | DeepSeek Harness | 按交付检查表补齐仓库材料 | 把检查表中剩下的部分在仓库里改好，其它不动；README 题目与抽题编号先不管 | 新增 db/01_create_database.sql、db/02_schema.sql、db/03_init_data.sql、db/init.sh；补充 AI_LOG.md；扩充 .gitignore；README、DEPLOY 同步目录、克隆地址、初始化步骤和 AI 声明；设计文档的数据库初始化路径同步到 db/ 新脚本；compose 移除默认密码 | 采纳；db 脚本已在临时库验证导入与重复执行跳过逻辑 |
| 24 | 2026-12-23 20:45 | 本次提交 | DeepSeek Harness | 删除 README 中不再需要的部署验证小节 | 项目不再要求部署验证，把 README 中该小节删掉 | 移除 README 中该小节并同步更新 AI_LOG | 采纳 |

## 提交记录核对

- 截至本次提交，`main` 分支共有 **24** 次提交（`git rev-list --count HEAD`），与本表 24 条一一对应。
- 第 1–23 条的提交哈希、时间和提交说明与 `git log` 一致；第 24 条为本次提交，提交后可通过 `git log -1 --oneline` 查看实际哈希。
- 早期提交 febcdf1 曾加入实验报告，后由 feadea8 删除；本表按实际历史保留这两条，没有删改历史记录。
