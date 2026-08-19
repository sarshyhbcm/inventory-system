package cn.edu.nuc.web.goods.service;

import cn.edu.nuc.web.goods.entity.Goods;
import cn.edu.nuc.web.goods.entity.StockParm;
import com.baomidou.mybatisplus.extension.service.IService;

public interface GoodsService extends IService<Goods> {
    void addStock(StockParm parm);
    // 返回是否扣减成功（库存不足时返回 false）
    boolean subStock(StockParm parm);
}
