import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        //Client client = readClientData();
        Client client = new Client();
        client.age = 15;

        DecisionService decisionService = new DecisionService();
        CreditDecision creditDecision = new CreditDecision();
        decisionService.decide(client, creditDecision);

        System.out.println("Result:");
        System.out.println(creditDecision);
    }

    private static Client readClientData() {
        Scanner scanner = new Scanner(System.in);
        Client client = new Client();

        System.out.println("Podaj swoj wiek: ");
        client.age = scanner.nextInt();

        System.out.println("Podaj miesięczny dochód: ");
        client.monthlyIncome = scanner.nextDouble();

        System.out.println("Podaj forme zatrudnienia (UOP, UZ, B2B): ");
        client.formOfEmployment = FormOfEmployment.valueOf(scanner.nextLine());

        System.out.println("Podaj liczbe aktywnych kredytów: ");
        client.numOfActiveCredits = scanner.nextInt();

        System.out.println("Podaj liczbe opóźnień w spłacie: ");
        client.daysOfDelayOfPayment = scanner.nextInt();

        System.out.println("Podaj aktualne zadłużenie: ");
        client.currentDebt = scanner.nextDouble();

        return client;
    }
}
