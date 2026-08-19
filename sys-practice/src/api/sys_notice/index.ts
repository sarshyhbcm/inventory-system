import http from "@/http/index.ts";

export type SysNotice = {
    noticeId: string, title: string, noticeText: string
}

export type SysNoticePageParm = {
    currentPage: number, pageSize: number, total: number, keywords: string
}

export const addApi = (parm: SysNotice) => http.post("/api/sysNotice", parm)
export const editApi = (parm: SysNotice) => http.put("/api/sysNotice", parm)
export const deleteApi = (noticeId: string) => http.delete(`/api/sysNotice/${noticeId}`)
export const getListApi = (parm: SysNoticePageParm) => http.get("/api/sysNotice/getList", parm)
