import { createApp } from "vue";
import { createRouter, createWebHashHistory } from "vue-router";
import ElementPlus from "element-plus";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import "element-plus/dist/index.css";
import "./style.css";
import App from "./App.vue";
import School from "./School.vue";
import Scores from "./Scores.vue";
import Home from "./Home.vue";
import Profile from "./Profile.vue";
const routes = [
  { path: "/", redirect: "/home" },
  { path: "/home", component: Home },
  { path: "/profile", component: Profile },
  {
    path: "/:kind(major|classes|teacher|student|course|tasks)",
    component: School,
  },
  { path: "/:kind(mine|scores|stats)", component: Scores },
  { path: "/:pathMatch(.*)*", redirect: "/home" },
];
const router = createRouter({ history: createWebHashHistory(), routes });
createApp(App).use(router).use(ElementPlus, { locale: zhCn }).mount("#app");
