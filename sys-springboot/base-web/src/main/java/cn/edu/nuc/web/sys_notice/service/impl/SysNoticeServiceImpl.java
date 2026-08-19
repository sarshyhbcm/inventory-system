package cn.edu.nuc.web.sys_notice.service.impl;

import cn.edu.nuc.web.sys_notice.entity.SysNotice;
import cn.edu.nuc.web.sys_notice.mapper.SysNoticeMapper;
import cn.edu.nuc.web.sys_notice.service.SysNoticeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class SysNoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNotice> implements SysNoticeService {
}
