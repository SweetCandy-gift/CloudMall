package com.cloudmall.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudmall.user.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper，复用 MyBatis-Plus 的基础 CRUD 能力。
 */
@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
}
