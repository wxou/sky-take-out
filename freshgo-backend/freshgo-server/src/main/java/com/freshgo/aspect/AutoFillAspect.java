package com.freshgo.aspect;

import com.freshgo.annotation.AutoFill;
import com.freshgo.constant.AutoFillConstant;
import com.freshgo.constant.MessageConstant;
import com.freshgo.context.BaseContext;
import com.freshgo.enumeration.OperationType;
import com.freshgo.exception.AutoFillException;
import org.aspectj.lang.reflect.MethodSignature;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 自定义切面，实现公共字段自动填充处理逻辑
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {

    /**
     * 切入点
     */
    @Pointcut("execution(* com.freshgo.mapper.*.*(..)) && @annotation(com.freshgo.annotation.AutoFill)")
    public void autoFillPointCut(){}


    /**
     * 前置通知,在通知中进行公共字段的赋值
     * @param joinPoint
     */
    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint){
        log.info("开始进行公共字段自动填充");

        //获取当前被拦截的方法上的数据库操作类型
        MethodSignature signature = (MethodSignature) joinPoint.getSignature(); //方法签名对象
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class); //获得方法上的注解对象
        OperationType operationType = autoFill.value(); //获得数据库操作类型
        String methodName = signature.getDeclaringTypeName() + "." + signature.getName();

        //获取到当前被拦截的方法的参数 -- 实体参数
        Object[] args = joinPoint.getArgs();
        if(args == null || args.length == 0){
            failAutoFill(methodName, null, operationType, null, "Mapper方法缺少实体参数", null);
        }

        Object entity = args[0];
        if(entity == null){
            failAutoFill(methodName, null, operationType, null, "Mapper方法实体参数为空", null);
        }

        //准备赋值的数据
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();
        if(currentId == null){
            failAutoFill(methodName, entity, operationType, null, "当前登录用户上下文为空", null);
        }

        //根据当前不同的操作类型,为对应的属性通过反射来赋值
        if(operationType == OperationType.INSERT){
            //为4个公共字段赋值
            try {
                Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME,LocalDateTime.class);
                Method setCreateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

                //通过反射为属性赋值
                setCreateTime.invoke(entity,now);
                setCreateUser.invoke(entity,currentId);
                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currentId);
            } catch (Exception e) {
                failAutoFill(methodName, entity, operationType, currentId, "INSERT公共字段反射赋值失败", e);
            }

        } else if (operationType == OperationType.UPDATE) {
            //为2个公共字段赋值
            try {
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

                //通过反射为属性赋值
                setUpdateTime.invoke(entity,now);
                setUpdateUser.invoke(entity,currentId);
            } catch (Exception e) {
                failAutoFill(methodName, entity, operationType, currentId, "UPDATE公共字段反射赋值失败", e);
            }
        }
    }

    private void failAutoFill(String methodName, Object entity, OperationType operationType, Long currentId, String reason, Exception e) {
        String entityType = entity == null ? "null" : entity.getClass().getName();
        log.error("公共字段自动填充失败: method={}, entityType={}, operationType={}, currentId={}, reason={}",
                methodName, entityType, operationType, currentId, reason, e);
        throw new AutoFillException(MessageConstant.AUTO_FILL_FAILED);
    }

}
