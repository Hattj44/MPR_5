package org.example;


import org.example.core.ZarzadzaniePracownikami;
import org.example.model.Pracownik;
import org.example.model.Stanowisko;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


@DisplayName("Testy TDD dla modułów: Awanse, Oceny, Staż i Zespoły")
public class TDDTest {
    private ZarzadzaniePracownikami system;
    private Pracownik p1, p2, p3, p4;

    private static Stream<Arguments> daneDoTestuStazu() {
        return Stream.of(
                Arguments.of("roman@gmail.com", LocalDate.of(2025, 1, 15), 5),
                Arguments.of("zenon@gmail.com", LocalDate.of(2024, 8, 20), 3),
                Arguments.of("oliwia@gmail.com", LocalDate.of(2023, 12, 31), 0),
                Arguments.of("wojslaw@gmail.com", LocalDate.of(2021, 1, 1), 0)
        );
    }

    @BeforeEach
    void setUp() {
        system = new ZarzadzaniePracownikami();

        p1 = new Pracownik("Roman Świtała", "roman@gmail.com", "TechCorp", Stanowisko.PROGRAMISTA, 9500.0, LocalDate.of(2020, 1, 15));
        p2 = new Pracownik("Zenon Kropidłowski", "zenon@gmail.com", "NanoCorp", Stanowisko.MANAGER, 15000.0, LocalDate.of(2021, 5, 20));
        p3 = new Pracownik("Wojsław Ciak", "wojslaw@gmail.com", "TechCorp", Stanowisko.PREZES, 30000.0, LocalDate.of(2022, 9, 1));
        p4 = new Pracownik("Oliwia Kiel", "oliwia@gmail.com", "TechCorp", Stanowisko.PROGRAMISTA, 8000.0, LocalDate.of(2023, 3, 10));

        system.addPracownik(p1);
        system.addPracownik(p2);
        system.addPracownik(p3);
        system.addPracownik(p4);
    }

    // awanse i podwiżki (CsvSource, ValueSource, Hamcrest)

    @ParameterizedTest(name = "Awans z {0} na {1} powinien zwrócić {2}")
    @CsvSource({
            "PROGRAMISTA, MANAGER, true",
            "MANAGER, PREZES, true",
            "MANAGER, PROGRAMISTA, false",
            "PREZES, PREZES, false"
    })
    @DisplayName("CsvSource: Walidacja hierarchii awansów")
    void testWalidacjiAwansow(Stanowisko startowe, Stanowisko docelowe, boolean oczekiwanySukces) {
        // Arrange
        Pracownik pTest = new Pracownik("Test Prac", "test@corp.pl", "A", startowe, startowe.getBazowaPensja(), LocalDate.now());
        system.addPracownik(pTest);

        // Act
        boolean sukces = system.awansujPracownika("test@corp.pl", docelowe);

        // Assert
        assertThat(sukces, is(oczekiwanySukces)); // Hamcrest użycie is()
        if (oczekiwanySukces) {
            assertThat(pTest.getStanowiskoSluzbowe()).isEqualTo(docelowe); // AssertJ
        } else {
            assertThat(pTest.getStanowiskoSluzbowe()).isEqualTo(startowe); // AssertJ
        }
    }

    @ParameterizedTest(name = "Podwyżka o {0}% powinna zakończyć się sukcesem: {1}")
    @ValueSource(doubles = {10.0, 20.0, 50.0})
    @DisplayName("ValueSource: Podwyżki procentowe i walidacja limitu pensji (Hamcrest)")
    void testPodwyzekProcentowych(double procentPodwyzki) {
        // Arrange Zenon ma 15000.0 (Max dla Managera to 18000.0)
        double staraPensja = p2.getWynagrodzenie();
        double nowaPensjaOczekiwana = staraPensja * (1 + procentPodwyzki / 100.0);
        boolean oczekiwanySukces = nowaPensjaOczekiwana <= 18000.0;

        // Act
        boolean sukces = system.przyznajPodwyzkeProcentowa("zenon@gmail.com", procentPodwyzki);

        // Assert (Hamcrest Użycie is i closeTo)
        assertThat("Podwyżka powinna zwrócić oczekiwany status", sukces, is(oczekiwanySukces));

        if (oczekiwanySukces) {
            assertThat("Nowa pensja jest poprawna", p2.getWynagrodzenie(),
                    is(closeTo(nowaPensjaOczekiwana, 0.01)));
        } else {
            assertThat("Pensja powinna pozostać niezmieniona",
                    p2.getWynagrodzenie(), is(closeTo(staraPensja, 0.01)));
        }
    }

    // Analiza stażu pracy (MethodSource, Hamcrest)

    @ParameterizedTest(name = "Staż pracownika {0} na dzień {1} powinien wynosić {2} lat")
    @MethodSource("daneDoTestuStazu")
    @DisplayName("MethodSource: Obliczanie lat stażu pracy (Hamcrest)")
    void testObliczaniaLatStazuPracy(String email, LocalDate dataObliczenia, int oczekiwanyStazLat) {
        // Act
        Period staz = system.obliczStazPracy(email, dataObliczenia);

        // Assert (Hamcrest)
        assertThat("Liczba lat stażu jest poprawna",
                staz.getYears(), is(equalTo(oczekiwanyStazLat)));
    }

    @Test
    @DisplayName("Test Hamcrest: Weryfikacja listy jubileuszowych pracowników (5 lat)")
    void testZnajdowaniaJubileuszowychPracownikowHamcrest() {
        // Arrange
        LocalDate dzienJubileuszu = LocalDate.of(2025, 1, 15);

        // Act
        List<Pracownik> jubilaci = system.znajdzJubileuszowychPracownikow(dzienJubileuszu);

        // Assert
        assertThat("Lista jubilantów powinna zawierać dokładnie 1 osobę", jubilaci, hasSize(1));

        // Hamcrest
        assertThat("Roman Świtała powinien być na liście (dokładnie 5 lat stażu)",
                jubilaci, hasItem(
                        allOf(
                                hasProperty("adresEmail", is("roman@gmail.com")),
                                hasProperty("imieNazwisko", equalTo("Roman Świtała"))
                        )
                )
        );
    }

    // Oceny (AssertJ)

    @Test
    @DisplayName("Test AssertJ: Łańcuchowe asercje i weryfikacja Mapy ocen")
    void testDodawaniaOcenIObliczaniaSredniejAssertJ() {
        // Act
        system.dodajOcene("roman@gmail.com", 5);
        system.dodajOcene("roman@gmail.com", 4);
        system.dodajOcene("zenon@gmail.com", 3);

        // AssertJ
        assertThat(system.getHistoriaOcen())
                .as("Mapa historii ocen powinna zawierać Roman'a i Zenon'a")
                .hasSize(2)
                .containsKeys("roman@gmail.com", "zenon@gmail.com");

        // AssertJ
        double sredniaRomana = system.obliczSredniaOcen("roman@gmail.com");
        assertThat(sredniaRomana)
                .as("Średnia Romka (5, 4) powinna wynosić 4.5")
                .isGreaterThan(4.0)
                .isEqualTo(4.5, within(0.001));

        // AssertJ
        system.dodajOcene("zenon@gmail.com", 5); // Zenon ma średnią (3+5)/2 = 4.0
        List<Pracownik> najlepsi = system.znajdzPracownikowZNajlepszymiOcenami(4.0);

        assertThat(najlepsi)
                .as("Roman i Zenon powinni mieć średnią >= 4.0")
                .hasSize(2)
                .extracting(Pracownik::getAdresEmail)
                .containsExactlyInAnyOrder("roman@gmail.com", "zenon@gmail.com");
    }

    // Zespoły projektowe (EnumSource, AssertJ)

    @ParameterizedTest(name = "Stanowisko {0} jest dozwolone w Zespole Krytycznym: {1}")
    @EnumSource(Stanowisko.class)
    @DisplayName("EnumSource: Walidacja różnorodności stanowisk w zespole")
    void testWalidacjiRoznorodnosciZespoluEnumSource(Stanowisko stanowisko) {
        // Arrange
        Set<Stanowisko> krytyczneStanowiska = Set.of(Stanowisko.PROGRAMISTA, Stanowisko.MANAGER, Stanowisko.WICEPREZES, Stanowisko.PREZES);
        boolean oczekiwanySukces = krytyczneStanowiska.contains(stanowisko);

        // Act
        boolean sukces = system.walidujRoznorodnoscZespolu(stanowisko);

        // Assert
        assertThat(sukces).isEqualTo(oczekiwanySukces); // AssertJ
    }

    @Test
    @DisplayName("Test AssertJ: Tworzenie zespołu i weryfikacja członków")
    void testTworzeniaIZarzadzaniaZespolemAssertJ() {
        // Arrange
        String nazwaZespolu = "Alfa";
        Set<Stanowisko> wymagane = Set.of(Stanowisko.PROGRAMISTA, Stanowisko.MANAGER);
        int maxLiczba = 5;

        system.utworzZespol(nazwaZespolu, maxLiczba, wymagane);

        // Act
        system.dodajPracownikaDoZespolu(p1.getAdresEmail(), nazwaZespolu);
        system.dodajPracownikaDoZespolu(p2.getAdresEmail(), nazwaZespolu);
        List<Pracownik> zespolAlfa = system.pobierzCzlonkowZespolu("Alfa");

        // AssertJ
        assertThat(zespolAlfa)
                .as("Zespół Alfa powinien mieć 2 członków")
                .isNotNull()
                .hasSize(2)
                .extracting(Pracownik::getAdresEmail)
                .containsExactlyInAnyOrder("roman@gmail.com", "zenon@gmail.com"); // AssertJ
    }



}


