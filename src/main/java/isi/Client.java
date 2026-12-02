package isi;

public class Client {

    int age;
    double monthlyIncome;
    FormOfEmployment formOfEmployment;
    int numOfActiveCredits;
    int numOfDelayedPayments;
    int debtPercent;

    public Client(int age, double monthlyIncome, FormOfEmployment formOfEmployment,
                  int numOfActiveCredits, int numOfDelayedPayments, int debtPercent) {
        this.age = age;
        this.monthlyIncome = monthlyIncome;
        this.formOfEmployment = formOfEmployment;
        this.numOfActiveCredits = numOfActiveCredits;
        this.numOfDelayedPayments = numOfDelayedPayments;
        this.debtPercent = debtPercent;
    }

    public int getNumOfActiveCredits() {
        return numOfActiveCredits;
    }

    public void setNumOfActiveCredits(int numOfActiveCredits) {
        this.numOfActiveCredits = numOfActiveCredits;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public FormOfEmployment getFormOfEmployment() {
        return formOfEmployment;
    }

    public void setFormOfEmployment(FormOfEmployment formOfEmployment) {
        this.formOfEmployment = formOfEmployment;
    }

    public int getNumOfDelayedPayments() {
        return numOfDelayedPayments;
    }

    public void setNumOfDelayedPayments(int numOfDelayedPayments) {
        this.numOfDelayedPayments = numOfDelayedPayments;
    }

    public int getDebtPercent() {
        return debtPercent;
    }

    public void setDebtPercent(int debtPercent) {
        this.debtPercent = debtPercent;
    }

}
