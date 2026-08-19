package cn.edu.nuc.web.purchase_order.service;

import cn.edu.nuc.web.purchase_apply.entity.PurchaseApplyParm;
import cn.edu.nuc.web.purchase_order.entity.EnterParm;
import cn.edu.nuc.web.purchase_order.entity.PurchaseOrder;
import cn.edu.nuc.web.purchase_returning.entity.ReturnParm;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

public interface PurchaseOrderService extends IService<PurchaseOrder> {
    IPage<PurchaseOrder> getList(PurchaseApplyParm parm);
    void enterStock(EnterParm parm);
    void returnStock(ReturnParm parm);
}