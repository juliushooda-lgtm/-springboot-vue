package com.market.module.user.service;

import com.market.module.user.dto.LoginDTO;
import com.market.module.user.dto.LoginVO;
import com.market.module.user.dto.RegisterDTO;

public interface UserService {
    void register(RegisterDTO dto);
    LoginVO login(LoginDTO dto);
}
