/*
 * 英才汇硕信息科技有限公司 拥有本软件版权 2024 并保留所有权利。
 * Copyright 2024-2028, YCHS Information&Science Technology Co.,Ltd,
 * All rights reserved.
 */
package cn.edu.nuc.web.sys_menu.mapper;

import cn.edu.nuc.web.sys_menu.entity.SysMenu;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liuzhiwei
 * @version 1.0
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {
    // 根据用户id查询菜单
    List<SysMenu> getMenuByUserId(@Param("userId") Long userId);

    // 根据角色id查询菜单
    List<SysMenu> getMenuByRoleId(@Param("roleId") Long roleId);
}
