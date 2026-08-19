package cn.edu.nuc.web.purchase_apply.mapper;

import cn.edu.nuc.web.purchase_apply.entity.PurchaseApply;
import cn.edu.nuc.web.purchase_order.entity.StockApplyParm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface PurchaseApplyMapper extends BaseMapper<PurchaseApply> {
    // 采购退货时，减少申请单的采购数量
    void subStock(@Param("parm") StockApplyParm parm);
}