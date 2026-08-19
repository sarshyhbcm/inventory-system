package cn.edu.nuc.web.sale_return.service.impl;

import cn.edu.nuc.utils.StatusCode;
import cn.edu.nuc.web.goods.entity.StockParm;
import cn.edu.nuc.web.goods.service.GoodsService;
import cn.edu.nuc.web.sale_order.entity.SaleOrder;
import cn.edu.nuc.web.sale_order.entity.SubOrderParm;
import cn.edu.nuc.web.sale_order.service.SaleOrderService;
import cn.edu.nuc.web.sale_return.entity.ApplyParm;
import cn.edu.nuc.web.sale_return.entity.SaleReturn;
import cn.edu.nuc.web.sale_return.entity.SaleReturnParm;
import cn.edu.nuc.web.sale_return.mapper.SaleReturnMapper;
import cn.edu.nuc.web.sale_return.service.SaleReturnService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;

@Service
public class SaleReturnServiceImpl extends ServiceImpl<SaleReturnMapper, SaleReturn> implements SaleReturnService {

    @Autowired
    private GoodsService goodsService;
    @Autowired
    private SaleOrderService saleOrderService;

    @Override
    public IPage<SaleReturn> getList(SaleReturnParm parm) {
        IPage<SaleReturn> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        return this.baseMapper.getList(page, parm);
    }

    // 创建退货申请：先校验再入库
    @Override
    public void addReturn(SaleReturn saleReturn) {
        SaleOrder order = saleOrderService.getById(saleReturn.getOrderId());
        if (order == null) {
            throw new RuntimeException("销售订单不存在!");
        }
        if (!StatusCode.SALE_ORDER_CONFIRM.equals(order.getStatus())) {
            throw new RuntimeException("订单未确认，不能退货!");
        }
        if (saleReturn.getReturnCount() == null || saleReturn.getReturnCount() <= 0
                || saleReturn.getReturnPrice() == null || saleReturn.getReturnPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("请填写正确的退货数量和退货金额!");
        }
        if (saleReturn.getReturnCount() > order.getSaleCount()) {
            throw new RuntimeException("退货数量不能超过可退数量（剩余 " + order.getSaleCount() + " 件）!");
        }
        if (saleReturn.getReturnPrice().compareTo(order.getSalePrice()) > 0) {
            throw new RuntimeException("退货金额不能超过可退金额（剩余 " + order.getSalePrice() + " 元）!");
        }
        saleReturn.setStatus("0");
        saleReturn.setCreateTime(new Date());
        this.save(saleReturn);
    }

    // 退货审核：同意 → 订单减价减量 + 商品库存加回
    @Override
    @Transactional
    public void applyOrder(ApplyParm parm) {
        SaleReturn aReturn = this.baseMapper.selectById(parm.getReturnId());
        if (aReturn == null) {
            throw new RuntimeException("退货单不存在!");
        }
        if (!"0".equals(aReturn.getStatus())) {
            throw new RuntimeException("该退货单已审核，请勿重复操作!");
        }
        SaleOrder order = saleOrderService.getById(aReturn.getOrderId());
        if (order == null) {
            throw new RuntimeException("关联的销售订单不存在!");
        }

        if (parm.getType().equals(StatusCode.RETURN_APPLAY_DO)) {
            // 审核时再次校验可退数量/金额（防止创建后订单又被其他退货占用）
            if (aReturn.getReturnCount() > order.getSaleCount()) {
                throw new RuntimeException("可退数量不足（剩余 " + order.getSaleCount() + " 件）!");
            }
            if (aReturn.getReturnPrice().compareTo(order.getSalePrice()) > 0) {
                throw new RuntimeException("可退金额不足（剩余 " + order.getSalePrice() + " 元）!");
            }
            // 销售订单减数量、减金额；扣减影响 0 行说明数量已不够，必须回滚
            SubOrderParm subOrderParm = new SubOrderParm();
            subOrderParm.setOrderId(aReturn.getOrderId());
            subOrderParm.setSaleCount(aReturn.getReturnCount());
            subOrderParm.setSalePrice(aReturn.getReturnPrice());
            if (!saleOrderService.subStock(subOrderParm)) {
                throw new RuntimeException("退货扣减失败，可退数量不足!");
            }
            // 商品库存加回
            StockParm stockParm = new StockParm();
            stockParm.setGoodsId(aReturn.getGoodsId());
            stockParm.setGoodsCount(aReturn.getReturnCount());
            goodsService.addStock(stockParm);
        }

        // 更新退货单状态和审批备注
        SaleReturn saleReturn = new SaleReturn();
        saleReturn.setReturnId(parm.getReturnId());
        saleReturn.setStatus(parm.getType());
        saleReturn.setApplyDesc(parm.getApplyDesc());
        saleReturn.setApplyUser(parm.getApplyUser());
        this.baseMapper.updateById(saleReturn);
    }
}
