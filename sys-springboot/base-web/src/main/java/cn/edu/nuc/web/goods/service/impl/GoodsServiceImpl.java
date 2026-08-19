package cn.edu.nuc.web.goods.service.impl;

import cn.edu.nuc.web.goods.entity.Goods;
import cn.edu.nuc.web.goods.entity.StockParm;
import cn.edu.nuc.web.goods.mapper.GoodsMapper;
import cn.edu.nuc.web.goods.service.GoodsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {
    @Override
    public void addStock(StockParm parm) {
        this.baseMapper.addStock(parm);
    }

    @Override
    public boolean subStock(StockParm parm) {
        return this.baseMapper.subStock(parm) > 0;
    }
}
