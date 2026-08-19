package cn.edu.nuc.web.sys_role.service.impl;

import cn.edu.nuc.web.sys_role.entity.SysRole;
import cn.edu.nuc.web.sys_role.mapper.SysRoleMapper;
import cn.edu.nuc.web.sys_role.service.SysRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
}