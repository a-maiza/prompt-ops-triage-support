package com.acme.support.prompts;

import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

@Service
public class PromptRegistry {
    private final ObjectMapper om = new ObjectMapper(new YAMLFactory());

    public PromptSpec load(String promptKey) {
        String path = "prompts/" + promptKey;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new IllegalArgumentException("Prompt not found on classpath: " + path);
            }
            return om.readValue(is, PromptSpec.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load prompt: " + path, e);
        }
    }
}
