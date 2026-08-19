import http from "@/http/index.ts";

export type SaleReturn = {
    orderId: string, goodsId: string, goodsName: string, returnPrice: string,
    returnCount: string, createUser: string, description: string, status: string
}

export type ListParm = {
    currentPage: number, pageSize: number, supplierName: string,
    goodsName: string, createUser: string, nickName: string, orderId?: string, total: number
}

export type ApplyParm = {
    returnId: string, type: string, applyDesc: string, applyUser: string
}

// 新增退货申请（销售订单页的"退货"按钮调它）
export const applyReturnApi = (parm: SaleReturn) => http.post("/api/saleReturn", parm)
export const getListApi = (parm: ListParm) => http.get("/api/saleReturn/getList", parm)
export const applyApi = (parm: ApplyParm) => http.post("/api/saleReturn/apply", parm)
export const deleteApi = (returnId: string) => http.delete(`/api/saleReturn/${returnId}`)
