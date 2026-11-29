package com.campus.erp.ai.tool;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Registry — only registered tools can execute. No reflection, no dynamic classloading.
 */
@Component
public class ToolRegistry {

    private final Map<String, Tool> tools;

    public ToolRegistry(Collection<Tool> toolBeans) {
        this.tools = toolBeans.stream()
            .collect(Collectors.toMap(Tool::getName, Function.identity()));
    }

    public Optional<Tool> get(String name) {
        if (name == null) return Optional.empty();
        return Optional.ofNullable(tools.get(name));
    }

    public Collection<Tool> all() {
        return tools.values();
    }

    public String describeForPrompt() {
        StringBuilder sb = new StringBuilder();
        for (Tool t : tools.values()) {
            sb.append("- ").append(t.getName()).append(": ").append(t.getDescription())
              .append(" Input schema: ").append(t.getInputSchema()).append("\n");
        }
        return sb.toString();
    }
}
