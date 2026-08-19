package cn.edu.nuc.web.purchase_order.mapper;

import cn.edu.nuc.web.purchase_order.entity.PurchaseOrder;
import cn.edu.nuc.web.purchase_order.entity.StockOrderParm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrder> {
    // 采购退货时减少订单数量
    void subStock(@Param("parm") StockOrderParm parm);
}