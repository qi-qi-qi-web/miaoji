package edu.nxu.miaoji.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StaticResourceConfigTest {

    @TempDir
    Path tempDir;

    @Test
    void exposesOnlyTheConfiguredUploadsPrefixOnANormalizedRoot() {
        StaticResourceConfig config = new StaticResourceConfig(tempDir.resolve("nested/../uploads").toString());

        assertThat(StaticResourceConfig.UPLOAD_PATTERN).isEqualTo("/uploads/**");
        assertThat(config.getUploadRoot()).isEqualTo(tempDir.resolve("uploads").toAbsolutePath().normalize());
    }
}
