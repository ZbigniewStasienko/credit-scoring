package isi;

public class CreditDecision {
    double scoring;
    Decision decision;
    RuleExecutionLog ruleExecutionLog;

    public CreditDecision() {
        ruleExecutionLog = new RuleExecutionLog();
    }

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

    public void addExecutedRule(String ruleExecutionLog) {
        this.ruleExecutionLog.addActivatedRule(ruleExecutionLog);
    }

    @Override
    public String toString() {
        return "scoring=" + scoring +
                ", decision=" + decision +
                ", activated rules=" + ruleExecutionLog.toString();
    }
}
