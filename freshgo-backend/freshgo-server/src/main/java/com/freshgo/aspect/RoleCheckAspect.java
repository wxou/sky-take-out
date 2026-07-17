package com.freshgo.aspect;

import com.freshgo.annotation.RequireRole;
import com.freshgo.constant.MessageConstant;
import com.freshgo.context.BaseContext;
import com.freshgo.entity.Staff;
import com.freshgo.exception.ForbiddenException;
import com.freshgo.mapper.StaffMapper;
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
    private StaffMapper staffMapper;

    @Before("@annotation(requireRole)")
    public void checkRole(JoinPoint joinPoint, RequireRole requireRole) {
        Long empId = BaseContext.getCurrentId();
        log.info("权限校验: empId={}, requiredRole={}", empId, requireRole.value());

        Staff staff = staffMapper.getById(empId);
        if (staff == null || !requireRole.value().name().equals(staff.getRole())) {
            throw new ForbiddenException(MessageConstant.NO_PERMISSION);
        }
    }
}
