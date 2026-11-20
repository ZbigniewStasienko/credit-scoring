import isi.Client;
import isi.CreditDecision;
import isi.Decision;
import isi.FormOfEmployment;
import isi.Main;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {

    static Stream<Arguments> creditDecisionCases() {
        return Stream.of(
                Arguments.of("age 9", new Client(9, 2000, FormOfEmployment.UOP, 0, 0, 0), null),
                Arguments.of("age 10", new Client(10, 2000, FormOfEmployment.UOP, 0, 0, 0), null),
                Arguments.of("age 11", new Client(11, 2000, FormOfEmployment.UOP, 0, 0, 0), Decision.APPROVED)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("creditDecisionCases")
    void setsManagerExplanationOnlyForClientsOlderThanTen(String testName, Client client, Decision decisionMade) {
        CreditDecision decision = Main.makeDecision(client);

        assertEquals(decisionMade, decision.getDecision());
    }
}
