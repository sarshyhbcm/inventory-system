import http from "@/http/index.ts";

export type Consumer = {
    consumerId: string, consumerName: string, address: string, linkUser: string,
    linkPhone: string, email: string, postalCode: string, status: string,
}

export type ListParm = {
    currentPage: number, pageSize: number, consumerName: string,
    linkUser: string, linkPhone: string, total: number
}

export const addApi = (parm: Consumer) => http.post("/api/consumer", parm)
export const getListApi = (parm: ListParm) => http.get("/api/consumer/getList", parm)
export const editApi = (parm: Consumer) => http.put("/api/consumer", parm)
export const deleteApi = (consumerId: string) => http.delete(`/api/consumer/${consumerId}`)
