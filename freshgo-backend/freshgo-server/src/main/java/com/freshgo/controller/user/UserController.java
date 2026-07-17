package com.freshgo.controller.user;

import com.freshgo.constant.JwtClaimsConstant;
import com.freshgo.dto.UserLoginDTO;
import com.freshgo.entity.User;
import com.freshgo.mapper.UserMapper;
import com.freshgo.properties.JwtProperties;
import com.freshgo.properties.SecurityProperties;
import com.freshgo.exception.LoginFailedException;
import com.freshgo.result.Result;
import com.freshgo.service.UserService;
import com.freshgo.utils.JwtUtil;
import com.freshgo.vo.UserLoginVO;
import io.jsonwebtoken.Claims;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/user")
@Api(tags = "C端用户相关接口")
@Slf4j
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SecurityProperties securityProperties;

    @PostMapping("/login")
    @ApiOperation("微信登录")
    public Result<UserLoginVO> login(@RequestBody @Valid UserLoginDTO userLoginDTO){
        log.info("微信登录：{}", userLoginDTO);

        UserLoginVO userLoginVO = userService.wxlogin(userLoginDTO);

        return Result.success(userLoginVO);
    }

    @PostMapping("/loginDev")
    @ApiOperation("本地开发登录(跳过微信验证)")
    public Result<UserLoginVO> loginDev(){
        if (!securityProperties.isDevLoginEnabled()) {
            throw new LoginFailedException("开发登录未启用");
        }
        log.info("本地开发登录，跳过微信验证");

        User user = userMapper.getById(1L);
        if (user == null) {
            user = User.builder()
                    .openid("dev_openid")
                    .createTime(java.time.LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .token(token)
                .build();

        return Result.success(userLoginVO);
    }

    @PostMapping("/logout")
    @ApiOperation("微信登出")
    public Result logout(){
        return Result.success();
    }
}
