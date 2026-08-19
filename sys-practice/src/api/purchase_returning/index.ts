import http from "@/http/index.ts";

export type ListParm = {
    currentPage: number, pageSize: number,
    supplierName: string, goodsName: string, total: number
}

export const getListApi = (parm: ListParm) => http.get("/api/purchaseReturning/getList", parm)
