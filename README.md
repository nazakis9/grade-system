# 大学成绩管理系统

Java Web 课程设计，使用 Spring Boot 4、MyBatis、Vue 3 和 MySQL 8.0。

管理员维护师生信息并安排课程，教师按班级录入、发布和导出成绩，学生按学期查询个人成绩、学分和绩点。

项目地址 https://github.com/nazakis9/grade-system

## 运行

启动 Docker Desktop，在包含 `docker-compose.yml` 的目录下执行以下命令。首次构建需要联网。

```sh
docker compose up -d --build
docker compose ps
```

等数据库初始化和后端启动完成，在浏览器打开 http://127.0.0.1:8088/ 。

| 角色 | 测试账号 | 初始密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 教师 | T001 | 123456 |
| 学生 | 202401001 | 123456 |

使用 `docker compose stop` 停止服务，下次使用 `docker compose start` 启动。

## 数据库

`database/grade_system.sql` 包含建表语句和测试数据。MySQL 首次启动时自动导入一次，数据保存在 `grade_data` 卷中，无需手动导入。测试数据仅用于本地运行。

系统有 3 个专业、6 个班级、180 名学生、12 名教师和 12 门课程。两个学期共安排 60 项教学任务，包含 1800 条成绩记录。

## 成绩录入

教师 T001 在软工2401班的 Java Web 应用课程中可以录入成绩。总评按平时成绩的 40% 和期末成绩的 60% 计算。保存草稿后可以修改，发布后学生才能看到分数。
