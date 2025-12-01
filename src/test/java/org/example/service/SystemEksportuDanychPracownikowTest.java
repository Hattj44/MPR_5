package org.example.service;

import org.example.doubles.FormatterDanychStub;
import org.example.doubles.InMemoryRepozytoriumPracownikowFake;
import org.example.doubles.SystemPlikowSpy;
import org.example.model.Pracownik;
import org.example.model.Stanowisko;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SystemEksportuDanychPracownikowTest {
    private Pracownik pracownikA;
    private Pracownik pracownikB;

    @BeforeEach
    void setUp() {
        pracownikA = new Pracownik("Adam Zielinski", "a.z@gmail.com", "Dział A", Stanowisko.PROGRAMISTA, 7000.0, LocalDate.now().minusYears(1));
        pracownikB = new Pracownik("Beata Czarna", "b.c@gmail.com", "Dział B", Stanowisko.MANAGER, 11000.0, LocalDate.now().minusYears(2));
    }

    /**
     * Scenariusz główny: Weryfikacja, czy dane są poprawnie pobierane (Fake), formatowane (Stub)
     * i zapisywane (Spy).
     * Użycie: FAKE, STUB, SPY.
     */
    @Test
    void powinienPobracSformatowacIZapisacDaneDoPliku() {
        // ARRANGE

        // 1. FAKE: Imituje repozytorium z listą pracowników.
        List<Pracownik> listaPracownikow = List.of(pracownikA, pracownikB);
        InMemoryRepozytoriumPracownikowFake repoFake = new InMemoryRepozytoriumPracownikowFake(listaPracownikow);

        // 2. STUB: Zwraca predefiniowany sformatowany ciąg znaków (CSV/JSON).
        final String SFORMATOWANE_DANE_WYNIKOWE = "Id,Imie;1,Adam Zielinski;2,Beata Czarna";
        FormatterDanychStub formatterStub = new FormatterDanychStub(SFORMATOWANE_DANE_WYNIKOWE);

        // 3. SPY: Śledzi, czy, gdzie i co zostało zapisane.
        SystemPlikowSpy plikiSpy = new SystemPlikowSpy();

        SystemEksportuDanychPracownikow system = new SystemEksportuDanychPracownikow(repoFake, formatterStub, plikiSpy);

        // ACT
        final String OCZEKIWANA_SCIEZKA = "/export/dane_pracownikow.csv";
        final String FORMAT = "CSV";
        system.eksportuj(OCZEKIWANA_SCIEZKA, FORMAT);

        // ASSERT
        // Weryfikacja BEHAWIORU za pomocą SPY
        assertEquals(1, plikiSpy.pobierzHistorieZapisu().size(), "Zapis do pliku powinien nastąpić dokładnie raz.");

        SystemPlikowSpy.ZapisDoPliku rejestracja = plikiSpy.pobierzHistorieZapisu().get(0);

        // Weryfikacja, czy plik został zapisany w poprawnej ścieżce
        assertEquals(OCZEKIWANA_SCIEZKA, rejestracja.sciezka, "Ścieżka zapisu powinna być poprawna.");

        // Weryfikacja, czy zapisana zawartość pochodzi ze STUBA
        assertEquals(SFORMATOWANE_DANE_WYNIKOWE, rejestracja.zawartosc, "Zawartość zapisu powinna odpowiadać danym ze Stub Formattera.");

        // Dodatkowa weryfikacja trybu zapisu
        assertEquals("OVERWRITE", rejestracja.trybZapisu, "Tryb zapisu powinien być OVERWRITE.");
    }

    /**
     * Scenariusz 2: Eksport pustej listy pracowników.
     */
    @Test
    void powinienZapisacPustaZawartoscGdyRepozytoriumJestPuste() {
        // ARRANGE

        // FAKE: Repozytorium z pustą listą
        InMemoryRepozytoriumPracownikowFake repoFake = new InMemoryRepozytoriumPracownikowFake(Collections.emptyList());

        // STUB: Pusty wynik formatowania dla pustej listy
        final String PUSTY_WYNIK = "";
        FormatterDanychStub formatterStub = new FormatterDanychStub(PUSTY_WYNIK);

        // SPY
        SystemPlikowSpy plikiSpy = new SystemPlikowSpy();
        SystemEksportuDanychPracownikow system = new SystemEksportuDanychPracownikow(repoFake, formatterStub, plikiSpy);

        // ACT
        system.eksportuj("/export/pusty.csv", "CSV");

        // ASSERT
        assertEquals(1, plikiSpy.pobierzHistorieZapisu().size(), "Zapis musi być wykonany, nawet jeśli dane są puste.");

        SystemPlikowSpy.ZapisDoPliku rejestracja = plikiSpy.pobierzHistorieZapisu().get(0);
        assertEquals(PUSTY_WYNIK, rejestracja.zawartosc, "Zawartość pliku powinna być pusta.");
    }
}
