package com.acme.support.llm;

import java.util.Map;

public interface LlmClient {
    /**
     * @param system Instructions système (règles globales)
     * @param user   Message utilisateur rendu via template (ticket, contexte, etc.)
     * @param modelParams Paramètres modèle (temp, max_tokens, etc.)
     * @return Réponse brute du LLM (attendue JSON strict)
     */
    String complete(String system, String user, Map<String, Object> modelParams);
}
