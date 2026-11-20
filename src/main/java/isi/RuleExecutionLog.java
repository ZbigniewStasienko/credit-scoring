package isi;

import java.util.ArrayList;
import java.util.List;

public class RuleExecutionLog {

    private final List<String> activatedRules;

    public RuleExecutionLog() {
        this.activatedRules = new ArrayList<>();
    }

    public void addActivatedRule(String activatedRule) {
        activatedRules.add(activatedRule);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();

        out.append("{");
        for (int i = 0; i < activatedRules.size(); i++) {
            out.append("(").append(i + 1).append(")").append(" ").append(activatedRules.get(i));
            if (i != activatedRules.size() - 1) {
                out.append(", ");
            }
        }
        out.append("}");

        return out.toString();
    }

}
