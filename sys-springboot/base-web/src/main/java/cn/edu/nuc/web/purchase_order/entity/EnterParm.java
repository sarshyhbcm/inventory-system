package cn.edu.nuc.web.purchase_order.entity;

import lombok.Data;

@Data
public class EnterParm {
    private Integer orderId;
    private String batchNum;
    private String purchaseUser;
}