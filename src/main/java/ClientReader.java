import uewroc.iwb.isi.Client;
import uewroc.iwb.isi.FormOfEmployment;

import java.util.Scanner;

public class ClientReader {

    public Client readClientData() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Podaj swoj wiek: ");
        int age = scanner.nextInt();

        System.out.println("Podaj miesięczny dochód: ");
        double monthlyIncome = scanner.nextDouble();

        System.out.println("Podaj forme zatrudnienia (UOP, UZ, B2B): ");
        FormOfEmployment formOfEmployment = FormOfEmployment.valueOf(scanner.next());

        System.out.println("Podaj liczbe aktywnych kredytów: ");
        int numOfActiveCredits = scanner.nextInt();

        System.out.println("Podaj liczbe opóźnień w spłacie: ");
        int daysOfDelayOfPayment = scanner.nextInt();

        System.out.println("Podaj aktualne zadłużenie: ");
        double currentDebt = scanner.nextDouble();

        return new Client(age, monthlyIncome, formOfEmployment, numOfActiveCredits, daysOfDelayOfPayment, currentDebt);
    }
}
