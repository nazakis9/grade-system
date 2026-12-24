<script setup>
import { state, roles, api, clear } from "./data";
import { ref } from "vue";
import { ElMessage } from "element-plus";
const oldPwd = ref(""),
  newPwd = ref(""),
  confirm = ref("");
async function save() {
  if (newPwd.value !== confirm.value)
    return ElMessage.warning("两次密码不一致");
  await api.post("/password", { oldPwd: oldPwd.value, newPwd: newPwd.value });
  clear();
  ElMessage.success("密码已修改，请重新登录");
}
</script>
<template>
  <section>
    <h2>{{ state.user.name }} · {{ roles[state.user.role] }}</h2>
    <p>登录账号　{{ state.user.username }}</p>
    <p>身份信息　{{ state.user.info }}</p>
    <el-divider />
    <h2>修改密码</h2>
    <el-form label-width="86px" style="max-width: 420px" @submit.prevent="save">
      <el-form-item label="原密码"
        ><el-input v-model="oldPwd" show-password type="password"
      /></el-form-item>
      <el-form-item label="新密码"
        ><el-input
          v-model="newPwd"
          placeholder="6 至 20 位"
          show-password
          type="password"
      /></el-form-item>
      <el-form-item label="再次输入"
        ><el-input v-model="confirm" show-password type="password"
      /></el-form-item>
      <el-form-item
        ><el-button type="primary" native-type="submit"
          >确认修改</el-button
        ></el-form-item
      ></el-form
    >
  </section>
</template>
