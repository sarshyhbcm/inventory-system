package cn.edu.nuc.web.purchase_returning.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReturnParm {
    private Integer orderId;
    private BigDecimal returnPrice;
    private Integer returnCount;
    private String batchNum;
    private String createUser;
}