package cn.edu.nuc.web.sale_return.mapper;

import cn.edu.nuc.web.sale_return.entity.SaleReturn;
import cn.edu.nuc.web.sale_return.entity.SaleReturnParm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;

public interface SaleReturnMapper extends BaseMapper<SaleReturn> {
    IPage<SaleReturn> getList(IPage<SaleReturn> page, @Param("parm") SaleReturnParm parm);
}