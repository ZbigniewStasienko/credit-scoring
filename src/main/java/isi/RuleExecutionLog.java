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
        return "{" + String.join("; ", activatedRules) + "}";
    }

}
