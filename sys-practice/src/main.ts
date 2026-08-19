// import './assets/main.css'

import {createApp} from 'vue'
import {createPinia} from 'pinia'

import App from './App.vue'
import router from './router'
// 引入elementplus
import ElementPlus from 'element-plus'
//国际化
import zhCn from 'element-plus/es/locale/lang/zh-cn'
// 引入样式
import 'element-plus/dist/index.css'
// 引入element-plus图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import piniaPersist from 'pinia-plugin-persist'
import myconfirm from './utils/myconfirm'
//权限验证
import './permisson'
//按钮权限指令
import {permission} from './directive/permission'
import hasPerm from './directive/hasPerm'

//echarts
import * as echarts from 'echarts'

// 主题
import '@/assets/css/theme.css'

document.getElementsByTagName('html')[0].className = 'whites'
// 实例化 Pinia
const pinia = createPinia()
//使用持久化插件
pinia.use(piniaPersist)
const app = createApp(App)

app.use(pinia)

// 使用按钮权限指令
app.directive('permission', permission)
app.use(router)
// 使用ElementPlus,使用国际化
app.use(ElementPlus, {locale: zhCn})
app.config.globalProperties.$echarts = echarts;

app.mount('#app')
// 遍历图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}
// 全局挂载
app.config.globalProperties.$myconfirm = myconfirm;
app.config.globalProperties.$hasPerm = hasPerm;
