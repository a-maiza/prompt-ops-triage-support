package com.acme.support.service;

import com.acme.support.llm.LlmClient;
import com.acme.support.prompts.PromptRegistry;
import org.junit.jupiter.api.Test;

import static org.springframework.test.util.AssertionErrors.assertEquals;
import static org.springframework.test.util.AssertionErrors.assertTrue;

public class TriageServiceTest {
    @Test
    void triage_returns_valid_json_and_expected_fields() {
        // given
        var llm = (LlmClient) (system, user, params) -> """
    {"category":"billing","priority":"P1","sentiment":"angry",
     "routing":{"team":"Support","queue":"Billing"},
     "actions":["ask_for_invoice"],"needs_more_info":true,"questions":["Invoice number?"]}
  """;

        var service = new TriageService(registry, renderer, llm);

        // when
        var out = service.triage(ticket, "triage_v1.yaml");

        // then
        assertEquals("billing", out.get("category").asText());
        assertTrue(out.has("routing"));
    }
}
