package cn.edu.nuc.web.sale_order.entity;

import lombok.Data;

@Data
public class SaleParm {
    private Long currentPage;
    private Long pageSize;
    private String supplierName;
    private String goodsName;
    private String nickName;
}