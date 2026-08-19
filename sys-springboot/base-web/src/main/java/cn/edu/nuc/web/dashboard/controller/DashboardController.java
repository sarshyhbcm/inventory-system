package cn.edu.nuc.web.dashboard.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页统计接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 首页四个统计数字：用户总数 / 商品总数 / 供应商(物资种类) / 订单总数
    @GetMapping("/getCount")
    public ResultVo getCount() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", jdbcTemplate.queryForObject("select count(*) from sys_user", Integer.class));
        data.put("goodsCount", jdbcTemplate.queryForObject("select count(*) from goods", Integer.class));
        data.put("supplierCount", jdbcTemplate.queryForObject("select count(*) from supplier", Integer.class));
        data.put("orderCount", jdbcTemplate.queryForObject("select count(*) from sale_order", Integer.class));
        return ResultUtils.success("查询成功", data);
    }

    // 按月销售金额汇总（订单统计柱状图）：sale_price 是销售总额，只统计已确认订单
    @GetMapping("/getSaleCount")
    public ResultVo getSaleCount() {
        String sql = "select DATE_FORMAT(create_time, '%Y-%m') as month, " +
                "SUM(sale_price) as total " +
                "from sale_order where status = '1' group by month order by month";
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
        return ResultUtils.success("查询成功", list);
    }

    // 热门商品（按销量）与供应商销售额占比，只统计已确认订单
    @GetMapping("/getHotGoods")
    public ResultVo getHotGoods() {
        String sqlByCount = "select g.goods_name as goodsName, SUM(o.sale_count) as value " +
                "from sale_order o inner join goods g on g.goods_id = o.goods_id " +
                "where o.status = '1' group by g.goods_id, g.goods_name order by value desc limit 5";
        String sqlBySupplier = "select s.supplier_name as supplierName, SUM(o.sale_price) as value " +
                "from sale_order o inner join goods g on g.goods_id = o.goods_id " +
                "inner join supplier s on s.supplier_id = g.supplier_id " +
                "where o.status = '1' group by s.supplier_id, s.supplier_name order by value desc limit 5";
        Map<String, Object> data = new HashMap<>();
        data.put("byCount", jdbcTemplate.queryForList(sqlByCount));
        data.put("bySupplier", jdbcTemplate.queryForList(sqlBySupplier));
        return ResultUtils.success("查询成功", data);
    }
}
