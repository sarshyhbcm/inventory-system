<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <span class="circle c1"></span>
      <span class="circle c2"></span>
      <span class="circle c3"></span>
    </div>

    <!-- 登录卡片：左品牌 / 右表单 -->
    <div class="login-card">
      <div class="brand-panel">
        <div class="brand-content">
          <div class="brand-logo">
            <el-icon :size="40" color="#fff"><Box /></el-icon>
          </div>
          <h1 class="brand-title">进销存管理系统</h1>
          <p class="brand-subtitle">采购 · 销售 · 库存 · 一站式管理</p>
          <ul class="brand-features">
            <li><el-icon><CircleCheckFilled /></el-icon>商品与供应商全流程管理</li>
            <li><el-icon><CircleCheckFilled /></el-icon>采购申请 / 订单 / 退货业务闭环</li>
            <li><el-icon><CircleCheckFilled /></el-icon>销售收款与支付宝沙箱支付</li>
            <li><el-icon><CircleCheckFilled /></el-icon>经营数据看板实时统计</li>
          </ul>
        </div>
      </div>

      <div class="form-panel">
        <el-form
            class="login-form"
            :model="loginModel"
            ref="form"
            :rules="rules"
            :inline="false"
            size="large"
        >
          <h2 class="form-title">欢迎登录</h2>
          <p class="form-subtitle">请输入您的账号信息</p>

          <el-form-item prop="username">
            <el-input
                v-model="loginModel.username"
                placeholder="请输入账户"
                :prefix-icon="User"
                clearable
            ></el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
                v-model="loginModel.password"
                placeholder="请输入密码"
                type="password"
                :prefix-icon="Lock"
                show-password
                @keyup.enter="commit"
            ></el-input>
          </el-form-item>

          <el-form-item prop="code">
            <div class="code-row">
              <el-input
                  v-model="loginModel.code"
                  placeholder="请输入验证码"
                  :prefix-icon="Key"
                  @keyup.enter="commit"
              ></el-input>
              <img class="code-img" @click="getImg" :src="imgsrc" alt="验证码" title="点击刷新" />
            </div>
          </el-form-item>

          <el-form-item>
            <el-button class="login-btn" type="primary" :loading="loading" @click="commit">登 录</el-button>
          </el-form-item>

          <div class="form-footer">
            <el-button link type="primary" @click="reset">重置表单</el-button>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { type FormInstance } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import { User, Lock, Key } from "@element-plus/icons-vue";
import { getImgApi, loginApi } from "@/api/user/index.ts";
import { userStore } from "@/stores/user/index.ts";
import { useRouter } from "vue-router";

const router = useRouter();
const store = userStore();
// 表单ref属性
const form = ref<FormInstance>();
// 表单绑定对象
const loginModel = reactive({
  username: "admin",
  password: "123456",
  code: "",
});
// 登录中状态，防止重复提交
const loading = ref(false);
// 表单验证规则
const rules = reactive({
  username: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入账户",
    },
  ],
  password: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入密码",
    },
  ],
  code: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入验证码",
    },
  ],
});
const imgsrc = ref("");
// 获取验证码
const getImg = async () => {
  let res = await getImgApi();
  if (res && res.code == 200) {
    imgsrc.value = res.data;
  }
};
// 重置表单
const reset = () => {
  form.value?.resetFields();
  loginModel.code = "";
  getImg();
};
// 登录提交
const commit = () => {
  if (loading.value) return;
  form.value?.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        let res = await loginApi(loginModel);
        if (res && res.code == 200) {
          store.setUserId(res.data.userId);
          store.setNickName(res.data.nickName);
          store.setToken(res.data.token);
          router.push({ path: "/" });
        }
      } finally {
        loading.value = false;
      }
    }
  });
};
onMounted(() => {
  getImg();
});
</script>

<style scoped lang="scss">
.login-page {
  position: relative;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f2542 0%, #116466 55%, #009688 100%);
  overflow: hidden;

  .bg-decoration {
    .circle {
      position: absolute;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.06);
    }
    .c1 {
      width: 460px;
      height: 460px;
      top: -140px;
      left: -120px;
    }
    .c2 {
      width: 320px;
      height: 320px;
      bottom: -100px;
      right: -80px;
    }
    .c3 {
      width: 160px;
      height: 160px;
      top: 22%;
      right: 20%;
    }
  }

  .login-card {
    z-index: 1;
    display: flex;
    width: 900px;
    min-height: 540px;
    border-radius: 18px;
    overflow: hidden;
    background: #fff;
    box-shadow: 0 24px 70px rgba(0, 0, 0, 0.35);
  }

  /* 左侧品牌区 */
  .brand-panel {
    width: 42%;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 44px 40px;
    color: #fff;
    background: linear-gradient(160deg, #009688 0%, #0e7c66 65%, #116466 100%);

    .brand-content {
      width: 100%;
    }
    .brand-logo {
      width: 76px;
      height: 76px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 20px;
      background: rgba(255, 255, 255, 0.18);
      margin-bottom: 26px;
    }
    .brand-title {
      margin: 0 0 10px;
      font-size: 27px;
      font-weight: 700;
      letter-spacing: 2px;
    }
    .brand-subtitle {
      margin: 0 0 36px;
      font-size: 14px;
      opacity: 0.85;
      letter-spacing: 2px;
    }
    .brand-features {
      list-style: none;
      margin: 0;
      padding: 0;

      li {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 16px;
        font-size: 13px;
        opacity: 0.92;
      }
    }
  }

  /* 右侧登录区 */
  .form-panel {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 44px 58px;

    .login-form {
      width: 100%;
    }
    .form-title {
      margin: 0 0 6px;
      font-size: 27px;
      font-weight: 700;
      color: #303133;
    }
    .form-subtitle {
      margin: 0 0 30px;
      font-size: 13px;
      color: #909399;
    }
    .code-row {
      display: flex;
      width: 100%;
      gap: 12px;

      .code-img {
        width: 120px;
        height: 40px;
        border-radius: 6px;
        cursor: pointer;
        flex-shrink: 0;
      }
    }
    .login-btn {
      width: 100%;
      height: 46px;
      font-size: 16px;
      letter-spacing: 4px;
      border: none;
      border-radius: 8px;
      background: linear-gradient(90deg, #009688, #42b983);

      &:hover {
        opacity: 0.9;
      }
    }
    .form-footer {
      margin-top: 4px;
      text-align: center;
    }
  }

  /* 窄屏隐藏品牌区 */
  @media (max-width: 900px) {
    .login-card {
      width: 92%;
      max-width: 460px;
    }
    .brand-panel {
      display: none;
    }
  }
}
</style>
