package edu.nxu.miaoji.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class JacksonTimeConfigTest {

    private final JsonMapper mapper;

    JacksonTimeConfigTest() {
        JsonMapper.Builder builder = JsonMapper.builder();
        new JacksonTimeConfig().miaojiDateTimeCustomizer().customize(builder);
        this.mapper = builder.build();
    }

    @Test
    void serializesAndDeserializesUsingTheApiPattern() throws Exception {
        LocalDateTime time = LocalDateTime.of(2026, 12, 23, 18, 30, 5);

        String json = mapper.writeValueAsString(new TimePayload(time));
        TimePayload restored = mapper.readValue(json, TimePayload.class);

        assertThat(json).isEqualTo("{\"createdAt\":\"2026-12-23 18:30:05\"}");
        assertThat(restored.createdAt()).isEqualTo(time);
    }

    record TimePayload(LocalDateTime createdAt) {
    }
}
