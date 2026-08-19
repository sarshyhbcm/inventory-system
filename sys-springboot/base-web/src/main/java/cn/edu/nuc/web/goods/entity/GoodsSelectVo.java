package cn.edu.nuc.web.goods.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品下拉选项（带销售单价，供销售订单自动带出）
 */
@Data
public class GoodsSelectVo {
    private Object value;
    private String label;
    private BigDecimal salePrice;
    // 当前库存（销售订单录入时提示用）
    private Integer stock;
}
