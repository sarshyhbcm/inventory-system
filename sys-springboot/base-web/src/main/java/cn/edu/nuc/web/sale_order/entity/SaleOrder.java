package cn.edu.nuc.web.sale_order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("sale_order")
public class SaleOrder {
    private static final long serialVersionUID = 1L;

    // ASSIGN_ID：保存时由 MyBatis-Plus 自动生成雪花ID
    @TableId(value = "order_id", type = IdType.ASSIGN_ID)
    private String orderId;
    private Integer goodsId;
    private Integer supplierId;
    private BigDecimal salePrice;
    private Integer saleCount;
    // 原销售数量（下单时写入，退货只减当前值，不动原值）
    private Integer originalCount;
    // 原销售金额 = 单价 × 数量
    private BigDecimal originalPrice;
    // 折扣率（1 = 无折扣），实际销售金额 = 原价金额 × 折扣率
    private BigDecimal discount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    private String status;
    private Integer saleUser;

    @TableField(exist = false)
    private String nickName;
    @TableField(exist = false)
    private String supplierName;
    @TableField(exist = false)
    private String goodsName;
    // 前端提交的销售单价（不存表）
    @TableField(exist = false)
    private BigDecimal saleUnitPrice;
    // 前端提交的实际销售单价（不存表），默认等于原价单价
    @TableField(exist = false)
    private BigDecimal actualUnitPrice;
    // 支付状态：0未支付 1已支付 2已退款
    private String payStatus;
    // 支付宝交易号
    private String payTradeNo;
    // 支付时间
    private String payTime;
}
