package com.pim.system.service;

import com.pim.system.dto.LoginDTO;
import com.pim.system.vo.LoginVO;
import com.pim.system.vo.UserInfoVO;

public interface AuthService {
    LoginVO login(LoginDTO dto);

    void logout();

    UserInfoVO getCurrentUser();
}
