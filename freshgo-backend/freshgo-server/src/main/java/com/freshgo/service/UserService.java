package com.freshgo.service;

import com.freshgo.dto.UserLoginDTO;
import com.freshgo.entity.User;
import com.freshgo.vo.UserLoginVO;

public interface UserService {
    /**
     * 微信登录
     * @param userLoginDTO
     * @return
     */
    UserLoginVO wxlogin(UserLoginDTO userLoginDTO);
}
