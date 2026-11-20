package isi;

import java.util.HashMap;
import java.util.Map;

public class RuleExecutionLog {

    private final Map<Integer, String> activatedRules;

    public RuleExecutionLog() {
        this.activatedRules = new HashMap<>();
    }

    public void addActivatedRule(String activatedRule) {
        activatedRules.put(activatedRules.size(), activatedRule);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < activatedRules.size(); i++) {
            out.append(i).append(" ").append(activatedRules.get(i));
        }

        return out.toString();
    }

}
