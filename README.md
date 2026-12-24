# 大学成绩管理系统

Java Web 课程设计。管理员统一分配学号和工号，按行政班开课，教师录入并发布成绩，学生查询个人成绩和绩点。所有演示数据均为虚构，仅供本机演示。

## 通过 Docker 运行

准备好支持 Linux 容器的 Docker Desktop，等待引擎启动。首次构建需要联网。在项目根目录依次运行以下命令。

```sh
docker version
docker compose config -q
docker compose up -d --build
docker compose ps
```

Windows 也可双击“启动演示.cmd”。浏览器打开 [本机系统](http://127.0.0.1:8088)。启动时数据库先初始化，随后后端启动。如浏览器提示 502，等待十几秒再刷新并检查 `docker compose logs --tail=60 api db`。

| 身份 | 账号 | 初始密码 |
| --- | --- | --- |
| 教务管理员 | admin | 123456 |
| 教师 | T001 | 123456 |
| 学生 | 202401001 | 123456 |

1. 管理员进入“教学安排”，查看 2026-2027-1 学期软工2401班的 Java Web 应用课程。
2. 教师 T001 在“成绩录入”选择该班。学生 202401001 的平时和期末分改为 85、90 后，总评为 88。先保存，导出 Excel，确认无误再发布。发布后锁定。
3. 退出后用学生账号登录，从“成绩查询”查看结果，再到“成绩统计”查看个人平均绩点。若另开浏览器同时登录，应使用独立的隐私窗口并在发布后刷新。
4. 若任务 51 已发布，用同一教师在软工2402班继续演示，学生改用 202401031。若需保留现场数据，使用管理员新建另一学期的教学任务。

暂停用 `docker compose stop`，之后用 `docker compose start`。初次拉取成功后可提前启动并检查容器，再到现场演示。MySQL 端口不对外发布，数据保存在 grade_data 卷中。初始化脚本只在空卷运行。请勿删除已有数据卷。

默认只绑定本机 8088 端口，可在首次启动前在项目根目录的 .env 中设置 WEB_PORT 和 DB_PASSWORD。修改端口后请按新地址手动访问。示例账号和默认数据库密码仅用于本机课程演示，勿用于公网服务。

## 不使用 Docker 时的开发步骤

需要 JDK 21、Node.js 24、MySQL 8.0。后端为 Spring Boot 4.0.3、MyBatis 和 Apache POI，前端为 Vue 3、Element Plus、Axios 与 ECharts。

1. 在 MySQL 中新建空库 grade_system，字符集为 utf8mb4。创建专用用户并授予该库权限。使用 Workbench 选中此库，打开 database/grade_system.sql 执行一次。该文件已含建表语句，不要重复执行 schema.sql。generate.py 仅用于重新生成模拟数据，依赖 bcrypt。
2. 设置 JAVA_HOME 为 JDK 21。在 PowerShell 中进入 backend，按实际配置设置环境变量，启动后端。首次使用 Maven Wrapper 需要联网。

```powershell
$env:DB_HOST="127.0.0.1"
$env:DB_PORT="3306"
$env:DB_USER="grade"
$env:DB_PASSWORD="替换为本机数据库密码"
.\mvnw.cmd spring-boot:run
```

3. 另开终端进入 frontend，运行 `npm ci` 和 `npm run dev`，打开终端显示的链接。Vite 会将 /api 转发至本机 8080。执行 `npm run build` 可以得到 dist。
4. Windows 的 IDEA 可以直接打开 backend/pom.xml 导入 Maven 工程，项目 SDK 选择 21，运行 GradeApplication，运行配置中填入数据库变量。不要把密码提交到仓库。

## 文件与规则

- backend/src/main/java/edu/grade 下按账号、教务、成绩分为三组 Controller、Service、Mapper。GradeApplication 中配置会话检查，Errors 统一返回常见错误。
- frontend/src 中的 School.vue 处理基础资料，Scores.vue 处理成绩，Charts.vue 绘图，data.js 负责接口与统计。
- database 中有 3 个专业、6 个班、180 名学生、12 名教师、12 门课。两个学期共 60 个教学任务，50 个已发布，6 个已保存，4 个未填，共 1800 行成绩。
- 平时成绩 40%，期末成绩 60%，生成列自动计算总评。总评达到 60、70、80、90 的绩点分别为 1、2、3、4，低于 60 为 0。平均绩点按已发布课程学分加权。零分参加计算，空白代表未录入。
- 成绩导出仅允许教务管理员和对应教师操作。学生只能查询本人的已发布成绩。教学任务有成绩后不可随意删除或变更。当前按行政班授课，未实现跨班选课、申诉及重修管理。

## 验收检查

| 操作 | 预期 |
| --- | --- |
| 未登录访问 /api/tasks | 401 |
| 学生读取全班成绩或教师查看他人的教学任务名单 | 403 |
| 成绩为 101，或成绩不全却尝试发布 | 拒绝写入 |
| 平时 85、期末 90，暂存后查询 | 教师见 88 分，学生看不到草稿 |
| 发布后学生重新登录 | 看到 88 分 |
| 再次修改已发布成绩 | 拒绝写入 |
| 教师导出软工2401成绩 | 30 条学生记录及表头 |
| 容器停止再启动 | 成绩保留 |
