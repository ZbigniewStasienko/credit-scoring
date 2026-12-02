import isi.Client;
import isi.CreditDecision;
import isi.Decision;
import isi.Main;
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
                Arguments.of("35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(35, 9000, UOP, 0, 0, 20),
                        APPROVED, 19.0, approved, List.of("[7]")
                ),
                Arguments.of("30 lat, UZ, dochód 6 000 zł/mies., jeden kredyt, jedno opóźnienie, zadłużenie 20%",
                        new Client(30, 6000, UZ, 1, 1, 20),
                        MANUAL_REVIEW, 5.0, review, List.of("[10]")
                ),
                Arguments.of("30 lat, UOP, dochód 6 000 zł/mies., jeden kredyt, jedno opóźnienie, zadłużenie 20%",
                        new Client(30, 6000, UOP, 1, 1, 20),
                        MANUAL_REVIEW, 7.0, review, List.of("[9]")
                ),
                Arguments.of("30 lat, UOP, dochód 4 500 zł/mies., dwa kredyty, jedno opóźnienie, zadłużenie 45%",
                        new Client(30, 4500, UOP, 2, 1, 45),
                        MANUAL_REVIEW, 0.0, review, List.of("[16] zadłużenie 45%, -1 pkt")
                ),
                Arguments.of("30 lat, B2B, dochód 4 500 zł/mies., dwa kredyty, jedno opóźnienie, zadłużenie 45%",
                        new Client(30, 4500, B2B, 2, 1, 45),
                        REJECTED, -2.0, rejected, List.of("[10]")
                ),
                Arguments.of("Cztery opóźnienia przy dochodzie 9 000 zł/mies., 40 lat, UOP, brak kredytów, zadłużenie 20%",
                        new Client(40, 9000, UOP, 0, 4, 20),
                        MANUAL_REVIEW, 5.0, review, List.of(
                                "{(1) [8] dochód 9000.0 PLN, liczba opóźnień 4, +1 pkt",
                                "[3] wiek 40 lat, +2 pkt",
                                "[9] forma zatrudnienia UOP, +4 pkt",
                                "[19] liczba aktywnych kredytów 0, +2 pkt",
                                "[13] liczba opóźnień 4, -4 pkt",
                                "[15] zadłużenie 20%, 0 pkt")
                ),
                Arguments.of("Osoba niepełnoletnia (17 lat), UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(17, 9000, UOP, 0, 0, 20),
                        REJECTED, 17.0, "veto reguły nr 1 (wiek 17 lat, wymagane minimum 18 lat)", List.of("{(1) [1]")
                ),
                Arguments.of("22 lata, UZ, dochód 2 500 zł/mies., pięć kredytów, osiem opóźnień, zadłużenie 90%",
                        new Client(22, 2500, UZ, 5, 8, 90),
                        REJECTED, -24.0, rejected, List.of("[14]")
                ),

                Arguments.of("Zadłużenie 29% przy dochodzie 6 000 zł/mies., 30 lat, UOP, brak kredytów, jedno opóźnienie",
                        new Client(30, 6000, UOP, 0, 1, 29),
                        APPROVED, 10.0, approved, List.of("[15]")
                ),
                Arguments.of("Zadłużenie 30% przy dochodzie 6 000 zł/mies., 30 lat, UOP, brak kredytów, jedno opóźnienie",
                        new Client(30, 6000, UOP, 0, 1, 30),
                        MANUAL_REVIEW, 9.0, review, List.of("[16]")
                ),
                Arguments.of("Zadłużenie 29% przy dochodzie 4 500 zł/mies., 30 lat, B2B, jeden kredyt, jedno opóźnienie",
                        new Client(30, 4500, B2B, 1, 1, 29),
                        MANUAL_REVIEW, 0.0, review, List.of("[15]")
                ),
                Arguments.of("Zadłużenie 30% przy dochodzie 4 500 zł/mies., 30 lat, B2B, jeden kredyt, jedno opóźnienie",
                        new Client(30, 4500, B2B, 1, 1, 30),
                        REJECTED, -1.0, rejected, List.of("[16]")
                ),
                Arguments.of("Osoba po ukończeniu 18 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(18, 9000, UOP, 0, 0, 20),
                        APPROVED, 15.0, approved, List.of("[2]")
                ),
                Arguments.of("24 lata, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(24, 9000, UOP, 0, 0, 20),
                        APPROVED, 15.0, approved, List.of("[2]")
                ),
                Arguments.of("25 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(25, 9000, UOP, 0, 0, 20),
                        APPROVED, 19.0, approved, List.of("[3]")
                ),
                Arguments.of("Dochód 2 999,99 zł/mies., 35 lat, UOP, brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(35, 2999.99, UOP, 0, 0, 20),
                        MANUAL_REVIEW, 7.0, review, List.of("[4]")
                ),
                Arguments.of("Dochód 3 000 zł/mies., 35 lat, UOP, brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(35, 3000, UOP, 0, 0, 20),
                        APPROVED, 11.0, approved, List.of("[5]")
                ),
                Arguments.of("Dochód 4 999,99 zł/mies., 35 lat, UOP, brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(35, 4999.99, UOP, 0, 0, 20),
                        APPROVED, 11.0, approved, List.of("[5]")
                ),
                Arguments.of("Dochód 5 000 zł/mies., 35 lat, UOP, brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(35, 5000, UOP, 0, 0, 20),
                        APPROVED, 16.0, approved, List.of("[6]")
                ),
                Arguments.of("Dochód 7 999,99 zł/mies., 35 lat, UOP, brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(35, 7999.99, UOP, 0, 0, 20),
                        APPROVED, 16.0, approved, List.of("[6]")
                ),
                Arguments.of("Dochód 8 000 zł/mies., 35 lat, UOP, brak kredytów i opóźnień, zadłużenie 20%",
                        new Client(35, 8000, UOP, 0, 0, 20),
                        APPROVED, 19.0, approved, List.of("[7]")
                ),
                Arguments.of("Zadłużenie 0%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 0),
                        APPROVED, 19.0, approved, List.of("[15]")
                ),
                Arguments.of("Zadłużenie 29%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 29),
                        APPROVED, 19.0, approved, List.of("[15]")
                ),
                Arguments.of("Zadłużenie 30%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 30),
                        APPROVED, 18.0, approved, List.of("[16]")
                ),
                Arguments.of("Zadłużenie 59%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 59),
                        APPROVED, 18.0, approved, List.of("[16]")
                ),
                Arguments.of("Zadłużenie 60%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 60),
                        APPROVED, 16.0, approved, List.of("[17]")
                ),
                Arguments.of("Zadłużenie 84%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 84),
                        APPROVED, 16.0, approved, List.of("[17]")
                ),
                Arguments.of("Zadłużenie 85%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 85),
                        APPROVED, 13.0, approved, List.of("[18]")
                ),
                Arguments.of("Zadłużenie 100%, 35 lat, UOP, dochód 9 000 zł/mies., brak kredytów i opóźnień",
                        new Client(35, 9000, UOP, 0, 0, 100),
                        APPROVED, 13.0, approved, List.of("[18]")
                ),
                Arguments.of("Brak aktywnych kredytów, 35 lat, UOP, dochód 9 000 zł/mies., brak opóźnień, zadłużenie 20%",
                        new Client(35, 9000, UOP, 0, 0, 20),
                        APPROVED, 19.0, approved, List.of("[19]")
                ),
                Arguments.of("Jeden aktywny kredyt, 35 lat, UOP, dochód 9 000 zł/mies., brak opóźnień, zadłużenie 20%",
                        new Client(35, 9000, UOP, 1, 0, 20),
                        APPROVED, 16.0, approved, List.of("[20]")
                ),
                Arguments.of("Dwa aktywne kredyty, 35 lat, UOP, dochód 9 000 zł/mies., brak opóźnień, zadłużenie 20%",
                        new Client(35, 9000, UOP, 2, 0, 20),
                        APPROVED, 15.0, approved, List.of("[21]")
                ),
                Arguments.of("Trzy aktywne kredyty, 35 lat, UOP, dochód 9 000 zł/mies., brak opóźnień, zadłużenie 20%",
                        new Client(35, 9000, UOP, 3, 0, 20),
                        APPROVED, 15.0, approved, List.of("[21]")
                ),
                Arguments.of("Cztery aktywne kredyty, 35 lat, UOP, dochód 9 000 zł/mies., brak opóźnień, zadłużenie 20%",
                        new Client(35, 9000, UOP, 4, 0, 20),
                        APPROVED, 13.0, approved, List.of("[22]")
                ),
                Arguments.of("Brak opóźnień, 35 lat, UOP, dochód 6 000 zł/mies., brak kredytów, zadłużenie 20%",
                        new Client(35, 6000, UOP, 0, 0, 20),
                        APPROVED, 16.0, approved, List.of("[11]")
                ),
                Arguments.of("Jedno opóźnienie, 35 lat, UOP, dochód 6 000 zł/mies., brak kredytów, zadłużenie 20%",
                        new Client(35, 6000, UOP, 0, 1, 20),
                        APPROVED, 10.0, approved, List.of("[12]")
                ),
                Arguments.of("Dwa opóźnienia, 35 lat, UOP, dochód 6 000 zł/mies., brak kredytów, zadłużenie 20%",
                        new Client(35, 6000, UOP, 0, 2, 20),
                        APPROVED, 10.0, approved, List.of("[12]")
                ),
                Arguments.of("Trzy opóźnienia, 35 lat, UOP, dochód 6 000 zł/mies., brak kredytów, zadłużenie 20%",
                        new Client(35, 6000, UOP, 0, 3, 20),
                        MANUAL_REVIEW, 7.0, review, List.of("[13]")
                ),
                Arguments.of("Pięć opóźnień, 35 lat, UOP, dochód 6 000 zł/mies., brak kredytów, zadłużenie 20%",
                        new Client(35, 6000, UOP, 0, 5, 20),
                        MANUAL_REVIEW, 7.0, review, List.of("[13]")
                ),
                Arguments.of("Sześć opóźnień, 35 lat, UOP, dochód 6 000 zł/mies., brak kredytów, zadłużenie 20%",
                        new Client(35, 6000, UOP, 0, 6, 20),
                        MANUAL_REVIEW, 3.0, review, List.of("[14]")
                ),
                Arguments.of("Dwa opóźnienia przy dochodzie 9 000 zł/mies., 35 lat, UOP, brak kredytów, zadłużenie 20%",
                        new Client(35, 9000, UOP, 0, 2, 20),
                        APPROVED, 13.0, approved, List.of("{(1) [7]", "[12]")
                ),
                Arguments.of("Trzy opóźnienia przy dochodzie 9 000 zł/mies., 35 lat, UOP, brak kredytów, zadłużenie 20%",
                        new Client(35, 9000, UOP, 0, 3, 20),
                        MANUAL_REVIEW, 5.0, review, List.of("{(1) [8]", "[13]")
                )
        );
    }

    @ParameterizedTest(name = "{0} → {2}")
    @MethodSource("creditDecisionCases")
    void makesCreditDecision(String testName, Client client, Decision expectedDecision, double expectedScore, String expectedReason, List<String> expectedEntries) {
        CreditDecision result = Main.makeDecision(client);

        assertEquals(expectedDecision, result.getDecision());
        assertEquals(expectedScore, result.getScoring());
        String log = result.getRuleExecutionLog().toString();
        for (String entry : expectedEntries) {
            assertTrue(log.contains(entry), log);
        }
        String finalEntry = "(7) [23] " + expectedScore + " pkt, " + expectedReason + " → " + expectedDecision + "}";
        assertTrue(log.endsWith(finalEntry), log);
    }
}
