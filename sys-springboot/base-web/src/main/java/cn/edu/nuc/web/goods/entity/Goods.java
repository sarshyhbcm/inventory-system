package cn.edu.nuc.web.goods.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@TableName("goods")
public class Goods implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "goods_id", type = IdType.AUTO)
    private Integer goodsId;
    private String goodsName;

    // 关联查询出来的供应商名称，不是表字段
    @TableField(exist = false)
    private String supplierName;

    private Integer supplierId;
    private String place;
    private String goodsDesc;
    private BigDecimal salePrice;
    private Integer stock;
    private Integer stockWarn;
    private String image;
    private String speci;
    private String status;
    private Integer orderNum;
    private String goodsCode;
}