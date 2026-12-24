<script setup>
import { computed } from "vue";
import { state, summary, published } from "./data";
import { useRouter } from "vue-router";
const router = useRouter();
const role = state.user.role;
const cards = computed(() => {
  const d = state.school,
    t = state.tasks,
    s = summary(published.value);
  if (role === "admin")
    return {
      学生人数: d.student?.length,
      教师人数: d.teacher?.length,
      班级数量: d.classes?.length,
      课程数量: d.course?.length,
    };
  if (role === "teacher")
    return {
      授课任务: t.length,
      授课学生: [
        ...new Map(t.map((r) => [r.classId, r.classSize])).values(),
      ].reduce((total, n) => total + n, 0),
      待发布: t.filter((r) => !r.published).length,
      已发布: t.filter((r) => r.published).length,
    };
  return {
    已修课程: s.n,
    已获学分: s.earned,
    平均绩点: s.gpa,
    不及格课程: s.n - s.passed,
  };
});
</script>
<template>
  <div class="cards">
    <div v-for="(v, k) in cards" :key="k">
      {{ k }}<b>{{ v ?? 0 }}</b>
    </div>
  </div>
  <section>
    <div class="bar">
      <h2>{{ role === "admin" ? "近期教学安排" : "我的课程" }}</h2>
      <span class="spacer"></span
      ><el-button
        link
        type="primary"
        @click="router.push(role === 'admin' ? '/tasks' : '/mine')"
        >查看全部 →</el-button
      >
    </div>
    <el-table :data="state.tasks.slice(0, 7)">
      <el-table-column prop="courseName" label="课程" min-width="158" />
      <el-table-column prop="semester" label="学期" min-width="140" />
      <el-table-column prop="className" label="班级" min-width="130" />
      <el-table-column prop="teacherName" label="任课教师" min-width="105" />
      <el-table-column label="成绩状态" min-width="105"
        ><template #default="{ row }"
          ><el-tag :type="row.published ? 'success' : 'warning'">{{
            row.published ? "已发布" : "未发布"
          }}</el-tag></template
        ></el-table-column
      >
      <el-table-column label="操作" width="100" fixed="right"
        ><template #default="{ row }"
          ><el-button
            link
            type="primary"
            :disabled="role === 'student' && !row.published"
            @click="router.push('/scores?id=' + row.id)"
            >{{
              role === "teacher" && !row.published ? "录入成绩" : "查看成绩"
            }}</el-button
          ></template
        ></el-table-column
      >
    </el-table>
  </section>
</template>
