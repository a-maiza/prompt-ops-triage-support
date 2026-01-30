package com.acme.support.llm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DummyLlmClient implements LlmClient {
    private static final Logger log = LoggerFactory.getLogger(DummyLlmClient.class);

    @Override
    public String complete(String system, String user, Map<String, Object> modelParams) {
        log.info("DummyLlmClient called. modelParams={}", modelParams);
        log.debug("SYSTEM:\n{}", system);
        log.debug("USER:\n{}", user);

        // Logique très simple de démo (tu remplaceras par un vrai client LLM ensuite)
        boolean looksBilling = user.toLowerCase().contains("refund")
                || user.toLowerCase().contains("invoice")
                || user.toLowerCase().contains("charged")
                || user.toLowerCase().contains("facture")
                || user.toLowerCase().contains("remboursement");

        if (looksBilling) {
            return """
        {
          "category":"billing",
          "priority":"P1",
          "sentiment":"angry",
          "routing":{"team":"Support","queue":"Billing"},
          "actions":["ask_for_invoice","verify_payment"],
          "draft_reply":"Bonjour, pouvez-vous partager votre numéro de facture et la date de prélèvement ? Nous allons vérifier la double facturation et revenir vers vous rapidement.",
          "needs_more_info":true,
          "questions":["Quel est le numéro de facture ?","Quelle est la date et le montant du prélèvement ?"]
        }
        """;
        }

        return """
      {
        "category":"howto",
        "priority":"P2",
        "sentiment":"neutral",
        "routing":{"team":"Support","queue":"General"},
        "actions":["send_help_article"],
        "draft_reply":"Bonjour, merci pour votre message. Pouvez-vous préciser votre version de l’application et ce que vous essayez d’accomplir ? Je vous partagerai la procédure adaptée.",
        "needs_more_info":true,
        "questions":["Quelle est la version de l’application ?","Quel est le résultat attendu et le résultat obtenu ?"]
      }
      """;
    }
}
