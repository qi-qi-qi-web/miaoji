package edu.nxu.miaoji;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 应用入口的最小契约测试；需要数据库的集成验证见 deployment / DEVLOG 命令记录。
 */
class MiaojiApplicationTests {

    @Test
    void applicationClassDeclaresBootAutoConfiguration() {
        assertThat(MiaojiApplication.class.isAnnotationPresent(SpringBootApplication.class)).isTrue();
    }
}
