// utils/JsonUtil.java
package com.exdemix.backend.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * JSON  工具类
 */
public class JsonUtil {
    /**
     * ObjectMapper 用于 JSON 序列化和反序列化
     */
    private static final ObjectMapper objectMapper;
    
    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * 从请求中读取 JSON 数据
     * @param request 请求
     * @param clazz 目标对象类
     * @return 目标对象
     * @param <T> 目标对象类型
     * @throws IOException 读取请求体时发生的异常
     */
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

    /**
     * 将对象写入响应
     * @param response 响应
     * @param obj 要写入的响应对象
     * @throws IOException 写入响应时发生的异常
     */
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

    /**
     * 响应成功
     * @param response 响应
     * @param data 数据
     * @param message 消息
     * @throws IOException 响应时发生的异常
     */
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

    /**
     * 响应错误
     * @param response 响应
     * @param code 错误码
     * @param message 错误消息
     * @throws IOException 响应时发生的异常
     */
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

    /**
     * API 响应对象
     * @param <T> 数据类型
     */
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