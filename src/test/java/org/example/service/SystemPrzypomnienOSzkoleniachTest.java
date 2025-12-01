package org.example.service;

import org.example.doubles.LogowanieDummy;
import org.example.doubles.RepozytoriumCertyfikatowStub;
import org.example.doubles.SerwisKomunikacjiMock;
import org.example.model.Certyfikat;
import org.example.model.Pracownik;
import org.example.model.Stanowisko;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SystemPrzypomnienOSzkoleniachTest {
    // Przygotowanie stałych danych testowych
    private final Pracownik pracownik1 = new Pracownik("Jan Kowalski", "jan.k@c.pl", "Firma", Stanowisko.PROGRAMISTA, 8000.0, LocalDate.now().minusYears(1));
    private final Pracownik pracownik2 = new Pracownik("Anna Nowak", "anna.n@c.pl", "Firma", Stanowisko.MANAGER, 12000.0, LocalDate.now().minusYears(2));

    @Test
    void powinienWyslacPoprawnaLiczbePrzypomnienIZWeryfikowacBehawior() {
        // ARRANGE
        LocalDate dzis = LocalDate.now();

        // 1. STUB: Zwraca dwa certyfikaty
        List<Certyfikat> certyfikatyDoWygasniecia = List.of(
                new Certyfikat(pracownik1, "BHP", dzis.plusDays(15)),
                new Certyfikat(pracownik2, "PPOŻ", dzis.plusDays(25))
        );
        RepozytoriumCertyfikatowStub repoStub = new RepozytoriumCertyfikatowStub(certyfikatyDoWygasniecia);

        // 2. MOCK: Oczekujemy 2 wywołań wysyłki
        SerwisKomunikacjiMock komunikacjaMock = new SerwisKomunikacjiMock();
        komunikacjaMock.ustawOczekiwanaLiczbeWyslan(2);

        // 3. DUMMY: Komponent, który nas nie interesuje
        LogowanieDummy logowanieDummy = new LogowanieDummy();

        SystemPrzypomnienOSzkoleniach system = new SystemPrzypomnienOSzkoleniach(repoStub, komunikacjaMock, logowanieDummy);

        // ACT
        int wyslanych = system.sprawdz();

        // ASSERT
        // Asercja na wyniku z Stubem
        assertEquals(2, wyslanych, "Powinny zostać wysłane 2 przypomnienia (tyle, ile zwrócił Stub).");

        // Weryfikacja Behawioralna MOCKA
        komunikacjaMock.verify(); // Weryfikuje, czy metoda wyslijPrzypomnienie została wywołana 2 razy
    }
}
