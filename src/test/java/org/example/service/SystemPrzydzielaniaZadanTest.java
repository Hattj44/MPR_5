package org.example.service;

import org.example.doubles.InMemoryRepozytoriumKompetencjiFake;
import org.example.doubles.KalendarzDostepnosciStub;
import org.example.doubles.KonfiguracjaSystemuDummy;
import org.example.doubles.SystemAlokacjiZasobowSpy;
import org.example.model.Pracownik;
import org.example.model.Stanowisko;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class SystemPrzydzielaniaZadanTest {
    // STAŁE DANE TESTOWE
    private final LocalDate DZIS = LocalDate.now();
    private final Set<String> WYMAGANE_JAVA = Set.of("Java", "Spring");
    private final Set<String> WYMAGANE_DB = Set.of("SQL", "Oracle");

    private Pracownik pProgramista;
    private Pracownik pWICEPREZES;
    private Pracownik pManager;

    @BeforeEach
    void setUp() {
        // Pracownicy z różnych zespołów
        pProgramista = new Pracownik("Piotr Kowalski", "p.kowalski@gmail.com", "IT", Stanowisko.PROGRAMISTA, 8000.0, DZIS.minusYears(1));
        pWICEPREZES = new Pracownik("Anna Nowak", "a.nowak@gmail.com", "IT", Stanowisko.WICEPREZES, 18000.0, DZIS.minusYears(0));
        pManager = new Pracownik("Marta Lewa", "m.lewa@gmail.com", "ZARZADZANIE", Stanowisko.MANAGER, 15000.0, DZIS.minusYears(3));
        pManager.setImieNazwisko("Marta Lewa");
    }


     //Test weryfikujący scenariusz pozytywny: poprawny wybór pracownika i rejestracja przydzielenia.
     //Wykorzystuje wszystkie cztery typy atrap.

    @Test
    void powinienPrzydzielicPierwszegoDostepnegoPracownikaZWymaganymiKompetencjami() {
        // ARRANGE (Konfiguracja Atrap)

        // 1. STUB:
        // PProgramista jest drugi i ma kompetencje.
        List<Pracownik> dostepni = List.of(pWICEPREZES, pProgramista, pManager);
        KalendarzDostepnosciStub kalendarzStub = new KalendarzDostepnosciStub(dostepni);

        // 2. FAKE: Imituje repozytorium kompetencji z prawdziwą logiką sprawdzania zbiorów.
        Map<String, Set<String>> daneKompetencji = Map.of(
                pProgramista.getAdresEmail(), Set.of("Java", "Spring", "TDD"),
                pWICEPREZES.getAdresEmail(), Set.of("Strategia", "Inowacja"),
                pManager.getAdresEmail(), Set.of("Zarządzanie")
        );
        InMemoryRepozytoriumKompetencjiFake kompetencjeFake = new InMemoryRepozytoriumKompetencjiFake(daneKompetencji);

        // 3. SPY: Będziemy śledzić, czy i dla kogo nastąpiło wywołanie rejestracji.
        SystemAlokacjiZasobowSpy alokacjaSpy = new SystemAlokacjiZasobowSpy();

        // 4. DUMMY: Zależność nieużywana w tej logice.
        KonfiguracjaSystemuDummy konfiguracjaDummy = new KonfiguracjaSystemuDummy();

        SystemPrzydzielaniaZadan system = new SystemPrzydzielaniaZadan(
                kalendarzStub, kompetencjeFake, alokacjaSpy, konfiguracjaDummy
        );

        // ACT
        String idZadania = "DEV-005";
        double czasZadania = 20.0;
        Optional<Pracownik> przydzielony = system.przydzielZadanie(
                idZadania, WYMAGANE_JAVA, czasZadania, DZIS, DZIS.plusDays(5)
        );

        // ASSERT
        // Weryfikacja wyniku (Pracownik Programista powinien zostać wybrany jako drugi na liście Stuba, ale pierwszy z kompetencjami)
        assertTrue(przydzielony.isPresent(), "System powinien znaleźć pracownika o wymaganych kompetencjach.");
        assertEquals(pProgramista, przydzielony.get(), "Powinien zostać przydzielony Piotr Kowalski (Programista).");

        // Weryfikacja BEHAWIORU za pomocą SPY
        assertEquals(1, alokacjaSpy.liczbaWywołań(), "System powinien zarejestrować przydzielenie dokładnie raz.");

        SystemAlokacjiZasobowSpy.Przydzielenie rejestracja = alokacjaSpy.pobierzHistoriePrzydzielen().get(0);
        assertEquals(idZadania, rejestracja.idZadania, "Spy: Id zadania powinno być poprawne.");
        assertEquals(pProgramista, rejestracja.pracownik, "Spy: Rejestracja musi dotyczyć wybranego pracownika.");
        assertEquals(czasZadania, rejestracja.czasH, 0.001, "Spy: Czas zadania musi być poprawny.");
    }


     //Test weryfikujący scenariusz negatywny: Brak pracownika spełniającego oba kryteria (dostępność + kompetencje).

    @Test
    void powinienZwrocicPustyOptionalGdyBrakPracownikaZWymaganymiKompetencjami() {
        // ARRANGE

        // STUB: Wszyscy są dostępni
        List<Pracownik> dostepni = List.of(pWICEPREZES, pProgramista, pManager);
        KalendarzDostepnosciStub kalendarzStub = new KalendarzDostepnosciStub(dostepni);

        // FAKE: Żaden pracownik nie posiada kompetencji wymaganych do zadania
        Map<String, Set<String>> daneKompetencji = Map.of(
                pProgramista.getAdresEmail(), Set.of("Java"),
                pWICEPREZES.getAdresEmail(), Set.of("Strategia")
        );
        InMemoryRepozytoriumKompetencjiFake kompetencjeFake = new InMemoryRepozytoriumKompetencjiFake(daneKompetencji);

        // SPY i DUMMY
        SystemAlokacjiZasobowSpy alokacjaSpy = new SystemAlokacjiZasobowSpy();
        KonfiguracjaSystemuDummy konfiguracjaDummy = new KonfiguracjaSystemuDummy();

        SystemPrzydzielaniaZadan system = new SystemPrzydzielaniaZadan(
                kalendarzStub, kompetencjeFake, alokacjaSpy, konfiguracjaDummy
        );

        // ACT
        // Wymagane są kompetencje SQL i Oracle, których nikt nie ma.
        Optional<Pracownik> przydzielony = system.przydzielZadanie(
                "DB-010", WYMAGANE_DB, 10.0, DZIS, DZIS.plusDays(1)
        );

        // ASSERT
        // Weryfikacja wyniku
        assertFalse(przydzielony.isPresent(), "System nie powinien znaleźć pracownika, gdy brakuje kompetencji.");

        // Weryfikacja BEHAWIORU za pomocą SPY
        assertEquals(0, alokacjaSpy.liczbaWywołań(), "System nie powinien zarejestrować przydzielenia.");
    }


     //Test weryfikujący scenariusz negatywny: Brak dostępnych pracowników.

    @Test
    void powinienZwrocicPustyOptionalGdyBrakDostepnychPracownikow() {
        // ARRANGE

        // STUB: Zwraca pustą listę dostępnych pracowników.
        List<Pracownik> dostepni = Collections.emptyList();
        KalendarzDostepnosciStub kalendarzStub = new KalendarzDostepnosciStub(dostepni);

        // FAKE: Kompetencje są nieistotne, ale muszą być wstrzyknięte.
        InMemoryRepozytoriumKompetencjiFake kompetencjeFake = new InMemoryRepozytoriumKompetencjiFake(Collections.emptyMap());

        // SPY i DUMMY
        SystemAlokacjiZasobowSpy alokacjaSpy = new SystemAlokacjiZasobowSpy();
        KonfiguracjaSystemuDummy konfiguracjaDummy = new KonfiguracjaSystemuDummy();

        SystemPrzydzielaniaZadan system = new SystemPrzydzielaniaZadan(
                kalendarzStub, kompetencjeFake, alokacjaSpy, konfiguracjaDummy
        );

        // ACT
        Optional<Pracownik> przydzielony = system.przydzielZadanie(
                "DEV-006", WYMAGANE_JAVA, 50.0, DZIS, DZIS.plusDays(7)
        );

        // ASSERT
        assertFalse(przydzielony.isPresent(), "System nie powinien znaleźć pracownika, gdy kalendarz zwraca pustą listę.");
        assertEquals(0, alokacjaSpy.liczbaWywołań(), "System nie powinien zarejestrować przydzielenia.");
    }
}
