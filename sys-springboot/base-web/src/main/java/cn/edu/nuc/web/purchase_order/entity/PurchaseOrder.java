package cn.edu.nuc.web.purchase_order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@TableName("purchase_order")
public class PurchaseOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "order_id", type = IdType.AUTO)
    private Integer orderId;
    private Integer applyId;
    private Integer supplierId;
    private Integer goodsId;
    private BigDecimal purchasePrice;
    private Integer purchaseCount;
    private Date createTime;
    private String status;
    private String batchNum;
    private String purchaseUser;

    @TableField(exist = false)
    private String supplierName;
    @TableField(exist = false)
    private String goodsName;
}