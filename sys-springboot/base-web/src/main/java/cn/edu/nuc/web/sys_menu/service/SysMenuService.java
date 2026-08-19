/*
 * 英才汇硕信息科技有限公司 拥有本软件版权 2024 并保留所有权利。
 * Copyright 2024-2028, YCHS Information&Science Technology Co.,Ltd,
 * All rights reserved.
 */
package cn.edu.nuc.web.sys_menu.service;

import cn.edu.nuc.web.sys_menu.entity.SysMenu;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author liuzhiwei
 * @version 1.0
 */
public interface SysMenuService extends IService<SysMenu> {
    List<SysMenu> getParent();

    // 根据用户Id查询菜单
    List<SysMenu> getMenuByUserId(Long userId);

    // 根据角色Id查询菜单
    List<SysMenu> getMenuByRoleId(Long roleId);
}
