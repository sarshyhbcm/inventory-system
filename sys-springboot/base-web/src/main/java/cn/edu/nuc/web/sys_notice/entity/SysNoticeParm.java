package cn.edu.nuc.web.sys_notice.entity;

import lombok.Data;

@Data
public class SysNoticeParm {
    private Long currentPage;
    private Long pageSize;
    private String keywords;
}