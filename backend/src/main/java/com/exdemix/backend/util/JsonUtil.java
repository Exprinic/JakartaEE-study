// utils/JsonUtil.java
package com.exdemix.backend.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class JsonUtil {
    

    private static final ObjectMapper objectMapper;
    
    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }
    
    // 从请求体读取 JSON 并反序列化为对象
    public static <T> T readJson(HttpServletRequest request, Class<T> clazz) 
            throws IOException {
        StringBuilder jsonBody = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBody.append(line);
            }
        }
        
        return objectMapper.readValue(jsonBody.toString(), clazz);
    }
    
    // 将对象序列化为 JSON 并写入响应
    public static void writeJson(HttpServletResponse response, Object obj) 
            throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try (PrintWriter writer = response.getWriter()) {
            String json = objectMapper.writeValueAsString(obj);
            writer.write(json);
            writer.flush();
        }
    }
    
    // 通用的成功响应方法
    public static void writeSuccess(HttpServletResponse response, Object data, String message) 
            throws IOException {
        ApiResponse<Object> apiResponse = new ApiResponse<>(
            200, 
            message != null ? message : "成功", 
            data, 
            System.currentTimeMillis()
        );
        writeJson(response, apiResponse);
    }
    
    // 通用的错误响应方法
    public static void writeError(HttpServletResponse response, int code, String message) 
            throws IOException {
        ApiResponse<Void> apiResponse = new ApiResponse<>(
            code, 
            message, 
            null, 
            System.currentTimeMillis()
        );
        writeJson(response, apiResponse);
    }
    
    // 通用的响应数据模型
    @Data
    public static class ApiResponse<T> {
        private int code;
        private String message;
        private T data;
        private long timestamp;
        
        public ApiResponse() {}
        
        public ApiResponse(int code, String message, T data, long timestamp) {
            this.code = code;
            this.message = message;
            this.data = data;
            this.timestamp = timestamp;
        }
    }
}