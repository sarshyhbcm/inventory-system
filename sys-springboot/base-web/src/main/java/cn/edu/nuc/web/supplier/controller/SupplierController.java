package cn.edu.nuc.web.supplier.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.supplier.entity.SelectVo;
import cn.edu.nuc.web.supplier.entity.Supplier;
import cn.edu.nuc.web.supplier.entity.SupplierParm;
import cn.edu.nuc.web.supplier.service.SupplierService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/supplier")
public class SupplierController {
    @Autowired
    private SupplierService supplierService;

    // 新增
    @PreAuthorize("hasAuthority('sys:supplier:add')")
    @PostMapping
    public ResultVo add(@RequestBody Supplier supplier) {
        supplier.setCreateTime(new Date());
        return supplierService.save(supplier)
                ? ResultUtils.success("新增成功!")
                : ResultUtils.error("新增失败!");
    }

    // 编辑
    @PreAuthorize("hasAuthority('sys:supplier:edit')")
    @PutMapping
    public ResultVo edit(@RequestBody Supplier supplier) {
        return supplierService.updateById(supplier)
                ? ResultUtils.success("编辑成功!")
                : ResultUtils.error("编辑失败!");
    }

    // 删除
    @PreAuthorize("hasAuthority('sys:supplier:delete')")
    @DeleteMapping("/{supplierId}")
    public ResultVo delete(@PathVariable("supplierId") Long supplierId) {
        supplierService.removeById(supplierId);
        return ResultUtils.success("删除成功!");
    }

    // 分页列表（名称/联系人/电话模糊查询）
    @GetMapping("/getList")
    public ResultVo getList(SupplierParm parm) {
        IPage<Supplier> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        QueryWrapper<Supplier> query = new QueryWrapper<>();
        query.lambda()
                .like(StringUtils.isNotEmpty(parm.getSupplierName()), Supplier::getSupplierName, parm.getSupplierName())
                .like(StringUtils.isNotEmpty(parm.getLinkUser()), Supplier::getLinkUser, parm.getLinkUser())
                .like(StringUtils.isNotEmpty(parm.getLinkPhone()), Supplier::getLinkPhone, parm.getLinkPhone())
                .orderByDesc(Supplier::getCreateTime);
        return ResultUtils.success("查询成功", supplierService.page(page, query));
    }

    // 下拉列表（商品、采购、销售选供应商用）
    @GetMapping("/selectList")
    public ResultVo selectList() {
        List<SelectVo> selectItems = new ArrayList<>();
        Optional.ofNullable(supplierService.list()).orElse(new ArrayList<>())
                .forEach(item -> {
                    SelectVo vo = new SelectVo();
                    vo.setLabel(item.getSupplierName());
                    vo.setValue(item.getSupplierId());
                    selectItems.add(vo);
                });
        return ResultUtils.success("查询成功", selectItems);
    }
}