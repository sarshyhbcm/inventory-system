package cn.edu.nuc.web.purchase_apply.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.utils.StatusCode;
import cn.edu.nuc.web.goods.entity.Goods;
import cn.edu.nuc.web.purchase_apply.entity.ApplyParm;
import cn.edu.nuc.web.purchase_apply.entity.PurchaseApply;
import cn.edu.nuc.web.purchase_apply.entity.PurchaseApplyParm;
import cn.edu.nuc.web.purchase_apply.service.PurchaseApplyService;
import cn.edu.nuc.web.supplier.entity.Supplier;
import cn.edu.nuc.web.sys_user.entity.SysUser;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/purchaseApply")
public class PurchaseApplyController {
    @Autowired
    private PurchaseApplyService purchaseApplyService;

    @PreAuthorize("hasAuthority('sys:purchaseApply:add')")
    @PostMapping
    public ResultVo add(@RequestBody PurchaseApply purchaseApply) {
        purchaseApply.setApplyTime(new Date());
        purchaseApply.setStatus("0");
        return purchaseApplyService.save(purchaseApply)
                ? ResultUtils.success("新增成功!")
                : ResultUtils.error("新增失败!");
    }

    @PreAuthorize("hasAuthority('sys:purchaseApply:edit')")
    @PutMapping
    public ResultVo edit(@RequestBody PurchaseApply purchaseApply) {
        return purchaseApplyService.updateById(purchaseApply)
                ? ResultUtils.success("编辑成功!")
                : ResultUtils.error("编辑失败!");
    }

    @PreAuthorize("hasAuthority('sys:purchaseApply:delete')")
    @DeleteMapping("/{applyId}")
    public ResultVo delete(@PathVariable("applyId") Long applyId) {
        purchaseApplyService.removeById(applyId);
        return ResultUtils.success("删除成功!");
    }

    // 列表：联表带出商品名、供应商名、申请人姓名
    @GetMapping("/getList")
    public ResultVo getList(PurchaseApplyParm parm) {
        IPage<PurchaseApply> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        MPJLambdaWrapper<PurchaseApply> query = new MPJLambdaWrapper<>();
        query.selectAll(PurchaseApply.class)
                .select(Goods::getGoodsName)
                .select(Supplier::getSupplierName)
                .select(SysUser::getNickName)
                .innerJoin(Goods.class, Goods::getGoodsId, PurchaseApply::getGoodsId)
                .innerJoin(Supplier.class, Supplier::getSupplierId, PurchaseApply::getSupplierId)
                .innerJoin(SysUser.class, SysUser::getUserId, PurchaseApply::getApplyUser)
                .like(StringUtils.isNotEmpty(parm.getGoodsName()), Goods::getGoodsName, parm.getGoodsName())
                .like(StringUtils.isNotEmpty(parm.getSupplierName()), Supplier::getSupplierName, parm.getSupplierName())
                .orderByDesc(PurchaseApply::getApplyTime);
        return ResultUtils.success("查询成功", purchaseApplyService.page(page, query));
    }

    // 审批：type=0 同意 / type=1 拒绝
    @PreAuthorize("hasAuthority('sys:purchaseApply:apply')")
    @PostMapping("/doApply")
    public ResultVo doApply(@RequestBody ApplyParm parm) {
        PurchaseApply apply = purchaseApplyService.getById(parm.getApplyId());
        if (apply.getStatus().equals(StatusCode.APPLAY_DO)) {
            return ResultUtils.error("申请单已经审批，不要重复审批!");
        }
        if (parm.getType().equals("0")) {
            purchaseApplyService.doApplay(parm);
            return ResultUtils.success("审批成功!");
        } else {
            purchaseApplyService.returnApplay(parm);
            return ResultUtils.success("拒绝成功!");
        }
    }
}