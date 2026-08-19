package cn.edu.nuc.web.sys_notice.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.sys_notice.entity.SysNotice;
import cn.edu.nuc.web.sys_notice.entity.SysNoticeParm;
import cn.edu.nuc.web.sys_notice.service.SysNoticeService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RequestMapping("/api/sysNotice")
@RestController
public class SysNoticeController {
    @Autowired
    private SysNoticeService sysNoticeService;

    @PreAuthorize("hasAuthority('sys:sysNotice:add')")
    @PostMapping
    public ResultVo add(@RequestBody SysNotice sysNotice) {
        sysNotice.setCreateTime(new Date());
        return sysNoticeService.save(sysNotice)
                ? ResultUtils.success("新增成功!")
                : ResultUtils.error("新增失败!");
    }

    @PreAuthorize("hasAuthority('sys:sysNotice:edit')")
    @PutMapping
    public ResultVo edit(@RequestBody SysNotice sysNotice) {
        return sysNoticeService.updateById(sysNotice)
                ? ResultUtils.success("编辑成功!")
                : ResultUtils.error("编辑失败!");
    }

    @PreAuthorize("hasAuthority('sys:sysNotice:delete')")
    @DeleteMapping("/{noticeId}")
    public ResultVo delete(@PathVariable("noticeId") Long noticeId) {
        sysNoticeService.removeById(noticeId);
        return ResultUtils.success("删除成功!");
    }

    // 关键字搜索：标题或内容包含即命中
    @GetMapping("/getList")
    public ResultVo getList(SysNoticeParm parm) {
        IPage<SysNotice> page = new Page<>(parm.getCurrentPage(), parm.getPageSize());
        QueryWrapper<SysNotice> query = new QueryWrapper<>();
        // 关键字为空时不能拼 and(...)，否则生成 "WHERE ()" 非法 SQL
        if (StringUtils.isNotEmpty(parm.getKeywords())) {
            query.lambda().and(w -> w.like(SysNotice::getTitle, parm.getKeywords())
                    .or()
                    .like(SysNotice::getNoticeText, parm.getKeywords()));
        }
        query.lambda().orderByDesc(SysNotice::getCreateTime);
        return ResultUtils.success("查询成功", sysNoticeService.page(page, query));
    }
}
