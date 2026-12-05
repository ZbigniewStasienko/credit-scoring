import isi.Client;
import isi.CreditDecision;
import isi.Decision;
import isi.Main;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static isi.Decision.APPROVED;
import static isi.Decision.MANUAL_REVIEW;
import static isi.Decision.REJECTED;
import static isi.FormOfEmployment.B2B;
import static isi.FormOfEmployment.UOP;
import static isi.FormOfEmployment.UZ;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    static Stream<Arguments> creditDecisionCases() {
        String approved = "wynik co najmniej 10 pkt";
        String review = "wynik od 0 do poniżej 10 pkt";
        String rejected = "wynik poniżej 0 pkt";

        return Stream.of(
                Arguments.of("Osoba niepełnoletnia (17 lat), UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(17, 9000, UOP, 0, 0, 20),
                        REJECTED, 18.0, "veto reguły nr 1 (wiek 17 lat, wymagane minimum 18 lat)", List.of("[1]", "[7]", "[9]", "[11]", "[15]", "[19]", "[23]")
                ),
                Arguments.of("41 lat, UOP, dochód 7 300 zł/mies., jeden kredyt, brak opóźnień, zadłużenie 60%",
                        new Client(41, 7300, UOP, 1, 0, 60),
                        APPROVED, 10.0, approved, List.of("[3]", "[6]", "[9]", "[11]", "[17]", "[20]", "[23]")
                ),
                Arguments.of("52 lata, UOP, dochód 12 500 zł/mies., dwa kredyty, trzy opóźnienia, zadłużenie 30%",
                        new Client(52, 12500, UOP, 2, 3, 30),
                        MANUAL_REVIEW, 0.0, review, List.of("[3]", "[8]", "[9]", "[13]", "[16]", "[21]", "[23]")
                ),
                Arguments.of("32 lata, UZ, dochód 4 600 zł/mies., brak kredytów, jedno opóźnienie, zadłużenie 20%",
                        new Client(32, 4600, UZ, 0, 1, 20),
                        MANUAL_REVIEW, 4.0, review, List.of("[3]", "[5]", "[10]", "[12]", "[15]", "[19]", "[23]")
                ),
                Arguments.of("23 lata, B2B, dochód 2 800 zł/mies., cztery kredyty, sześć opóźnień, zadłużenie 85%",
                        new Client(23, 2800, B2B, 4, 6, 85),
                        REJECTED, -24.0, rejected, List.of("[2]", "[4]", "[10]", "[14]", "[18]", "[22]", "[23]")
                )
        );
    }

    @ParameterizedTest(name = "{0} → {2}")
    @MethodSource("creditDecisionCases")
    void makesCreditDecision(String testName, Client client, Decision expectedDecision, double expectedScore, String expectedReason, List<String> expectedEntries) {
        CreditDecision result = Main.makeDecision(client);

        assertEquals(expectedDecision, result.getDecision());
        assertEquals(expectedScore, result.getScoring());
        assertTrue(result.getRuleExecutionLog().toString().contains(expectedReason));
        String log = result.getRuleExecutionLog().toString();
        assertTrue(log.contains(expectedReason));
        for (String entry : expectedEntries) {
            assertTrue(log.contains(entry), log);
        }
    }

    @Test
    void rejectsUnderageClientDespiteHighScore() {
        Client client = new Client(16, 6000, UOP, 0, 0, 20);

        CreditDecision result = Main.makeDecision(client);

        assertTrue(result.getScoring() >= 10);
        assertEquals(REJECTED, result.getDecision());
    }
}
