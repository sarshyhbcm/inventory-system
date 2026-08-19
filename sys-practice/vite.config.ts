import {fileURLToPath, URL} from 'node:url'
import {defineConfig} from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
// https://vite.dev/config/
export default defineConfig({
    plugins: [
        vue(),
        vueDevTools(),
    ],
    server: {
        port: 8081,
        host: '0.0.0.0', // 解决 use --host to expose问题
        hmr: true, // 热更新
        open: true, // 自动打开浏览器
// 前端代理配置
        proxy: {
            '/api': {
target: 'http://localhost:8089', //接口地址
// 使用EasyMock地址
//                 target: 'https://mock.mengxuegu.com/mock/67dd0f4db3f51e45c0f7c458/template',
                changeOrigin: true,
                // 前端 axios baseURL 是 /api，接口路径也带 /api，实际会拼成 /api/api/xxx，
                // 这里剥掉一层 /api 让后端收到 /api/xxx
                rewrite: (path) => path.replace(/^\/api/, '')
            }
        },
    },
    resolve: {
        alias: {
            '@': fileURLToPath(new URL('./src', import.meta.url))
        },
    },
})
