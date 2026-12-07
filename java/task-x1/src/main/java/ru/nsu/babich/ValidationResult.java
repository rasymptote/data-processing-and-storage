package ru.nsu.babich;

import java.util.List;

public record ValidationResult(List<String> issues) {

    public ValidationResult {
        issues = List.copyOf(issues);
    }

    @Override
    public String toString() {
        if (issues.isEmpty()) {
            return "No consistency issues.";
        }
        StringBuilder text = new StringBuilder("Consistency issues (" + issues.size() + "):\n");
        for (String issue : issues) {
            text.append("  - ").append(issue).append('\n');
        }
        return text.toString().stripTrailing();
    }
}
