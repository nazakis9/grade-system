<script setup>
import { computed, ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Reading,
  Menu,
  House,
  School,
  Collection,
  User,
  UserFilled,
  Calendar,
  DataAnalysis,
  Document,
  Notebook,
  Avatar,
  SwitchButton,
  Expand,
} from "@element-plus/icons-vue";
import { api, state, roles, load, clear } from "./data";
const router = useRouter(),
  route = useRoute();
const busy = ref(false),
  ready = ref(false),
  open = ref(false);
const form = ref({ username: "", password: "" });
const menu = computed(() => {
  let admin = state.user?.role === "admin";
  return [
    ["home", "系统首页", House],
    ...(admin
      ? [
          ["major", "专业管理", School],
          ["classes", "班级管理", Menu],
          ["student", "学生管理", User],
          ["teacher", "教师管理", UserFilled],
          ["course", "课程管理", Collection],
          ["tasks", "教学安排", Calendar],
        ]
      : [["mine", "我的课程", Notebook]]),
    [
      "scores",
      state.user?.role === "teacher" ? "成绩录入" : "成绩查询",
      Document,
    ],
    ["stats", "成绩统计", DataAnalysis],
    ["profile", "个人信息", Avatar],
  ];
});
const current = computed(() =>
  menu.value.find((item) => "/" + item[0] === route.path),
);
async function login() {
  if (busy.value) return;
  busy.value = true;
  try {
    const u = await api.post("/login", form.value);
    await router.replace("/home");
    state.user = u;
    form.value.password = "";
    await load();
  } catch {
    // 接口失败时由 Axios 统一显示提示。
  } finally {
    busy.value = false;
  }
}
async function logout() {
  await api.post("/logout");
  clear();
  open.value = false;
  router.replace("/home");
}
onMounted(async () => {
  try {
    state.user = await api.get("/me");
    await load();
  } catch {
    clear();
  } finally {
    ready.value = true;
  }
});
</script>
<template>
  <div v-if="!ready" v-loading="true" style="height: 100vh"></div>
  <div v-else-if="!state.user" class="login">
    <form class="box" @submit.prevent="login">
      <div class="brand">
        <el-icon><Reading /></el-icon>大学成绩管理系统
      </div>
      <label>账号</label
      ><el-input
        v-model.trim="form.username"
        size="large"
        placeholder="请输入学号、工号或管理员账号"
        autocomplete="username"
      />
      <label>密码</label
      ><el-input
        v-model="form.password"
        type="password"
        show-password
        size="large"
        placeholder="请输入密码"
        autocomplete="current-password"
      />
      <el-button
        type="primary"
        native-type="submit"
        size="large"
        :disabled="!form.username || !form.password"
        :loading="busy"
        >登录</el-button
      >
      <small>账号由教务管理员统一分配</small>
    </form>
  </div>
  <template v-else>
    <header>
      <el-icon class="toggle" @click="open = !open"><Expand /></el-icon>
      <div class="brand">
        <el-icon><Reading /></el-icon>大学成绩管理系统
      </div>
      <span class="spacer"></span
      ><span class="role">{{ roles[state.user.role] }}</span>
      <button @click="router.push('/profile')">{{ state.user.name }}</button>
      <button @click="logout">
        <el-icon><SwitchButton /></el-icon>退出
      </button>
    </header>
    <div class="mask" v-if="open" @click="open = false"></div>
    <aside :class="{ open }">
      <el-menu router :default-active="route.path" @select="open = false"
        ><el-menu-item
          v-for="[key, text, icon] in menu"
          :index="'/' + key"
          :key="key"
          ><el-icon><component :is="icon" /></el-icon>{{ text }}</el-menu-item
        ></el-menu
      >
    </aside>
    <main v-if="current">
      <h1>{{ current[1] }}</h1>
      <router-view :key="route.fullPath" />
    </main>
    <main v-else><router-link to="/home">返回首页</router-link></main>
  </template>
</template>
