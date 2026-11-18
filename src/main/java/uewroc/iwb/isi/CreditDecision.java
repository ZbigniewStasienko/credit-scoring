package uewroc.iwb.isi;

public class CreditDecision {
    double scoring;
    Decision decision;
    String explanation;

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    @Override
    public String toString() {
        return "scoring=" + scoring +
                ", decision=" + decision +
                ", explanation=" + explanation;
    }
}
