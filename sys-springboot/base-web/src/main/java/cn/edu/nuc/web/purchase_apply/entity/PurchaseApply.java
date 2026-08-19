package cn.edu.nuc.web.purchase_apply.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("purchase_apply")
public class PurchaseApply implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "apply_id", type = IdType.AUTO)
    private Integer applyId;
    private Integer supplierId;
    private Integer goodsId;
    private BigDecimal purchasePrice;
    private Integer purchaseCount;
    private String status;
    private String applyDesc;
    private String applyUser;
    private String approveUser;
    private Date applyTime;
    private Date approveTime;

    // 联表查询出来的名称（不是表字段）
    @TableField(exist = false)
    private String supplierName;
    @TableField(exist = false)
    private String goodsName;
    @TableField(exist = false)
    private String nickName;
}