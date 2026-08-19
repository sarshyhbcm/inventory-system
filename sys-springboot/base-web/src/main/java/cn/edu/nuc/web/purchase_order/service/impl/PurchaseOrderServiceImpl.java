package cn.edu.nuc.web.purchase_order.service.impl;

import cn.edu.nuc.utils.StatusCode;
import cn.edu.nuc.web.goods.entity.StockParm;
import cn.edu.nuc.web.goods.service.GoodsService;
import cn.edu.nuc.web.purchase_apply.entity.PurchaseApplyParm;
import cn.edu.nuc.web.purchase_apply.service.PurchaseApplyService;
import cn.edu.nuc.web.purchase_order.entity.EnterParm;
import cn.edu.nuc.web.purchase_order.entity.PurchaseOrder;
import cn.edu.nuc.web.purchase_order.entity.StockApplyParm;
import cn.edu.nuc.web.purchase_order.entity.StockOrderParm;
import cn.edu.nuc.web.purchase_order.mapper.PurchaseOrderMapper;
import cn.edu.nuc.web.purchase_order.service.PurchaseOrderService;
import cn.edu.nuc.web.purchase_returning.entity.PurchaseReturning;
import cn.edu.nuc.web.purchase_returning.entity.ReturnParm;
import cn.edu.nuc.web.purchase_returning.service.PurchaseReturningService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    @Autowired
    private GoodsService goodsService;
    @Autowired
    private PurchaseReturningService purchaseReturningService;
    @Autowired
    private PurchaseApplyService purchaseApplyService;

    @Override
    public IPage<PurchaseOrder> getList(PurchaseApplyParm parm) {
        IPage<PurchaseOrder> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        return this.baseMapper.selectPage(page, new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>());
    }

    // 验货入库：给商品加库存 + 更新订单状态
    @Override
    @Transactional
    public void enterStock(EnterParm parm) {
        PurchaseOrder order = this.baseMapper.selectById(parm.getOrderId());
        // 1、商品库存增加
        StockParm stockParm = new StockParm();
        stockParm.setGoodsId(order.getGoodsId());
        stockParm.setGoodsCount(order.getPurchaseCount());
        goodsService.addStock(stockParm);
        // 2、订单状态改为已入库，写入批号和验货人
        PurchaseOrder update = new PurchaseOrder();
        update.setOrderId(order.getOrderId());
        update.setStatus(StatusCode.ORDER_INTO_HAS);
        update.setBatchNum(parm.getBatchNum());
        update.setPurchaseUser(parm.getPurchaseUser());
        this.baseMapper.updateById(update);
    }

    // 采购退货：生成退货单 + 订单减数量 + 申请单减数量 + 已入库则商品减库存
    @Override
    @Transactional
    public void returnStock(ReturnParm parm) {
        PurchaseOrder order = this.baseMapper.selectById(parm.getOrderId());
        // 1、生成退货单
        PurchaseReturning returning = new PurchaseReturning();
        returning.setBatchNum(parm.getBatchNum());
        returning.setCreateTime(new Date());
        returning.setCreateUser(parm.getCreateUser());
        returning.setGoodsId(order.getGoodsId());
        returning.setReturnCount(parm.getReturnCount());
        returning.setReturnPrice(parm.getReturnPrice());
        returning.setSupplierId(order.getSupplierId());
        purchaseReturningService.save(returning);
        // 2、采购订单减数量
        StockOrderParm stockOrderParm = new StockOrderParm();
        stockOrderParm.setOrderId(order.getOrderId());
        stockOrderParm.setGoodsCount(parm.getReturnCount());
        this.baseMapper.subStock(stockOrderParm);
        // 3、采购申请单减数量
        StockApplyParm stockApplyParm = new StockApplyParm();
        stockApplyParm.setApplyId(order.getApplyId());
        stockApplyParm.setGoodsCount(parm.getReturnCount());
        purchaseApplyService.subStock(stockApplyParm);
        // 4、如果已入库，商品库存也要减
        if (order.getStatus().equals(StatusCode.ORDER_INTO_HAS)) {
            StockParm stockParm = new StockParm();
            stockParm.setGoodsId(order.getGoodsId());
            stockParm.setGoodsCount(parm.getReturnCount());
            goodsService.subStock(stockParm);
        }
    }
}