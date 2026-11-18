public class CreditDecision {
    private double scoring;
    private Decision decision;
    private String explanation;

    public double getScoring() {
        return scoring;
    }

    public void setScoring(double scoring) {
        this.scoring = scoring;
    }

    public Decision getDecision() {
        return decision;
    }

    public void setDecision(Decision decision) {
        this.decision = decision;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    @Override
    public String toString() {
        return "CreditDecision{" +
                "scoring=" + scoring +
                ", decision=" + decision +
                ", explanation='" + explanation + '\'' +
                '}';
    }
}
