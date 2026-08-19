package cn.edu.nuc.web.purchase_returning.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.goods.entity.Goods;
import cn.edu.nuc.web.purchase_apply.entity.PurchaseApplyParm;
import cn.edu.nuc.web.purchase_returning.entity.PurchaseReturning;
import cn.edu.nuc.web.purchase_returning.service.PurchaseReturningService;
import cn.edu.nuc.web.supplier.entity.Supplier;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchaseReturning")
public class PurchaseReturningController {
    @Autowired
    private PurchaseReturningService purchaseReturningService;

    @GetMapping("/getList")
    public ResultVo getList(PurchaseApplyParm parm) {
        IPage<PurchaseReturning> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        MPJLambdaWrapper<PurchaseReturning> query = new MPJLambdaWrapper<>();
        query.selectAll(PurchaseReturning.class)
                .select(Goods::getGoodsName)
                .select(Supplier::getSupplierName)
                .innerJoin(Goods.class, Goods::getGoodsId, PurchaseReturning::getGoodsId)
                .innerJoin(Supplier.class, Supplier::getSupplierId, PurchaseReturning::getSupplierId)
                .like(StringUtils.isNotEmpty(parm.getSupplierName()), Supplier::getSupplierName, parm.getSupplierName())
                .like(StringUtils.isNotEmpty(parm.getGoodsName()), Goods::getGoodsName, parm.getGoodsName())
                .orderByDesc(PurchaseReturning::getCreateTime);
        return ResultUtils.success("查询成功", purchaseReturningService.page(page, query));
    }
}