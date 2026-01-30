package com.acme.support.prompts;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public record PromptSpec(
        String name,
        String version,
        @JsonProperty("model_defaults") Map<String, Object> modelDefaults,
        String system,
        @JsonProperty("output_schema") String outputSchema,
        @JsonProperty("user_template") String userTemplate
) {}
