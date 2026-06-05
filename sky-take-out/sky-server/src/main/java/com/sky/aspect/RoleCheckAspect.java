package com.sky.aspect;

import com.sky.annotation.RequireRole;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.entity.Employee;
import com.sky.exception.ForbiddenException;
import com.sky.mapper.EmployeeMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class RoleCheckAspect {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Before("@annotation(requireRole)")
    public void checkRole(JoinPoint joinPoint, RequireRole requireRole) {
        Long empId = BaseContext.getCurrentId();
        log.info("权限校验: empId={}, requiredRole={}", empId, requireRole.value());

        Employee employee = employeeMapper.getById(empId);
        if (employee == null || !requireRole.value().name().equals(employee.getRole())) {
            throw new ForbiddenException(MessageConstant.NO_PERMISSION);
        }
    }
}
