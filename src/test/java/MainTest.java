import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import uewroc.iwb.isi.Client;
import uewroc.iwb.isi.CreditDecision;
import uewroc.iwb.isi.FormOfEmployment;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Named.named;

class MainTest {

    static Stream<Arguments> creditDecisionCases() {
        return Stream.of(
                Arguments.of(named("age 9", new Client(9, 2000, FormOfEmployment.UOP, 0, 0, 0)), null),
                Arguments.of(named("age 10", new Client(10, 2000, FormOfEmployment.UOP, 0, 0, 0)), null),
                Arguments.of(named("age 11", new Client(11, 2000, FormOfEmployment.UOP, 0, 0, 0)), "Manager")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("creditDecisionCases")
    void setsManagerExplanationOnlyForClientsOlderThanTen(Client client, String expectedExplanation) {
        CreditDecision decision = Main.makeDecision(client);

        assertEquals(expectedExplanation, decision.getExplanation());
    }
}
