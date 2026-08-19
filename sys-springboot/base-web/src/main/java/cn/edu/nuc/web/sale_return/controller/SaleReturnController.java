package cn.edu.nuc.web.sale_return.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.sale_return.entity.ApplyParm;
import cn.edu.nuc.web.sale_return.entity.SaleReturn;
import cn.edu.nuc.web.sale_return.entity.SaleReturnParm;
import cn.edu.nuc.web.sale_return.service.SaleReturnService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RequestMapping("/api/saleReturn")
@RestController
public class SaleReturnController {
    @Autowired
    private SaleReturnService saleReturnService;

    @PreAuthorize("hasAuthority('sys:sale:add')")
    @PostMapping
    public ResultVo add(@RequestBody SaleReturn saleReturn) {
        saleReturnService.addReturn(saleReturn);
        return ResultUtils.success("退货申请提交成功!");
    }

    @PreAuthorize("hasAuthority('sys:sale:delete')")
    @DeleteMapping("/{returnId}")
    public ResultVo delete(@PathVariable("returnId") String returnId) {
        SaleReturn saleReturn = saleReturnService.getById(returnId);
        if (saleReturn == null) {
            return ResultUtils.error("退货单不存在!");
        }
        if (!"0".equals(saleReturn.getStatus())) {
            return ResultUtils.error("该退货单已审核，不能删除!");
        }
        saleReturnService.removeById(returnId);
        return ResultUtils.success("删除成功!");
    }

    @GetMapping("/getList")
    public ResultVo getList(SaleReturnParm parm) {
        IPage<SaleReturn> list = saleReturnService.getList(parm);
        return ResultUtils.success("查询成功", list);
    }

    // 审核：type=1 同意 / type=2 拒绝
    @PreAuthorize("hasAuthority('sys:sale:return')")
    @PostMapping("/apply")
    public ResultVo apply(@RequestBody ApplyParm parm) {
        saleReturnService.applyOrder(parm);
        return ResultUtils.success("审批成功!");
    }
}
