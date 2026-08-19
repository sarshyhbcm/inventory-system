import http from "@/http/index.ts";

export type SaleOrder = {
    orderId: string, goodsId: string, goodsName: string, supplierId: string,
    salePrice?: string, saleCount: string, originalPrice?: string, originalCount?: string,
    discount?: string, saleUnitPrice?: string, actualUnitPrice?: string, status: string, saleUser: string
}

export type ListParm = {
    currentPage: number, pageSize: number,
    supplierName: string, goodsName: string, nickName: string, total: number
}

export const addApi = (parm: SaleOrder) => http.post("/api/saleOrder", parm)
export const getListApi = (parm: ListParm) => http.get("/api/saleOrder/getList", parm)
export const editApi = (parm: SaleOrder) => http.put("/api/saleOrder", parm)
export const deleteApi = (orderId: string) => http.delete(`/api/saleOrder/${orderId}`)
export const confirmOrderApi = (parm: SaleOrder) => http.post("/api/saleOrder/confirmOrder", parm)
