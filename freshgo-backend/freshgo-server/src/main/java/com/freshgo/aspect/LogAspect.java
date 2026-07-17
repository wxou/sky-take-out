package com.freshgo.aspect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class LogAspect {

    private static final String MASK = "******";
    private static final Set<String> SENSITIVE_FIELDS = new HashSet<>(Arrays.asList(
            "password", "oldpassword", "newpassword", "token", "authorization", "authentication",
            "secret", "accesskeyid", "accesskeysecret", "apiv3key", "privatekey"
    ));

    private final ObjectMapper objectMapper;

    public LogAspect(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Pointcut("execution(* com.freshgo.controller..*.*(..))")
    public void controllerLog() {}

    @Around("controllerLog()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = signature.getName();
        Object[] args = joinPoint.getArgs();

        // 只序列化可序列化的参数（排除 HttpServletRequest/Response 等）
        String params = serializeArgs(args);

        long startTime = System.currentTimeMillis();
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            long cost = System.currentTimeMillis() - startTime;
            log.warn("异常: {}.{} | 参数: {} | 耗时: {}ms | 异常: {}: {}",
                    className, methodName, params, cost, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }

        long cost = System.currentTimeMillis() - startTime;
        String resultStr = serializeResult(result);

        log.info("请求: {}.{} | 参数: {} | 耗时: {}ms | 响应: {}",
                className, methodName, params, cost, resultStr);

        return result;
    }

    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        return Arrays.stream(args)
                .filter(arg -> !(arg instanceof HttpServletRequest)
                        && !(arg instanceof HttpServletResponse))
                .map(this::toJson)
                .collect(Collectors.joining(", ", "[", "]"));
    }

    private String serializeResult(Object result) {
        return toJson(result);
    }

    private String toJson(Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            JsonNode jsonNode = objectMapper.valueToTree(obj);
            maskSensitiveFields(jsonNode);
            return objectMapper.writeValueAsString(jsonNode);
        } catch (Exception e) {
            return "<unserializable:" + obj.getClass().getSimpleName() + ">";
        }
    }

    private void maskSensitiveFields(JsonNode node) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if (isSensitive(field.getKey())) {
                    objectNode.put(field.getKey(), MASK);
                } else {
                    maskSensitiveFields(field.getValue());
                }
            }
        } else if (node.isArray()) {
            node.forEach(this::maskSensitiveFields);
        }
    }

    private boolean isSensitive(String fieldName) {
        String normalized = fieldName.replace("-", "")
                .replace("_", "")
                .toLowerCase();
        return SENSITIVE_FIELDS.contains(normalized);
    }
}
