package com.pim.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pim.common.exception.BizException;
import com.pim.common.exception.ErrorCode;
import com.pim.system.dto.LoginDTO;
import com.pim.system.entity.PimUser;
import com.pim.system.mapper.UserMapper;
import com.pim.system.service.AuthService;
import com.pim.system.vo.LoginVO;
import com.pim.system.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 查询用户
        PimUser user = userMapper.selectOne(
            new LambdaQueryWrapper<PimUser>()
                .eq(PimUser::getUsername, dto.getUsername())
        );

        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_EXISTS);
        }

        // 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.PASSWORD_ERROR);
        }

        // 检查状态
        if (user.getStatus() != 1) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }

        // 登录
        StpUtil.login(user.getId());

        // 返回
        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());

        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setDeptId(user.getDeptId());
        vo.setUserInfo(userInfo);

        return vo;
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public UserInfoVO getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        PimUser user = userMapper.selectById(userId);

        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_EXISTS);
        }

        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setDeptId(user.getDeptId());

        return vo;
    }
}
