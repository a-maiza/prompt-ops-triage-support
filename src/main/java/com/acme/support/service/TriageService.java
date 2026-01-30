package com.acme.support.service;

import com.acme.support.domain.Ticket;
import com.acme.support.llm.LlmClient;
import com.acme.support.prompts.PromptRegistry;
import com.acme.support.prompts.TemplateRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import java.util.Map;

public class TriageService {
    private static final Logger log = LoggerFactory.getLogger(TriageService.class);

    private final PromptRegistry registry;
    private final TemplateRenderer renderer;
    private final LlmClient llm;
    private final ObjectMapper json = new ObjectMapper();

    public TriageService(PromptRegistry registry, TemplateRenderer renderer, LlmClient llm) {
        this.registry = registry;
        this.renderer = renderer;
        this.llm = llm;
    }

    public JsonNode triage(Ticket ticket, String promptKey) {
        var spec = registry.load(promptKey);

        String user = renderer.render(spec.userTemplate(), Map.of(
                "id", ticket.id(),
                "subject", ticket.subject(),
                "body", ticket.body(),
                "language", ticket.language(),
                "customer_tier", ticket.customerTier(),
                "sla_hours_remaining", ticket.slaHoursRemaining(),
                "tags", ticket.tags()
        ));

        String promptHash = sha256(spec.system() + "\n" + spec.userTemplate() + "\n" + spec.outputSchema());

        long t0 = System.currentTimeMillis();
        String raw = llm.complete(spec.system(), user, spec.modelDefaults());
        long t1 = System.currentTimeMillis();

        log.info("triage done prompt={} name={} version={} hash={} latencyMs={}",
                promptKey, spec.name(), spec.version(), promptHash, (t1 - t0));

        // Parsing strict
        JsonNode out;
        try {
            out = json.readTree(raw);
        } catch (Exception e) {
            log.error("LLM returned invalid JSON. prompt={} raw={}", promptKey, raw);
            throw new IllegalArgumentException("Invalid JSON returned by LLM", e);
        }

        // Validations minimales (tu ajouteras JSON Schema ensuite)
        requireField(out, "category");
        requireField(out, "priority");
        requireField(out, "routing");
        requireField(out, "actions");
        requireField(out, "needs_more_info");

        return out;
    }

    private static void requireField(JsonNode node, String field) {
        if (node == null || !node.has(field) || node.get(field).isNull()) {
            throw new IllegalArgumentException("Missing required field in LLM output: " + field);
        }
    }

    private static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "sha256_error";
        }
    }
}
