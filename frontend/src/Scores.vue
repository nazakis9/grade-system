<script setup>
import { computed, ref, watch, defineAsyncComponent } from "vue";
import { useRoute, onBeforeRouteLeave } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { api, state, summary, published, load, point } from "./data";
const Charts = defineAsyncComponent(() => import("./Charts.vue"));
const route = useRoute(),
  kind = route.params.kind;
const student = state.user.role === "student",
  stats = kind === "stats",
  mine = kind === "mine";
const term = ref(""),
  group = ref(""),
  name = ref(""),
  busy = ref(false),
  dirty = ref(false);
const rows = ref([]),
  selected = ref(Number(route.query.id) || null);
const tasks = computed(() =>
  state.tasks.filter(
    (t) =>
      (!term.value || t.semester === term.value) &&
      (!group.value || t.classId === group.value),
  ),
);
const task = computed(
  () => tasks.value.find((t) => t.id === selected.value) || tasks.value[0],
);
const writable = computed(
  () => state.user.role === "teacher" && !task.value?.published && !stats,
);
const grades = computed(() =>
  student
    ? published.value.filter((t) => !term.value || t.semester === term.value)
    : rows.value,
);
const info = computed(() => summary(grades.value));
const visible = computed(() =>
  grades.value.filter(
    (r) => !name.value || (r.name + r.username).includes(name.value),
  ),
);
const cards = computed(() => {
  const s = info.value;
  return student
    ? {
        平均成绩: s.avg,
        平均绩点: s.gpa,
        获得学分: s.earned,
        不及格课程: s.n - s.passed,
      }
    : { 平均分: s.avg, 最高分: s.max, 最低分: s.min, 及格率: s.rate };
});
async function read() {
  const id = task.value?.id;
  rows.value = [];
  name.value = "";
  if (!student && !mine && id) {
    const list = await api.get("/tasks/" + id);
    if (id === task.value?.id) rows.value = list;
  }
}
watch(() => task.value?.id, read, { immediate: true });
if (student && task.value && route.query.id) term.value = task.value.semester;
onBeforeRouteLeave(
  () => !dirty.value || window.confirm("尚未保存本次修改，确定离开？"),
);
function update(row) {
  row.total =
    row.usual == null || row.exam == null
      ? null
      : (row.usual * 4 + row.exam * 6) / 10;
  dirty.value = true;
}
async function save(publish) {
  if (!rows.value.length || busy.value) return;
  if (publish && rows.value.some((r) => r.usual == null || r.exam == null))
    return ElMessage.warning("请先补齐全班成绩");
  if (
    publish &&
    !(await ElMessageBox.confirm(
      "发布后全班学生可查询本人成绩，教师将不能修改。",
      "确认发布",
      { confirmButtonText: "确认发布" },
    ).catch(() => false))
  )
    return;
  busy.value = true;
  const id = task.value.id;
  try {
    await api.post(
      "/tasks/" + id + "?publish=" + publish,
      rows.value.map(({ studentId, usual, exam }) => ({
        studentId,
        usual,
        exam,
      })),
    );
    dirty.value = false;
    selected.value = id;
    await load();
    await read();
    ElMessage.success(publish ? "成绩已发布" : "已保存成绩");
  } finally {
    busy.value = false;
  }
}
</script>
<template>
  <section>
    <div class="bar">
      <el-select
        v-model="term"
        clearable
        placeholder="全部学期"
        :disabled="dirty || busy"
        ><el-option
          v-for="t in new Set(state.tasks.map((x) => x.semester))"
          :key="t"
          :value="t"
      /></el-select>
      <template v-if="!mine && !student">
        <el-select
          v-model="group"
          clearable
          placeholder="全部班级"
          :disabled="dirty || busy"
          ><el-option
            v-for="c in [
              ...new Map(state.tasks.map((t) => [t.classId, t])).values(),
            ]"
            :key="c.classId"
            :value="c.classId"
            :label="c.className"
        /></el-select>
        <el-select
          class="wide"
          :model-value="task?.id"
          @update:model-value="selected = $event"
          filterable
          :disabled="dirty || busy"
          placeholder="选择课程"
        >
          <el-option
            v-for="t in tasks"
            :key="t.id"
            :value="t.id"
            :label="t.courseName + ' · ' + t.className + ' · ' + t.semester"
        /></el-select>
        <el-button
          v-if="dirty"
          @click="
            dirty = false;
            read();
          "
          :disabled="busy"
          >撤销修改</el-button
        >
      </template>
    </div>
    <el-table v-if="mine" :data="tasks">
      <el-table-column
        prop="courseName"
        label="课程名称"
        min-width="160"
      /><el-table-column
        prop="credit"
        label="学分"
        width="70"
      /><el-table-column
        prop="semester"
        label="学期"
        min-width="136"
      /><el-table-column
        prop="className"
        label="班级"
        min-width="120"
      /><el-table-column prop="teacherName" label="教师" width="105" />
      <el-table-column label="状态" width="98"
        ><template #default="{ row }">{{
          row.published ? "已发布" : "未发布"
        }}</template></el-table-column
      >
      <el-table-column label="操作" fixed="right" width="100"
        ><template #default="{ row }"
          ><el-button
            link
            type="primary"
            :disabled="student && !row.published"
            @click="$router.push('/scores?id=' + row.id)"
            >{{
              !student && !row.published ? "录入成绩" : "查看成绩"
            }}</el-button
          ></template
        ></el-table-column
      >
    </el-table>
    <div v-else-if="!student && task" class="line">
      <strong>{{ task.courseName }} · {{ task.className }}</strong
      ><span>任课教师　{{ task.teacherName }}</span
      ><el-tag :type="task.published ? 'success' : 'warning'">{{
        task.published ? "已发布" : "未发布"
      }}</el-tag>
      <span>已录入 {{ info.n }} / {{ rows.length }}</span>
    </div>
    <small v-else-if="student"
      >仅显示已发布的个人成绩。平均绩点按课程学分加权计算。</small
    >
  </section>
  <template v-if="!mine">
    <template v-if="stats">
      <div class="cards">
        <div v-for="(v, k) in cards" :key="k">
          {{ k }}<b>{{ v }}</b>
        </div>
      </div>
      <Charts v-if="info.n" :rows="grades" />
      <section v-else><el-empty description="暂无完整成绩" /></section>
    </template>
    <section v-if="!stats || student">
      <div class="bar" v-if="!student && task">
        <el-input
          v-model.trim="name"
          placeholder="按学号或姓名查询"
          clearable
        />
        <span class="spacer"></span>
        <template v-if="writable"
          ><el-button type="primary" :disabled="busy" @click="save(false)"
            >保存成绩</el-button
          ><el-button type="success" :disabled="busy" @click="save(true)"
            >发布成绩</el-button
          ></template
        >
        <a :href="'/api/tasks/' + task.id + '/excel'" v-if="!dirty"
          ><el-button>导出 Excel</el-button></a
        >
      </div>
      <h2 v-if="stats">课程明细</h2>
      <el-table :data="visible" stripe :max-height="student ? undefined : 540">
        <template v-if="student"
          ><el-table-column
            prop="semester"
            label="学期"
            min-width="130" /><el-table-column
            prop="courseName"
            label="课程"
            min-width="160" /><el-table-column
            prop="credit"
            label="学分"
            width="70"
        /></template>
        <template v-else
          ><el-table-column
            prop="username"
            label="学号"
            min-width="126" /><el-table-column
            prop="name"
            label="姓名"
            min-width="92"
        /></template>
        <el-table-column
          v-for="[key, label] in [
            ['usual', '平时成绩 (40%)'],
            ['exam', '期末成绩 (60%)'],
          ]"
          :key="key"
          :label="label"
          min-width="150"
        >
          <template #default="{ row }"
            ><el-input-number
              v-if="writable"
              v-model="row[key]"
              :disabled="busy"
              :min="0"
              :max="100"
              :precision="0"
              :controls="false"
              style="width: 105px"
              @change="update(row)"
            /><span v-else>{{ row[key] ?? "—" }}</span></template
          ></el-table-column
        >
        <el-table-column label="总评成绩" min-width="104"
          ><template #default="{ row }"
            ><strong :class="{ fail: row.total != null && row.total < 60 }">{{
              row.total ?? "—"
            }}</strong></template
          ></el-table-column
        >
        <el-table-column v-if="student" label="绩点" width="70"
          ><template #default="{ row }">{{
            point(row.total).toFixed(1)
          }}</template></el-table-column
        >
      </el-table>
    </section>
  </template>
</template>
