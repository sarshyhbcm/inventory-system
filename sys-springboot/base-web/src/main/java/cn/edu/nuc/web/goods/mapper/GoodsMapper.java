package cn.edu.nuc.web.goods.mapper;

import cn.edu.nuc.web.goods.entity.Goods;
import cn.edu.nuc.web.goods.entity.StockParm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface GoodsMapper extends BaseMapper<Goods> {
    // 加库存（采购入库用）
    void addStock(@Param("parm") StockParm parm);
    // 减库存（销售确认/采购退货用）
    int subStock(@Param("parm") StockParm parm);
}
