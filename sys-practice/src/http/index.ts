import axios, { type AxiosInstance, type InternalAxiosRequestConfig, type AxiosResponse,type
        AxiosRequestConfig } from "axios";
import { ElMessage } from 'element-plus'
import { userStore } from "@/stores/user";
//axios的配置项
const config = {
    // baseURL: 'http://localhost:8089', //请求接口的地址
    baseURL: '/api',
    timeout: 10000,
    withCredentials:true
}
//定义返回值类型
export interface Result<T = any> {
    code: number,
    msg: string,
    data: T
}
class Http {
    //axios的实例
    private instance: AxiosInstance;
    //初始化的作用
    constructor(configs:AxiosRequestConfig) {
        //创建axios的实例
        this.instance = axios.create(configs)
        //配置拦截器
        this.interceptors()
    }
    //请求发送、返回之后做处理
    private interceptors() {
        //请求发送之前的处理：请求头携带token
        this.instance.interceptors.request.use((config: InternalAxiosRequestConfig) => {
            const store = userStore()
            //获取token
            let token = store.getToken;
            if (token) {
                config.headers!['token'] = token;
            }
            return config;
        }), (error: any) => {
            error.data = {}
            error.data.msg = '服务器异常请联系管理员'
            return error;
        }
        //请求返回之后的处理
        this.instance.interceptors.response.use((res: AxiosResponse) => {
            if (res.data.code == 200) {
                return res.data
            } else {
                ElMessage.error(res.data.msg || '接口报错')
                return Promise.reject(res.data.msg || '接口报错')
            }
        }), (error: any) => {
            console.log('进入错误')
            error.data = {};
            if (error && error.response) {
                switch (error.response.status) {
                    case 400:
                        error.data.msg = '错误请求';
                        ElMessage.error(error.data.msg)
                        break
                    case 401:
                        error.data.msg = '未授权，请重新登录';
                        ElMessage.error(error.data.msg)
                        break
                    case 403:
                        error.data.msg = '拒绝访问';
                        ElMessage.error(error.data.msg)
                        break
                    case 404:
                        error.data.msg = '请求错误,未找到接口';
                        ElMessage.error(error.data.msg)
                        break
                    case 405:
                        error.data.msg = '请求方法未允许';
                        ElMessage.error(error.data.msg)
                        break
                    case 408:
                        error.data.msg = '请求超时';
                        ElMessage.error(error.data.msg)
                        break
                    case 500:
                        error.data.msg = '后台接口出错';
                        ElMessage.error(error.data.msg)
                        break
                    case 501:
                        error.data.msg = '网络未实现';
                        ElMessage.error(error.data.msg)
                        break
                    case 502:
                        error.data.msg = '网络错误';
                        ElMessage.error(error.data.msg)
                        break
                    case 503:
                        error.data.msg = '服务不可用';
                        ElMessage.error(error.data.msg)
                        break
                    case 504:
                        error.data.msg = '网络超时';
                        ElMessage.error(error.data.msg)
                        break
                    case 505:
                        error.data.msg = 'http版本不支持该请求';
                        ElMessage.error(error.data.msg)
                        break
                    default:
                        error.data.msg = `连接错误${error.response.status}`;
                        ElMessage.error(error.data.msg)
                }
            } else {
                error.data.msg = "连接到服务器失败";
                ElMessage.error(error.data.msg)
            }
            return Promise.reject(error)
        }
    }

    /* GET 方法 */
    get<T = Result>(url: string, params?: object): Promise<T> {
        return this.instance.get(url, {params}) as unknown as Promise<T>
    }

    /* POST 方法 */
    post<T = Result>(url: string, data?: object): Promise<T> {
        return this.instance.post(url, data) as unknown as Promise<T>
    }

    /* PUT 方法 */
    put<T = Result>(url: string, data?: object): Promise<T> {
        return this.instance.put(url, data) as unknown as Promise<T>
    }

    /* DELETE 方法 */
    delete<T = Result>(url: string): Promise<T> {
        return this.instance.delete(url) as unknown as Promise<T>
    }

//图片上传
    upload<T = Result>(url: string, params?: object): Promise<T> {
        return this.instance.post(url, params, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        }) as unknown as Promise<T>
    }
}

export default new Http(config)
