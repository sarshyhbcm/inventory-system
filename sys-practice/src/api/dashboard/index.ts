import http from "@/http/index.ts";

// 首页四个统计数字
export const getCountApi = () => http.get("/api/dashboard/getCount")
// 按月销售金额汇总（柱状图）
export const getSaleCountApi = () => http.get("/api/dashboard/getSaleCount")
// 热门商品（按销量）/ 最受欢迎（按销售额）
export const getHotGoodsApi = () => http.get("/api/dashboard/getHotGoods")
