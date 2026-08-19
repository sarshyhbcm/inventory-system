package cn.edu.nuc.web.purchase_apply.service.impl;

import cn.edu.nuc.utils.StatusCode;
import cn.edu.nuc.web.purchase_apply.entity.ApplyParm;
import cn.edu.nuc.web.purchase_apply.entity.PurchaseApply;
import cn.edu.nuc.web.purchase_apply.mapper.PurchaseApplyMapper;
import cn.edu.nuc.web.purchase_apply.service.PurchaseApplyService;
import cn.edu.nuc.web.purchase_order.entity.PurchaseOrder;
import cn.edu.nuc.web.purchase_order.entity.StockApplyParm;
import cn.edu.nuc.web.purchase_order.service.PurchaseOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class PurchaseApplyServiceImpl extends ServiceImpl<PurchaseApplyMapper, PurchaseApply> implements PurchaseApplyService {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    // 同意审批：更新申请状态 + 自动生成采购订单（一个事务，要么都成要么都失败）
    @Override
    @Transactional
    public void doApplay(ApplyParm parm) {
        PurchaseApply purchaseApply = this.baseMapper.selectById(parm.getApplyId());
        // 1、更新申请单状态为"已审批"
        PurchaseApply apply = new PurchaseApply();
        apply.setApplyId(parm.getApplyId());
        apply.setStatus(StatusCode.APPLAY_DO);
        apply.setApplyDesc(parm.getReason());
        apply.setApproveUser(parm.getApproveUser());
        this.baseMapper.updateById(apply);
        // 2、生成采购订单（把申请里的供应商/商品/价格/数量带过去）
        PurchaseOrder order = new PurchaseOrder();
        order.setApplyId(parm.getApplyId());
        order.setGoodsId(purchaseApply.getGoodsId());
        order.setSupplierId(purchaseApply.getSupplierId());
        order.setPurchaseCount(purchaseApply.getPurchaseCount());
        order.setPurchasePrice(purchaseApply.getPurchasePrice());
        order.setStatus(StatusCode.ORDER_INTO_NO);
        order.setCreateTime(new Date());
        purchaseOrderService.save(order);
    }

    // 拒绝审批：只改状态和备注
    @Override
    public void returnApplay(ApplyParm parm) {
        PurchaseApply apply = new PurchaseApply();
        apply.setApplyId(parm.getApplyId());
        apply.setStatus(StatusCode.APPLAY_RETURN);
        apply.setApplyDesc(parm.getReason());
        apply.setApproveUser(parm.getApproveUser());
        this.baseMapper.updateById(apply);
    }

    @Override
    public void subStock(StockApplyParm parm) {
        this.baseMapper.subStock(parm);
    }
}