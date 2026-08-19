import http from "@/http/index.ts";

export type PurchaseApply = {
    applyId: string,
    supplierId: string,
    goodsId: string,
    purchasePrice: string,
    purchaseCount: string,
    applyUser: string,
    approveUser: string,
    status?: string
}

export type ListParm = {
    currentPage: number, pageSize: number,
    supplierName: string, goodsName: string, total: number
}

export type ApplyParm = {
    applyId: string, type: string, reason: string, approveUser: string
}

export const addApi = (parm: PurchaseApply) => http.post("/api/purchaseApply", parm)
export const getListApi = (parm: ListParm) => http.get("/api/purchaseApply/getList", parm)
export const editApi = (parm: PurchaseApply) => http.put("/api/purchaseApply", parm)
export const deleteApi = (applyId: string) => http.delete(`/api/purchaseApply/${applyId}`)
export const doApplyApi = (parm: ApplyParm) => http.post("/api/purchaseApply/doApply", parm)
