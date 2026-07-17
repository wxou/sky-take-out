package com.freshgo.controller.user;

import com.freshgo.entity.User;
import com.freshgo.exception.LoginFailedException;
import com.freshgo.mapper.UserMapper;
import com.freshgo.properties.JwtProperties;
import com.freshgo.properties.SecurityProperties;
import com.freshgo.result.Result;
import com.freshgo.service.UserService;
import com.freshgo.vo.UserLoginVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerSecurityTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private UserMapper userMapper;

    @Mock
    private SecurityProperties securityProperties;

    @InjectMocks
    private UserController userController;

    @Test
    void devLoginShouldBeRejectedWhenDisabled() {
        when(securityProperties.isDevLoginEnabled()).thenReturn(false);

        assertThrows(LoginFailedException.class, userController::loginDev);
    }

    @Test
    void devLoginShouldIssueUserTokenWhenExplicitlyEnabled() {
        when(securityProperties.isDevLoginEnabled()).thenReturn(true);
        when(userMapper.getById(1L)).thenReturn(User.builder().id(1L).openid("dev_openid").build());
        when(jwtProperties.getUserSecretKey()).thenReturn("test-user-secret-key-with-at-least-32-bytes");
        when(jwtProperties.getUserTtl()).thenReturn(7_200_000L);

        Result<UserLoginVO> result = userController.loginDev();

        assertEquals(1, result.getCode());
        assertEquals(1L, result.getData().getId());
        assertEquals("dev_openid", result.getData().getOpenid());
    }
}
