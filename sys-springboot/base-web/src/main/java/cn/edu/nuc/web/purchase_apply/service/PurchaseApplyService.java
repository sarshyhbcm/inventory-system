package cn.edu.nuc.web.purchase_apply.service;

import cn.edu.nuc.web.purchase_apply.entity.ApplyParm;
import cn.edu.nuc.web.purchase_apply.entity.PurchaseApply;
import cn.edu.nuc.web.purchase_order.entity.StockApplyParm;
import com.baomidou.mybatisplus.extension.service.IService;

public interface PurchaseApplyService extends IService<PurchaseApply> {
    void doApplay(ApplyParm parm);
    void returnApplay(ApplyParm parm);
    void subStock(StockApplyParm parm);
}