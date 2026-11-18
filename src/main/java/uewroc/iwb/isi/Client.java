package uewroc.iwb.isi;

public class Client {
    int age;
    double monthlyIncome;
    FormOfEmployment formOfEmployment;
    int numOfActiveCredits;
    int daysOfDelayOfPayment;
    double currentDebt;

    public Client() {
    }

    public Client(int age, double monthlyIncome, FormOfEmployment formOfEmployment,
                  int numOfActiveCredits, int daysOfDelayOfPayment, double currentDebt) {
        this.age = age;
        this.monthlyIncome = monthlyIncome;
        this.formOfEmployment = formOfEmployment;
        this.numOfActiveCredits = numOfActiveCredits;
        this.daysOfDelayOfPayment = daysOfDelayOfPayment;
        this.currentDebt = currentDebt;
    }

    public int getAge() {
        return age;
    }
}
