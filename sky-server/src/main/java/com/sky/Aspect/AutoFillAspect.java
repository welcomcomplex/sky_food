package com.sky.Aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import org.aspectj.lang.reflect.MethodSignature;  // ✅ 正确的导入
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointCut(){}

    @Before("autoFillPointCut()")
    public void before(JoinPoint joinPoint){
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = methodSignature.getMethod().getAnnotation(AutoFill.class);
        OperationType value = autoFill.value();

        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0){
            return;
        }
        Object object = args[0];
        log.info("开始进行数据填充");
        if (value == OperationType.INSERT){
            try{
                Method createTimeMethod = object.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                createTimeMethod.invoke(object, LocalDateTime.now());
                Method updateTimeMethod = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                updateTimeMethod.invoke(object, LocalDateTime.now());
                Method createUserMethod = object.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                createUserMethod.invoke(object, BaseContext.getCurrentId());
                Method updateUserMethod = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                updateUserMethod.invoke(object, BaseContext.getCurrentId());
            }catch (Exception e){
                log.error("数据填充出现错误", e);
            }
        } else if (value == OperationType.UPDATE) {
            try{
                Method updateTimeMethod = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                updateTimeMethod.invoke(object, LocalDateTime.now());
                Method updateUserMethod = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                updateUserMethod.invoke(object, BaseContext.getCurrentId());
            }catch (Exception e){
                log.error("数据填充出现错误", e);
            }
        }
    }
}
