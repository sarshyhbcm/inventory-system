package cn.edu.nuc.web.purchase_order.entity;

import lombok.Data;

@Data
public class StockOrderParm {
    private Integer orderId;
    private Integer goodsCount;
}