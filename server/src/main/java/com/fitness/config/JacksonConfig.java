package com.fitness.config;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 全局 JSON 时间格式配置。
 * <p>
 * 说明：application.yml 中的 spring.jackson.date-format 只对 java.util.Date 生效，
 * 对 JSR-310 的 LocalDateTime 无效（Spring Boot 默认输出 ISO-8601 带纳秒，
 * 如 "2026-08-04T13:58:01.403841"），客户端解析困难。
 * 此处统一将 LocalDateTime 序列化/反序列化为 "yyyy-MM-dd HH:mm:ss"。
 */
@Configuration
public class JacksonConfig {

    public static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public Jackson2ObjectMapperBuilder jacksonBuilder() {
        JavaTimeModule module = new JavaTimeModule();
        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATETIME));
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATETIME));
        return new Jackson2ObjectMapperBuilder()
                .modules(module)
                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .simpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }
}
