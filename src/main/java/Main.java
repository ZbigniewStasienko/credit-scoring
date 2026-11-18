import uewroc.iwb.isi.Client;
import uewroc.iwb.isi.CreditDecision;

public class Main {

    public static void main(String[] args) {
        ClientReader reader = new ClientReader();
        Client client = reader.readClientData();
        CreditDecision creditDecision = makeDecision(client);

        System.out.println("Wynik:");
        System.out.println(creditDecision);
    }

    static CreditDecision makeDecision(Client client) {
        DecisionService decisionService = new DecisionService();
        CreditDecision creditDecision = new CreditDecision();
        decisionService.decide(client, creditDecision);
        return creditDecision;
    }
}
