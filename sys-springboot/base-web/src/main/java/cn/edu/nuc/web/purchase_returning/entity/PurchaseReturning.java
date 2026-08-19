package cn.edu.nuc.web.purchase_returning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("purchase_returning")
public class PurchaseReturning implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "return_id", type = IdType.AUTO)
    private Integer returnId;
    private Integer supplierId;
    private Integer goodsId;
    private BigDecimal returnPrice;
    private Integer returnCount;
    private String batchNum;
    private Date createTime;
    private String createUser;

    @TableField(exist = false)
    private String supplierName;
    @TableField(exist = false)
    private String goodsName;
}