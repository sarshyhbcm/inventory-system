package cn.edu.nuc.web.purchase_order.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.goods.entity.Goods;
import cn.edu.nuc.web.purchase_apply.entity.PurchaseApplyParm;
import cn.edu.nuc.web.purchase_order.entity.EnterParm;
import cn.edu.nuc.web.purchase_order.entity.PurchaseOrder;
import cn.edu.nuc.web.purchase_order.entity.PurchaseOrderList;
import cn.edu.nuc.web.purchase_order.service.PurchaseOrderService;
import cn.edu.nuc.web.purchase_returning.entity.ReturnParm;
import cn.edu.nuc.web.supplier.entity.Supplier;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchaseOrder")
public class PurchaseOrderController {
    @Autowired
    private PurchaseOrderService purchaseOrderService;

    // 列表：联表带出商品名、供应商名
    @GetMapping("/getList")
    public ResultVo getList(PurchaseOrderList parm) {
        IPage<PurchaseOrder> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        MPJLambdaWrapper<PurchaseOrder> query = new MPJLambdaWrapper<>();
        query.selectAll(PurchaseOrder.class)
                .select(Goods::getGoodsName)
                .select(Supplier::getSupplierName)
                .innerJoin(Goods.class, Goods::getGoodsId, PurchaseOrder::getGoodsId)
                .innerJoin(Supplier.class, Supplier::getSupplierId, PurchaseOrder::getSupplierId)
                .like(StringUtils.isNotEmpty(parm.getGoodsName()), Goods::getGoodsName, parm.getGoodsName())
                .like(StringUtils.isNotEmpty(parm.getSupplierName()), Supplier::getSupplierName, parm.getSupplierName())
                .orderByDesc(PurchaseOrder::getCreateTime);
        return ResultUtils.success("查询成功", purchaseOrderService.page(page, query));
    }

    // 验货入库
    @PreAuthorize("hasAuthority('sys:purchaseOrder:into')")
    @PostMapping("/enterStock")
    public ResultVo enterStock(@RequestBody EnterParm parm) {
        purchaseOrderService.enterStock(parm);
        return ResultUtils.success("验货入库成功");
    }

    // 退货（入口在订单列表的"退货"按钮）
    @PreAuthorize("hasAuthority('sys:purchaseOrder:return')")
    @PostMapping("/returnStock")
    public ResultVo returnStock(@RequestBody ReturnParm parm) {
        purchaseOrderService.returnStock(parm);
        return ResultUtils.success("退货成功");
    }
}