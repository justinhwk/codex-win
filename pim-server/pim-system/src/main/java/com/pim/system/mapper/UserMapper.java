package com.pim.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pim.system.entity.PimUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<PimUser> {
}
