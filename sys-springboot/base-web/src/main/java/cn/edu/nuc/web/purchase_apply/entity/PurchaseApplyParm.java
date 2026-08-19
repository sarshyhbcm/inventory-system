package cn.edu.nuc.web.purchase_apply.entity;

import lombok.Data;

@Data
public class PurchaseApplyParm {
    private Long currentPage;
    private Long pageSize;
    private String supplierName;
    private String goodsName;
}