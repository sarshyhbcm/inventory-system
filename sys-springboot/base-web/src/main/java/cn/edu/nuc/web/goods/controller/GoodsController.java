package cn.edu.nuc.web.goods.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.goods.entity.Goods;
import cn.edu.nuc.web.goods.entity.GoodsSelectVo;
import cn.edu.nuc.web.goods.entity.GoodsParm;
import cn.edu.nuc.web.goods.service.GoodsService;
import cn.edu.nuc.web.supplier.entity.SelectVo;
import cn.edu.nuc.web.supplier.entity.Supplier;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/goods")
public class GoodsController {
    @Autowired
    private GoodsService goodsService;

    @Value("${web.uploadpath}")
    private String webUploadpath;

    @PreAuthorize("hasAuthority('sys:goods:add')")
    @PostMapping
    public ResultVo add(@RequestBody Goods goods) {
        return goodsService.save(goods)
                ? ResultUtils.success("新增成功!")
                : ResultUtils.error("新增失败!");
    }

    @PreAuthorize("hasAuthority('sys:goods:edit')")
    @PutMapping
    public ResultVo edit(@RequestBody Goods goods) {
        return goodsService.updateById(goods)
                ? ResultUtils.success("编辑成功!")
                : ResultUtils.error("编辑失败!");
    }

    @PreAuthorize("hasAuthority('sys:goods:delete')")
    @DeleteMapping("/{goodsId}")
    public ResultVo delete(@PathVariable("goodsId") Long goodsId) {
        // 删除记录前，把磁盘上的图片文件也删掉
        Goods goods = goodsService.getById(goodsId);
        if (goods != null && StringUtils.isNotEmpty(goods.getImage())) {
            String fileName = goods.getImage().substring(goods.getImage().lastIndexOf("/") + 1);
            File file = new File(webUploadpath, fileName);
            if (file.exists()) {
                file.delete();
            }
        }
        goodsService.removeById(goodsId);
        return ResultUtils.success("删除成功!");
    }

    // 列表：用 MPJ 联表查供应商名称
    @GetMapping("/getList")
    public ResultVo getList(GoodsParm parm) {
        IPage<Goods> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        MPJLambdaWrapper<Goods> query = new MPJLambdaWrapper<>();
        query.selectAll(Goods.class)
                .select(Supplier::getSupplierName)
                .leftJoin(Supplier.class, Supplier::getSupplierId, Goods::getSupplierId)
                .like(StringUtils.isNotEmpty(parm.getSupplierName()), Supplier::getSupplierName, parm.getSupplierName())
                .like(StringUtils.isNotEmpty(parm.getGoodsName()), Goods::getGoodsName, parm.getGoodsName())
                .like(StringUtils.isNotEmpty(parm.getGoodsCode()), Goods::getGoodsCode, parm.getGoodsCode())
                .orderByDesc(Goods::getOrderNum);
        return ResultUtils.success("查询成功", goodsService.page(page, query));
    }

    // 按供应商id查商品（采购申请、销售订单的"选供应商后带出商品"）
    @GetMapping("/selectList")
    public ResultVo selectList(Integer supplierId) {
        QueryWrapper<Goods> query = new QueryWrapper<>();
        query.lambda().eq(Goods::getSupplierId, supplierId);
        List<GoodsSelectVo> selectItems = new ArrayList<>();
        Optional.ofNullable(goodsService.list(query)).orElse(new ArrayList<>())
                .forEach(item -> {
                    GoodsSelectVo vo = new GoodsSelectVo();
                    vo.setLabel(item.getGoodsName());
                    vo.setValue(item.getGoodsId());
                    vo.setSalePrice(item.getSalePrice());
                    vo.setStock(item.getStock());
                    selectItems.add(vo);
                });
        return ResultUtils.success("查询成功", selectItems);
    }
}
