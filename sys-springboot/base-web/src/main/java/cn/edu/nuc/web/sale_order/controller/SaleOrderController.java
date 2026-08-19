package cn.edu.nuc.web.sale_order.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.sale_order.entity.SaleOrder;
import cn.edu.nuc.web.sale_order.entity.SaleParm;
import cn.edu.nuc.web.sale_order.service.SaleOrderService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

@RestController
@RequestMapping("/api/saleOrder")
public class SaleOrderController {
    @Autowired
    private SaleOrderService saleOrderService;

    @PreAuthorize("hasAuthority('sys:sale:add')")
    @PostMapping
    public ResultVo add(@RequestBody SaleOrder saleOrder) {
        fillAmount(saleOrder);
        saleOrder.setCreateTime(new Date());
        saleOrder.setStatus("0");
        return saleOrderService.save(saleOrder)
                ? ResultUtils.success("新增成功!")
                : ResultUtils.error("新增失败!");
    }

    @PreAuthorize("hasAuthority('sys:sale:edit')")
    @PutMapping
    public ResultVo edit(@RequestBody SaleOrder saleOrder) {
        SaleOrder dbOrder = saleOrderService.getById(saleOrder.getOrderId());
        if (dbOrder == null) {
            return ResultUtils.error("订单不存在!");
        }
        if (!"0".equals(dbOrder.getStatus())) {
            return ResultUtils.error("订单已确认，不能编辑!");
        }
        fillAmount(saleOrder);
        return saleOrderService.updateById(saleOrder)
                ? ResultUtils.success("编辑成功!")
                : ResultUtils.error("编辑失败!");
    }

    @PreAuthorize("hasAuthority('sys:sale:delete')")
    @DeleteMapping("/{orderId}")
    public ResultVo delete(@PathVariable("orderId") String orderId) {
        SaleOrder dbOrder = saleOrderService.getById(orderId);
        if (dbOrder == null) {
            return ResultUtils.error("订单不存在!");
        }
        if (!"0".equals(dbOrder.getStatus())) {
            return ResultUtils.error("订单已确认，不能删除!");
        }
        saleOrderService.removeById(orderId);
        return ResultUtils.success("删除成功!");
    }

    /**
     * 金额计算：
     * 原价金额 = 原价单价 × 数量
     * 实际销售金额 = 实际销售单价 × 数量（默认实际单价 = 原价单价，即无折扣）
     * 折扣率 = 实际单价 ÷ 原价单价（存 discount，供以后展示优惠力度）
     */
    private void fillAmount(SaleOrder saleOrder) {
        BigDecimal unitPrice = saleOrder.getSaleUnitPrice();
        BigDecimal actualUnitPrice = saleOrder.getActualUnitPrice();
        Integer count = saleOrder.getSaleCount();
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0
                || actualUnitPrice == null || actualUnitPrice.compareTo(BigDecimal.ZERO) <= 0
                || count == null || count <= 0) {
            throw new RuntimeException("请填写正确的原价单价、实际单价和销售数量!");
        }
        // 折扣率 = 实际单价 ÷ 原价单价，保留4位计算，入库2位
        BigDecimal discount = actualUnitPrice.divide(unitPrice, 4, RoundingMode.HALF_UP);
        if (discount.compareTo(BigDecimal.ZERO) <= 0 || discount.compareTo(new BigDecimal("10")) > 0) {
            throw new RuntimeException("折扣率不正确（大于0，最大10）!");
        }
        BigDecimal originalPrice = unitPrice.multiply(BigDecimal.valueOf(count));
        saleOrder.setOriginalPrice(originalPrice);
        saleOrder.setOriginalCount(count);
        saleOrder.setDiscount(discount.setScale(2, RoundingMode.HALF_UP));
        saleOrder.setSalePrice(actualUnitPrice.multiply(BigDecimal.valueOf(count)).setScale(2, RoundingMode.HALF_UP));
        saleOrder.setSaleUnitPrice(null);
        saleOrder.setActualUnitPrice(null);
    }

    @GetMapping("/getList")
    public ResultVo getList(SaleParm parm) {
        IPage<SaleOrder> list = saleOrderService.getList(parm);
        return ResultUtils.success("查询成功", list);
    }

    @PreAuthorize("hasAuthority('sys:sale:confirm')")
    @PostMapping("/confirmOrder")
    public ResultVo confirmOrder(@RequestBody SaleOrder saleOrder) {
        saleOrderService.confirmOrder(saleOrder);
        return ResultUtils.success("订单确定成功!");
    }
}
