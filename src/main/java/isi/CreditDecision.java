package isi;

public class CreditDecision {
    double scoring;
    Decision decision;
    RuleExecutionLog ruleExecutionLog;

    public Decision getDecision() {
        return decision;
    }

    public void setDecision(Decision decision) {
        this.decision = decision;
    }

    public double getScoring() {
        return scoring;
    }

    public void setScoring(double scoring) {
        this.scoring = scoring;
    }

    public RuleExecutionLog getRuleExecutionLog() {
        return ruleExecutionLog;
    }

    public void setRuleExecutionLog(RuleExecutionLog ruleExecutionLog) {
        this.ruleExecutionLog = ruleExecutionLog;
    }

    @Override
    public String toString() {
        return "scoring=" + scoring +
                ", decision=" + decision +
                ", explanation=" + ruleExecutionLog.toString();
    }
}
