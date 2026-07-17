package com.freshgo.service.impl;

import com.freshgo.dto.StaffDTO;
import com.freshgo.dto.StaffLoginDTO;
import com.freshgo.entity.Staff;
import com.freshgo.mapper.StaffMapper;
import com.freshgo.properties.JwtProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffServiceImplPasswordTest {

    @Mock
    private StaffMapper employeeMapper;

    @Mock
    private JwtProperties jwtProperties;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @InjectMocks
    private StaffServiceImpl employeeService;

    @Test
    void legacyMd5ShouldUpgradeAfterSuccessfulLogin() {
        mockJwtProperties();
        Staff employee = employee("e10adc3949ba59abbe56e057f20f883e");
        when(employeeMapper.getByUsername("admin")).thenReturn(employee);

        employeeService.login(loginDTO());

        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(employeeMapper).updatePasswordHash(eq(1L), hashCaptor.capture(), any(LocalDateTime.class));
        assertTrue(passwordEncoder.matches("123456", hashCaptor.getValue()));
    }

    @Test
    void bcryptLoginShouldNotRewritePassword() {
        mockJwtProperties();
        Staff employee = employee(passwordEncoder.encode("123456"));
        when(employeeMapper.getByUsername("admin")).thenReturn(employee);

        employeeService.login(loginDTO());

        verify(employeeMapper, never()).updatePasswordHash(any(), any(), any());
    }

    @Test
    void newEmployeeShouldUseBcrypt() {
        StaffDTO dto = new StaffDTO();
        dto.setName("测试员工");
        dto.setUsername("tester");
        dto.setPhone("13800000000");
        dto.setSex("1");
        dto.setIdNumber("110101199001010047");

        employeeService.save(dto);

        ArgumentCaptor<Staff> captor = ArgumentCaptor.forClass(Staff.class);
        verify(employeeMapper).insert(captor.capture());
        assertTrue(passwordEncoder.matches("123456", captor.getValue().getPassword()));
    }

    private StaffLoginDTO loginDTO() {
        StaffLoginDTO dto = new StaffLoginDTO();
        dto.setUsername("admin");
        dto.setPassword("123456");
        return dto;
    }

    private void mockJwtProperties() {
        when(jwtProperties.getAdminSecretKey())
                .thenReturn("test-admin-secret-key-with-at-least-32-bytes");
        when(jwtProperties.getAdminTtl()).thenReturn(7_200_000L);
    }

    private Staff employee(String password) {
        return Staff.builder()
                .id(1L)
                .name("管理员")
                .username("admin")
                .password(password)
                .status(1)
                .build();
    }
}
