package cn.edu.nuc.web.sale_return.entity;

import lombok.Data;

@Data
public class SaleReturnParm {
    private Long currentPage;
    private Long pageSize;
    private String createUser;
    private String goodsName;
    private String nickName;
    private String supplierName;
    // 按订单查退货记录（销售订单页弹窗用）
    private String orderId;
}
