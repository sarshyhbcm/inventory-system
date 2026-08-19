package cn.edu.nuc.web.sale_order.mapper;

import cn.edu.nuc.web.sale_order.entity.SaleOrder;
import cn.edu.nuc.web.sale_order.entity.SaleParm;
import cn.edu.nuc.web.sale_order.entity.SubOrderParm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

public interface SaleOrderMapper extends BaseMapper<SaleOrder> {
    IPage<SaleOrder> getList(IPage<SaleOrder> page, @Param("parm") SaleParm parm);
    int subStock(@Param("parm") SubOrderParm parm);
}
