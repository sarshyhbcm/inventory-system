package cn.edu.nuc.web.sale_order.service;

import cn.edu.nuc.web.sale_order.entity.SaleOrder;
import cn.edu.nuc.web.sale_order.entity.SaleParm;
import cn.edu.nuc.web.sale_order.entity.SubOrderParm;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

public interface SaleOrderService extends IService<SaleOrder> {
    IPage<SaleOrder> getList(SaleParm parm);
    void confirmOrder(SaleOrder saleOrder);
    // 返回是否扣减成功（可退数量不足时返回 false）
    boolean subStock(SubOrderParm parm);
}
