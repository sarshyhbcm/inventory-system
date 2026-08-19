/*
 * 英才汇硕信息科技有限公司 拥有本软件版权 2024 并保留所有权利。
 * Copyright 2024-2028, YCHS Information&Science Technology Co.,Ltd,
 * All rights reserved.
 */
package cn.edu.nuc.web.sys_user.service;

import cn.edu.nuc.web.sys_menu.entity.AssignTreeParm;
import cn.edu.nuc.web.sys_menu.entity.AssignTreeVo;
import cn.edu.nuc.web.sys_user.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author liuzhiwei
 * @version 1.0
 */
public interface SysUserService extends IService<SysUser> {
//    新增
    void saveUser(SysUser sysUser);
//    编辑
    void editUser(SysUser sysUser);
//    删除用户
    void deleteUser(Long userId);
//    查询菜单树
    AssignTreeVo getAssignTree(AssignTreeParm parm);
//    根据用户名查用户
    SysUser loadUser(String username);

}
