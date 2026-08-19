package cn.edu.nuc.web.consumer.service.impl;

import cn.edu.nuc.web.consumer.entity.Consumer;
import cn.edu.nuc.web.consumer.mapper.ConsumerMapper;
import cn.edu.nuc.web.consumer.service.ConsumerService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ConsumerServiceImpl extends ServiceImpl<ConsumerMapper, Consumer> implements ConsumerService {
}