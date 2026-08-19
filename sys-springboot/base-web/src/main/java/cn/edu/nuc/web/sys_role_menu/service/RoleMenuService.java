/*
 * 英才汇硕信息科技有限公司 拥有本软件版权 2024 并保留所有权利。
 * Copyright 2024-2028, YCHS Information&Science Technology Co.,Ltd,
 * All rights reserved.
 */
package cn.edu.nuc.web.sys_role_menu.service;

import cn.edu.nuc.web.sys_role.entity.SaveMenuParm;
import cn.edu.nuc.web.sys_role_menu.entity.RoleMenu;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author liuzhiwei
 * @version 1.0
 */
public interface RoleMenuService extends IService<RoleMenu> {
    void saveRoleMenu(SaveMenuParm parm);
}
