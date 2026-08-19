import http from "@/http/index.ts";

export type ListParm = {
    currentPage: number, pageSize: number,
    supplierName: string, goodsName: string, total: number
}

export type EnterParm = {
    orderId: string, batchNum: string, purchaseUser: string
}

export type ReturnParm = {
    orderId: string, returnPrice: string, returnCount: string,
    batchNum: string, createUser: string
}

export const getListApi = (parm: ListParm) => http.get("/api/purchaseOrder/getList", parm)
export const enterStockApi = (parm: EnterParm) => http.post("/api/purchaseOrder/enterStock", parm)
export const returnStockApi = (parm: ReturnParm) => http.post("/api/purchaseOrder/returnStock", parm)
