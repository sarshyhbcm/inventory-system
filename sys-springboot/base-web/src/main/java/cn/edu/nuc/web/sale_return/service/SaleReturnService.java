package cn.edu.nuc.web.sale_return.service;

import cn.edu.nuc.web.sale_return.entity.ApplyParm;
import cn.edu.nuc.web.sale_return.entity.SaleReturn;
import cn.edu.nuc.web.sale_return.entity.SaleReturnParm;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

public interface SaleReturnService extends IService<SaleReturn> {
    IPage<SaleReturn> getList(SaleReturnParm parm);
    // 创建退货申请（带数量/金额校验）
    void addReturn(SaleReturn saleReturn);
    void applyOrder(ApplyParm parm);
}
