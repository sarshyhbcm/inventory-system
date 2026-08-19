package cn.edu.nuc.web.sale_return.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("sale_return")
public class SaleReturn implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "return_id", type = IdType.ASSIGN_ID)
    private String returnId;
    private String orderId;
    private Integer goodsId;
    private BigDecimal returnPrice;
    private Integer returnCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    private Integer createUser;
    private String description;
    private String applyDesc;
    private String applyUser;
    private String status;

    @TableField(exist = false)
    private String nickName;
    @TableField(exist = false)
    private String supplierName;
    @TableField(exist = false)
    private String goodsName;
}