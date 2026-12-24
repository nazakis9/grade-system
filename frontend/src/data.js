import axios from "axios";
import { reactive, computed } from "vue";
import { ElMessage } from "element-plus";
export const state = reactive({ user: null, school: {}, tasks: [] });
export const roles = { admin: "管理员", teacher: "教师", student: "学生" };
export const api = axios.create({
  baseURL: "/api",
  headers: { "X-Client": "grade-ui" },
  timeout: 15000,
});
api.interceptors.response.use(
  (r) => r.data,
  (e) => {
    if (e.response?.status === 401) clear();
    else
      ElMessage.error(
        e.response?.data?.message || "操作失败，请检查输入或服务状态",
      );
    return Promise.reject(e);
  },
);
export function clear() {
  state.user = null;
  state.school = {};
  state.tasks = [];
}
export async function load() {
  const user = state.user;
  const tasks = await api.get("/tasks");
  const school = user.role === "admin" ? await api.get("/admin") : {};
  if (user === state.user) {
    state.tasks = tasks;
    state.school = school;
  }
}
export const published = computed(() =>
  state.tasks.filter((t) => t.published && t.total != null),
);
export function point(n) {
  return n >= 90 ? 4 : n >= 80 ? 3 : n >= 70 ? 2 : n >= 60 ? 1 : 0;
}
export function summary(rows) {
  const values = rows.filter((r) => r.total != null).map((r) => r.total);
  const n = values.length;
  const passed = values.filter((v) => v >= 60).length;
  const credits = rows.reduce((s, r) => s + r.credit, 0);
  return {
    n,
    passed,
    rate: n ? ((100 * passed) / n).toFixed(1) + "%" : "—",
    avg: n ? (values.reduce((a, b) => a + b, 0) / n).toFixed(1) : "—",
    max: n ? Math.max(...values) : "—",
    min: n ? Math.min(...values) : "—",
    earned: rows.reduce((s, r) => (r.total >= 60 ? s + r.credit : s), 0),
    gpa: credits
      ? (
          rows.reduce((s, r) => s + r.credit * point(r.total), 0) / credits
        ).toFixed(2)
      : "—",
  };
}
