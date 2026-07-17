package com.freshgo.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogAspectTest {

    @Test
    void masksSensitiveFieldsRecursively() throws Exception {
        LogAspect logAspect = new LogAspect(new ObjectMapper());
        Method toJson = LogAspect.class.getDeclaredMethod("toJson", Object.class);
        toJson.setAccessible(true);

        Map<String, Object> login = new LinkedHashMap<>();
        login.put("username", "admin");
        login.put("password", "plain-password");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("token", "jwt-token-value");
        response.put("data", login);

        String json = (String) toJson.invoke(logAspect, response);

        assertFalse(json.contains("plain-password"));
        assertFalse(json.contains("jwt-token-value"));
        assertTrue(json.contains("******"));
        assertTrue(json.contains("admin"));
    }
}
