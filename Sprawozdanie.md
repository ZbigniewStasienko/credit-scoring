# Sprawozdanie z laboratorium – system ekspertowy oceny zdolności kredytowej

## 1. Architektura systemu

```mermaid
flowchart LR
    subgraph app["Aplikacja do oceny zdolności kredytowej"]
        direction TB
        A["ClientReader: dane z konsoli"] --> C["Client (fakt)"]
        C --> M["Main.makeDecision"]
        M --> S["DecisionService"]
        R["credit-rules.drl (baza wiedzy)"] --> S
        S --> K["Drools: KieSession.fireAllRules()"]
        K --> D["CreditDecision: punkty, decyzja i dziennik reguł"]
        D --> W["Main: wydruk wyniku"]
    end

    T["MainTest · testy JUnit"]
```

## 2. Rola elementów systemu

| Element | Rola w projekcie |
|---|---|
| `ClientReader`, `Client` | `ClientReader` wczytuje z konsoli wiek, dochód miesięczny, formę zatrudnienia, liczbę aktywnych kredytów, liczbę opóźnień i procent zadłużenia. Obiekt `Client` z tymi danymi jest faktem w sesji Drools. |
| Baza wiedzy | Plik [credit-rules.drl](src/main/resources/rules/credit-rules.drl) zawiera warunki, wagi punktowe, priorytety, veto i progi decyzji. |
| `DecisionService`, Drools | `DecisionService` kompiluje plik DRL i tworzy kontener KIE. Dla oceny klienta tworzy sesję, wstawia fakt `Client`, udostępnia obiekt wyniku jako zmienną globalną `creditDecision` i wywołuje `fireAllRules()`. Silnik Drools dopasowuje i wykonuje reguły. |
| `CreditDecision`, `Decision`, `RuleExecutionLog` | `CreditDecision` przechowuje sumę punktów, decyzję typu `Decision` i dziennik. Reguły punktowe zapisują w dzienniku numer reguły, dane uzasadniające jej użycie i zmianę punktacji. Reguła końcowa dopisuje wynik, powód i decyzję. |
| `Main`, `MainTest` | `Main.main` wczytuje dane, wywołuje `Main.makeDecision(client)` i drukuje wynik z dziennikiem. Test przekazuje gotowe obiekty `Client` do tej samej metody. |

## 3. Baza wiedzy – wszystkie 23 reguły

Numery odpowiadają identyfikatorom w dzienniku wykonania. Dochód podano w złotych miesięcznie. Im wyższe `salience`, tym wcześniej Drools wykonuje dopasowaną regułę.

| Nr | Warunek | Efekt | `salience` |
|---:|---|---|---:|
| 1 | Wiek < 18 lat | Veto → `REJECTED` | 100 |
| 2 | Wiek 18–24 lata | −2 pkt | 10 |
| 3 | Wiek ≥ 25 lat | +2 pkt | 10 |
| 4 | Dochód < 3 000 | −6 pkt | 10 |
| 5 | 3 000 ≤ dochód < 5 000 | −2 pkt | 10 |
| 6 | 5 000 ≤ dochód < 8 000 | +3 pkt | 10 |
| 7 | Dochód ≥ 8 000 | +6 pkt, wspólna grupa z regułą 8 | 20 |
| 8 | Dochód ≥ 8 000 i co najmniej 3 opóźnienia | +1 pkt, pierwszeństwo przed regułą 7 | 30 |
| 9 | Zatrudnienie `UOP` | +4 pkt | 10 |
| 10 | Zatrudnienie `UZ` lub `B2B` | +2 pkt | 10 |
| 11 | Brak opóźnień | +5 pkt | 10 |
| 12 | 1–2 opóźnienia | −1 pkt | 10 |
| 13 | 3–5 opóźnień | −4 pkt | 10 |
| 14 | Co najmniej 6 opóźnień | −8 pkt | 10 |
| 15 | Zadłużenie < 30% | +1 pkt | 10 |
| 16 | 30% ≤ zadłużenie < 60% | −1 pkt | 10 |
| 17 | 60% ≤ zadłużenie < 85% | −3 pkt | 10 |
| 18 | Zadłużenie ≥ 85% | −6 pkt | 10 |
| 19 | Brak aktywnych kredytów | +2 pkt | 10 |
| 20 | 1 aktywny kredyt | −1 pkt | 10 |
| 21 | 2–3 aktywne kredyty | −2 pkt | 10 |
| 22 | Co najmniej 4 aktywne kredyty | −4 pkt | 10 |
| 23 | Każdy fakt `Client` | Zachowuje veto albo ustala decyzję według progów z sekcji 5. Zapisuje uzasadnienie. | −100 |

W początkowym szablonie projektu reguła `Suggest Credit Decision` sprawdzała `Client(age > 10)` i wpisywała tekst `Manager` do uzasadnienia. Nie przyznawała punktów. W obecnej bazie wiek wpływa na ocenę przez reguły 1–3.

## 4. Mechanizm scoringowy

Każda ocena zaczyna się od **0 pkt**. Reguły 2–22 dodają swoje wagi do pola `scoring` metodą `addPointsAndRule`. Największy wpływ spośród pojedynczych kar ma historia spłat (−8 pkt za co najmniej sześć opóźnień). Wysoki dochód daje do +6 pkt, a brak opóźnień +5 pkt. Wraz ze wzrostem zadłużenia i liczby aktywnych kredytów punktacja spada. Te wagi sprawiają, że dobra historia spłat może zrównoważyć część obciążeń, a powtarzające się opóźnienia osłabiają również premię za dochód.

**Przykład działania reguły 8.** Klient 3 zarabia 12 500 zł i ma trzy opóźnienia, więc spełnia warunki reguł 7 i 8. Obie należą do `activation-group "wysoki-dochod"`. Reguła 8 ma wyższy priorytet (30 wobec 20), wykonuje się pierwsza i anuluje aktywację reguły 7. Klient otrzymuje za dochód +1 pkt. Niezależnie reguła 13 odejmuje mu 4 pkt za opóźnienia.

## 5. Sposób podejmowania decyzji

Reguła 1 ma najwyższy priorytet. Dla osoby poniżej 18 lat ustawia `REJECTED`, a pozostałe dopasowane reguły nadal wyliczają punkty. Reguła 23 wykonuje się ostatnia. Najpierw sprawdza, czy decyzję ustaliło veto. Jeśli tak, zachowuje odmowę. W pozostałych przypadkach stosuje poniższe progi.

| Wynik | Decyzja | Znaczenie progu w modelu |
|---|---|---|
| Poniżej 0 pkt | `REJECTED` | Kary przeważają nad premiami. |
| Od 0 włącznie do 10 pkt wyłącznie | `MANUAL_REVIEW` | Premie równoważą kary lub dają nadwyżkę mniejszą niż 10 pkt. Taki wniosek wymaga ręcznej oceny. |
| Co najmniej 10 pkt | `APPROVED` | Automatyczna akceptacja wymaga łącznej przewagi co najmniej 10 pkt. Pojedyncza premia sięga najwyżej +6 pkt, więc do akceptacji potrzeba kilku korzystnych cech. |

## 6. Wyniki dla pięciu klientów z `MainTest`

Kolejność klientów odpowiada metodzie `creditDecisionCases()`. W komórkach podano dane wejściowe, a w nawiasach wpływ danej cechy na wynik.

| Cecha | Klient 1 | Klient 2 | Klient 3 | Klient 4 | Klient 5 |
|---|---:|---:|---:|---:|---:|
| Wiek w latach | 17 (veto) | 41 (+2) | 52 (+2) | 32 (+2) | 23 (−2) |
| Dochód w zł/mies. | 9 000 (+6) | 7 300 (+3) | 12 500 (+1) | 4 600 (−2) | 2 800 (−6) |
| Zatrudnienie | UOP (+4) | UOP (+4) | UOP (+4) | UZ (+2) | B2B (+2) |
| Aktywne kredyty | 0 (+2) | 1 (−1) | 2 (−2) | 0 (+2) | 4 (−4) |
| Opóźnienia | 0 (+5) | 0 (+5) | 3 (−4) | 1 (−1) | 6 (−8) |
| Zadłużenie | 20% (+1) | 60% (−3) | 30% (−1) | 20% (+1) | 85% (−6) |
| **Suma punktów** | **18** | **10** | **0** | **4** | **−24** |
| **Decyzja** | `REJECTED` | `APPROVED` | `MANUAL_REVIEW` | `MANUAL_REVIEW` | `REJECTED` |
| Numery wykonanych reguł | 1, 7, 9, 11, 15, 19, 23 | 3, 6, 9, 11, 17, 20, 23 | 8, 3, 9, 13, 16, 21, 23 | 3, 5, 10, 12, 15, 19, 23 | 2, 4, 10, 14, 18, 22, 23 |

Test parametryzowany JUnit sprawdza decyzję, dokładną sumę punktów oraz obecność powodu decyzji i oczekiwanych numerów reguł w dzienniku. Wszystkie pięć przypadków zakończyło się powodzeniem. [MainTest.java](src/test/java/MainTest.java)

## 7. Wnioski

Wiedza zapisana w regułach określa zarówno siłę wpływu poszczególnych cech, jak i warunki bezwzględnej odmowy. Klient 1 uzyskał najwyższy wynik w badanej piątce (18 pkt), ale veto wieku przesądziło o odrzuceniu. U klienta 3 ograniczenie premii za wysoki dochód i osobna kara za opóźnienia doprowadziły do wyniku dokładnie na granicy ręcznej oceny (0 pkt).

Wpływ zmiany reguł można wyliczyć dla tych samych danych. Gdyby w regule 8 obniżyć premię z +1 do 0 pkt, wynik klienta 3 spadłby do −1 pkt, a decyzja zmieniłaby się na `REJECTED`. Gdyby podnieść próg akceptacji w regule 23 z 10 do 11 pkt, klient 2 zachowałby swoje 10 pkt, lecz decyzja zmieniłaby się z `APPROVED` na `MANUAL_REVIEW`.
