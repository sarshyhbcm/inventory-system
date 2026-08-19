import http from "@/http/index.ts";

export type Supplier = {
    supplierId: string,
    supplierName: string,
    address: string,
    linkUser: string,
    linkPhone: string,
    email: string,
    postalCode: string,
    status: string,
}

export type ListParm = {
    currentPage: number,
    pageSize: number,
    supplierName: string,
    linkUser: string,
    linkPhone: string,
    total: number,
}

export const addApi = (parm: Supplier) => http.post("/api/supplier", parm)
export const editApi = (parm: Supplier) => http.put("/api/supplier", parm)
export const deleteApi = (supplierId: string) => http.delete(`/api/supplier/${supplierId}`)
export const getListApi = (parm: ListParm) => http.get("/api/supplier/getList", parm)
// 下拉数据（其它模块复用）
export const selectListApi = () => http.get("/api/supplier/selectList")
