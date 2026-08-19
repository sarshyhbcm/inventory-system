import http from "@/http/index.ts";

export type Goods = {
    goodsId: string,
    goodsName: string,
    supplierName?: string,
    supplierId: string,
    place: string,
    goodsDesc: string,
    salePrice: string,
    stock: string,
    stockWarn: string,
    image: string,
    speci: string,
    status: string,
    orderNum: string,
    goodsCode: string
}

export type GoodsParm = {
    currentPage: number,
    pageSize: number,
    goodsName: string,
    supplierName: string,
    goodsCode: string,
    total: number,
}

export const addApi = (parm: Goods) => http.post("/api/goods", parm)
// 查询供应商下拉（商品表单用）
export const selectListApi = () => http.get("/api/supplier/selectList")
export const getListApi = (parm: GoodsParm) => http.get("/api/goods/getList", parm)
export const editApi = (parm: Goods) => http.put("/api/goods", parm)
export const deleteApi = (goodsId: string) => http.delete(`/api/goods/${goodsId}`)
// 根据供应商id查商品（采购/销售表单用）
export const selectGoodsListApi = (supplierId: string) => http.get("/api/goods/selectList", { supplierId })
