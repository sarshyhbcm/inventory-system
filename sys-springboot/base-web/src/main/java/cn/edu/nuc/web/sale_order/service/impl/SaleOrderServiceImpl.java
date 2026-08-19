package cn.edu.nuc.web.sale_order.service.impl;

import cn.edu.nuc.utils.StatusCode;
import cn.edu.nuc.web.goods.entity.StockParm;
import cn.edu.nuc.web.goods.service.GoodsService;
import cn.edu.nuc.web.sale_order.entity.SaleOrder;
import cn.edu.nuc.web.sale_order.entity.SaleParm;
import cn.edu.nuc.web.sale_order.entity.SubOrderParm;
import cn.edu.nuc.web.sale_order.mapper.SaleOrderMapper;
import cn.edu.nuc.web.sale_order.service.SaleOrderService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SaleOrderServiceImpl extends ServiceImpl<SaleOrderMapper, SaleOrder> implements SaleOrderService {

    @Autowired
    private GoodsService goodsService;

    @Override
    public IPage<SaleOrder> getList(SaleParm parm) {
        IPage<SaleOrder> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        return this.baseMapper.getList(page, parm);
    }

    // 确认订单：改状态 + 商品扣库存
    @Override
    @Transactional
    public void confirmOrder(SaleOrder saleOrder) {
        SaleOrder order = this.baseMapper.selectById(saleOrder.getOrderId());
        if (order == null) {
            throw new RuntimeException("销售订单不存在!");
        }
        if (StatusCode.SALE_ORDER_CONFIRM.equals(order.getStatus())) {
            throw new RuntimeException("订单已确认，不能重复确认!");
        }

        StockParm stockParm = new StockParm();
        stockParm.setGoodsId(order.getGoodsId());
        stockParm.setGoodsCount(order.getSaleCount());
        if (!goodsService.subStock(stockParm)) {
            throw new RuntimeException("商品库存不足，无法确认订单!");
        }

        // 扣库存成功后才更新订单状态
        SaleOrder update = new SaleOrder();
        update.setOrderId(order.getOrderId());
        update.setStatus(StatusCode.SALE_ORDER_CONFIRM);
        this.baseMapper.updateById(update);
    }

    @Override
    public boolean subStock(SubOrderParm parm) {
        return this.baseMapper.subStock(parm) > 0;
    }
}
