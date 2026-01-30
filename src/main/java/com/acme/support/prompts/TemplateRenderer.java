package com.acme.support.prompts;

import java.util.Map;

public class TemplateRenderer {
    public String render(String template, Map<String, Object> vars) {
        String out = template;
        for (var e : vars.entrySet()) {
            out = out.replace("{{" + e.getKey() + "}}", String.valueOf(e.getValue()));
        }
        return out;
    }
}
