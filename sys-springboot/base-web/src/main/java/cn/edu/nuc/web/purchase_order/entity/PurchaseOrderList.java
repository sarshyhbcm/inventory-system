package cn.edu.nuc.web.purchase_order.entity;

import lombok.Data;

@Data
public class PurchaseOrderList {
    private Long currentPage;
    private Long pageSize;
    private String supplierName;
    private String goodsName;
}