package cn.edu.nuc.web.goods.entity;

import lombok.Data;

@Data
public class GoodsParm {
    private Long currentPage;
    private Long pageSize;
    private String goodsName;
    private String supplierName;
    private String goodsCode;
}