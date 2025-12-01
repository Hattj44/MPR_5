package org.example;

import org.example.core.ZarzadzaniePracownikami;
import org.example.model.Pracownik;
import org.example.model.Stanowisko;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ZarzadzaniePracownikamiTest {
    private ZarzadzaniePracownikami system;
    private Pracownik p1, p2, p3, p4;

    @BeforeEach
    void setUp() {
        //Arrange
        system = new ZarzadzaniePracownikami();

        p1 = new Pracownik("Roman Świtała", "roman@gmail.com", "TechCorp", Stanowisko.PROGRAMISTA, 9500.0, LocalDate.of(2020, 1, 15));
        p2 = new Pracownik("Zenon Kropidłowski", "zenon@gmail.com", "NanoCorp", Stanowisko.MANAGER, 15000.0,  LocalDate.of(2021, 5, 20));
        p3 = new Pracownik("Wojsław Ciak", "wojslaw@gmail.com", "TechCorp", Stanowisko.PREZES, 30000.0,  LocalDate.of(2022, 9, 1));
        p4 = new Pracownik("Oliwia Kiel", "oliwia@gmail.com", "TechCorp", Stanowisko.PROGRAMISTA, 8000.0, LocalDate.of(2020, 1, 15));

        system.addPracownik(p1);
        system.addPracownik(p2);
        system.addPracownik(p3);
        system.addPracownik(p4);
    }

    @Test
    void dodanieUnikalnegoPracownika() {
        //Arrange
        Pracownik pNowy = new Pracownik("Adam Adam", "a.adam@gmail.com", "TestCorp", Stanowisko.STAZYSTA, 3000.0, LocalDate.of(2025, 1, 1));

        //Act i Assert
        assertTrue(system.addPracownik(pNowy), "Dodanie unikalnego pracownika powinno się powieść");
        assertEquals(5, system.wyswietlWszystkichPracownikow().size(), "Liczba pracowników powinna wzrosnąć");

    }

    @Test
    void probaDodaniaPracownikaZIstniejacymEmailemPowinnaZwracacFalse() {
        //Arrange
        Pracownik pDuplikat = new Pracownik("Nowe Imie", "roman@gmail.com", "InnyCorp", Stanowisko.STAZYSTA, 5000.0, LocalDate.now());

        //Act i Assert
        assertFalse(system.addPracownik(pDuplikat), "Próba dodania duplikatu emaila powinna zakończyć się niepowodzeniem");
        assertEquals(4, system.wyswietlWszystkichPracownikow().size(), "Liczba pracowników nie powinna się zmienić");
    }

    @Test
    void wyszukajPracownikowWgFirmyPowinnoZnalezcPrawidlowaLiczbe() {
        //Act
        List<Pracownik> techCorp = system.wyszukajPracownikowWgFirmy("TechCorp");
        List<Pracownik> nanoCorp = system.wyszukajPracownikowWgFirmy("NanoCorp");
        List<Pracownik> brakFirmy = system.wyszukajPracownikowWgFirmy("NieIstnieje");

        //Assert
        assertEquals(3, techCorp.size(), "W TechCorp powinno być 3 pracowników");
        assertEquals(1, nanoCorp.size(), "W InnoSolutions powinien być 1 pracownik");
        assertEquals(0, brakFirmy.size(), "Nie powinno być pracowników w nieistniejącej firmie");
    }

    @Test
    void sortowanieAlfabetyczneWgNazwiskaJestPoprawne() {
        // Act
        List<Pracownik> posortowanaLista = system.posortujPracownikowWgNazwiska();

        assertEquals("Wojsław Ciak", posortowanaLista.get(0).getImieNazwisko());
        assertEquals("Oliwia Kiel", posortowanaLista.get(1).getImieNazwisko());
        assertEquals("Zenon Kropidłowski", posortowanaLista.get(2).getImieNazwisko());
        assertEquals("Roman Świtała", posortowanaLista.get(3).getImieNazwisko());
    }

    @Test
    void grupowaniePracownikowWgStanowiskaJestPoprawne() {
        //Act
        Map<Stanowisko, List<Pracownik>> grupy = system.grupujPracownikowWgStanowiska();

        //Assert
        assertTrue(grupy.containsKey(Stanowisko.PROGRAMISTA));
        assertTrue(grupy.containsKey(Stanowisko.MANAGER));
        assertTrue(grupy.containsKey(Stanowisko.PREZES));
        assertFalse(grupy.containsKey(Stanowisko.STAZYSTA));

        assertEquals(2, grupy.get(Stanowisko.PROGRAMISTA).size(), "Powinno być 2 Programistów");
        assertEquals(1, grupy.get(Stanowisko.MANAGER).size(), "Powinien być 1 Manager");
    }

    @Test
    void zliczaniePracownikowNaStanowiskuJestPoprawne() {
        //Act
        Map<Stanowisko, Long> zliczenia = system.zliczPracownikowNaStanowisku();

        //Assert
        assertEquals(2L, zliczenia.get(Stanowisko.PROGRAMISTA));
        assertEquals(1L, zliczenia.get(Stanowisko.MANAGER));
        assertEquals(1L, zliczenia.get(Stanowisko.PREZES));
        assertNull(zliczenia.get(Stanowisko.STAZYSTA), "Stażysta nie powinien być kluczem, jeśli nie ma pracowników na tym stanowisku");
    }

    @Test
    void obliczanieSredniegoWynagrodzeniaJestPoprawne() {
        //Arrange
        // Suma wynagrodzeń = 9500 + 15000 + 30000 + 8000 = 62500
        //Liczba pracowników = 4
        double oczekiwanaSrednia = 62500.0 / 4.0; // 15625

        //Act
        double srednia = system.obliczSrednieWynagrodzenie();

        //Assert
        assertEquals(oczekiwanaSrednia, srednia, 0.001, "Średnie wynagrodzenie jest niepoprawne");
    }

    @Test
    void identyfikacjaPracownikaZNajwyzszymWynagrodzeniemJestPoprawna() {
        //Act
        Optional<Pracownik> maxWynagrodzenie = system.znajdzPracownikaZNajwyzszymWynagrodzeniem();

        //Assert
        assertTrue(maxWynagrodzenie.isPresent(), "Powinien być zidentyfikowany pracownik z najwyższą pensją");
        assertEquals("Wojsław Ciak", maxWynagrodzenie.get().getImieNazwisko(), "Wojsław Ciak powinien mieć najwyższą pensję (30000.0)");
        assertEquals(30000.0, maxWynagrodzenie.get().getWynagrodzenie(), 0.001);
    }

    @Test
    void identyfikacjaMaxWynagrodzeniaGdyPensjeSaTakieSame() {
        // Arrange
        system = new ZarzadzaniePracownikami();
        Pracownik pA = new Pracownik("A", "a@gmail.com", "A", Stanowisko.PROGRAMISTA, 10000.0, LocalDate.of(2024, 1, 1));
        Pracownik pB = new Pracownik("B", "b@gmail.com", "B", Stanowisko.PROGRAMISTA, 10000.0, LocalDate.of(2024, 1, 1));
        system.addPracownik(pA);
        system.addPracownik(pB);

        //Act
        Optional<Pracownik> maxWynagrodzenie = system.znajdzPracownikaZNajwyzszymWynagrodzeniem();

        //Assert
        assertTrue(maxWynagrodzenie.isPresent());
        assertEquals(10000.0, maxWynagrodzenie.get().getWynagrodzenie(), 0.001);
    }

    @Test
    void zachowaniePrzyPustymSystemie() {
        //Arrange
        system = new ZarzadzaniePracownikami();

        //Act i Assert
        assertTrue(system.wyswietlWszystkichPracownikow().isEmpty(), "Pusta lista pracowników");
        assertTrue(system.wyszukajPracownikowWgFirmy("TechCorp").isEmpty(), "Wyszukiwanie w pustym systemie zwraca pustą listę");
        assertTrue(system.posortujPracownikowWgNazwiska().isEmpty(), "Sortowanie w pustym systemie zwraca pustą listę");
        assertTrue(system.grupujPracownikowWgStanowiska().isEmpty(), "Grupowanie w pustym systemie zwraca pustą mapę");
        assertTrue(system.zliczPracownikowNaStanowisku().isEmpty(), "Zliczanie w pustym systemie zwraca pustą mapę");

        //Act i Assert
        assertEquals(0.0, system.obliczSrednieWynagrodzenie(), 0.001, "Średnia w pustym systemie powinna wynosić 0.0");
        assertFalse(system.znajdzPracownikaZNajwyzszymWynagrodzeniem().isPresent(), "Maksimum w pustym systemie powinno być puste");
    }

}
