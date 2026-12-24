<script setup>
import { ref, computed, watch } from "vue";
import { useRoute } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { api, state, load } from "./data";
const kind = useRoute().params.kind;
// 每组配置依次为字段名、列标题、下拉列表来源、表格中的关联名称
const cls = ["classId", "班级", "classes", "className"];
const configs = {
  major: ["专业", ["name", "专业名称"]],
  classes: [
    "班级",
    ["name", "班级名称"],
    ["majorId", "所属专业", "major", "majorName"],
    ["yearNo", "入学年份"],
  ],
  student: [
    "学生",
    ["username", "学号"],
    ["name", "姓名"],
    ["gender", "性别", ["男", "女"]],
    cls,
  ],
  teacher: ["教师", ["username", "工号"], ["name", "姓名"], ["title", "职称"]],
  course: [
    "课程",
    ["code", "课程编号"],
    ["name", "课程名称"],
    ["credit", "学分"],
  ],
  tasks: [
    "教学安排",
    ["semester", "学期"],
    cls,
    ["courseId", "课程", "course", "courseName"],
    ["teacherId", "教师", "teacher", "teacherName"],
  ],
};
const [title, ...fields] = configs[kind];
const keyword = ref(""),
  classId = ref(""),
  page = ref(1),
  visible = ref(false),
  busy = ref(false),
  form = ref({});
const rows = computed(() =>
  (kind === "tasks" ? state.tasks : state.school[kind] || []).filter(
    (row) =>
      (!classId.value || row.classId === classId.value) &&
      fields.some(([k, , , v]) =>
        String(row[v || k])
          .toLowerCase()
          .includes(keyword.value.toLowerCase()),
      ),
  ),
);
watch([keyword, classId], () => (page.value = 1));
function edit(row) {
  form.value = row
    ? { ...row }
    : kind === "tasks"
      ? { semester: "2026-2027-1" }
      : {};
  visible.value = true;
}
async function save() {
  if (fields.some(([k]) => !String(form.value[k] ?? "").trim()))
    return ElMessage.warning("请填写完整信息");
  busy.value = true;
  try {
    await api.post("/admin/" + kind, form.value);
    visible.value = false;
    ElMessage.success("保存成功");
    await load();
  } finally {
    busy.value = false;
  }
}
async function remove(row) {
  if (
    !(await ElMessageBox.confirm(
      "确定删除该记录？关联的登录账号将一起删除。",
      "删除确认",
      { type: "warning" },
    ).catch(() => false))
  )
    return;
  await api.delete("/admin/" + kind + "/" + row.id);
  await load();
  page.value = Math.max(
    1,
    Math.min(page.value, Math.ceil(rows.value.length / 10)),
  );
  ElMessage.success("删除成功");
}
</script>
<template>
  <section>
    <div class="bar">
      <el-input v-model.trim="keyword" placeholder="输入关键词查询" clearable />
      <el-select
        v-if="['student', 'tasks'].includes(kind)"
        v-model="classId"
        placeholder="全部班级"
        clearable
      >
        <el-option
          v-for="c in state.school.classes"
          :key="c.id"
          :label="c.name"
          :value="c.id"
      /></el-select>
      <el-button
        @click="
          keyword = '';
          classId = '';
        "
        >重置</el-button
      >
      <span class="spacer"></span
      ><el-button type="primary" @click="edit()">添加{{ title }}</el-button>
    </div>
    <el-table :data="rows.slice((page - 1) * 10, page * 10)" stripe>
      <el-table-column
        type="index"
        label="序号"
        width="70"
        :index="(page - 1) * 10 + 1"
      />
      <el-table-column
        v-for="[k, label, , v] in fields"
        :key="k"
        :prop="v || k"
        :label="label"
        min-width="135"
      />
      <el-table-column v-if="kind === 'tasks'" label="成绩状态" width="98"
        ><template #default="{ row }">{{
          row.published ? "已发布" : "未发布"
        }}</template></el-table-column
      >
      <el-table-column label="操作" width="130" fixed="right"
        ><template #default="{ row }">
          <el-button
            type="primary"
            link
            :disabled="!!row.published"
            @click="edit(row)"
            >修改</el-button
          >
          <el-button
            type="danger"
            link
            :disabled="!!row.published"
            @click="remove(row)"
            >删除</el-button
          >
        </template></el-table-column
      ></el-table
    >
    <el-pagination
      layout="total,prev,pager,next"
      :pager-count="5"
      v-model:current-page="page"
      :page-size="10"
      :total="rows.length"
    />
  </section>
  <el-dialog
    v-model="visible"
    :title="(form.id ? '修改' : '添加') + title"
    width="min(440px,94vw)"
  >
    <el-form label-width="88px" @submit.prevent="save">
      <el-form-item
        v-for="[k, label, source] in fields"
        :key="k"
        :label="label"
        required
      >
        <el-select v-if="source" v-model="form[k]" filterable>
          <el-option
            v-for="c in Array.isArray(source) ? source : state.school[source]"
            :key="c.id || c"
            :label="c.name || c"
            :value="c.id || c"
          />
        </el-select>
        <el-input
          v-else
          v-model.trim="form[k]"
          :disabled="!!form.id && k === 'username'"
          :placeholder="'请输入' + label"
        />
      </el-form-item>
      <small v-if="!form.id && ['student', 'teacher'].includes(kind)"
        >保存后自动创建登录账号，初始密码为 123456。</small
      >
    </el-form>
    <template #footer
      ><el-button @click="visible = false">取消</el-button
      ><el-button type="primary" :loading="busy" @click="save"
        >保存</el-button
      ></template
    >
  </el-dialog>
</template>
