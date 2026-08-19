package cn.edu.nuc.web.consumer.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.consumer.entity.Consumer;
import cn.edu.nuc.web.consumer.entity.ConsumerParm;
import cn.edu.nuc.web.consumer.service.ConsumerService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RequestMapping("/api/consumer")
@RestController
public class ConsumerController {
    @Autowired
    private ConsumerService consumerService;

    @PreAuthorize("hasAuthority('sys:consumer:add')")
    @PostMapping
    public ResultVo add(@RequestBody Consumer consumer) {
        consumer.setCreateTime(new Date());
        return consumerService.save(consumer)
                ? ResultUtils.success("新增成功!")
                : ResultUtils.error("新增失败!");
    }

    @PreAuthorize("hasAuthority('sys:consumer:edit')")
    @PutMapping
    public ResultVo edit(@RequestBody Consumer consumer) {
        return consumerService.updateById(consumer)
                ? ResultUtils.success("编辑成功!")
                : ResultUtils.error("编辑失败!");
    }

    @PreAuthorize("hasAuthority('sys:consumer:delete')")
    @DeleteMapping("/{consumerId}")
    public ResultVo delete(@PathVariable("consumerId") Long consumerId) {
        consumerService.removeById(consumerId);
        return ResultUtils.success("删除成功!");
    }

    @GetMapping("/getList")
    public ResultVo getList(ConsumerParm parm) {
        IPage<Consumer> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        QueryWrapper<Consumer> query = new QueryWrapper<>();
        query.lambda()
                .like(StringUtils.isNotEmpty(parm.getConsumerName()), Consumer::getConsumerName, parm.getConsumerName())
                .like(StringUtils.isNotEmpty(parm.getLinkUser()), Consumer::getLinkUser, parm.getLinkUser())
                .like(StringUtils.isNotEmpty(parm.getLinkPhone()), Consumer::getLinkPhone, parm.getLinkPhone())
                .orderByDesc(Consumer::getCreateTime);
        return ResultUtils.success("查询成功", consumerService.page(page, query));
    }
}