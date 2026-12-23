package edu.nxu.miaoji.config;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

/**
 * 统一接口中 LocalDateTime 的文本格式。
 *
 * <p>Boot 4 使用 Jackson 3（tools.jackson），因此这里直接扩展 JsonMapper 的构建器。
 * 数据库 DATETIME 按 Asia/Shanghai 的服务端本地时间写入与返回，API 不暴露时间戳或 ISO 的 T 分隔格式。</p>
 */
@Configuration(proxyBeanMethods = false)
public class JacksonTimeConfig {

    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String TIME_ZONE = "Asia/Shanghai";

    @Bean
    public JsonMapperBuilderCustomizer miaojiDateTimeCustomizer() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);
        return builder -> {
            SimpleModule module = new SimpleModule("miaoji-date-time");
            module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter));
            module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
            builder.addModule(module);
            builder.defaultTimeZone(TimeZone.getTimeZone(TIME_ZONE));
        };
    }
}
