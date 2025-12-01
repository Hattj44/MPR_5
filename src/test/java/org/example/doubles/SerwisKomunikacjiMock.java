package org.example.doubles;

import org.example.model.Pracownik;
import org.example.ports.Logowanie;
import org.example.ports.SerwisKomunikacji;

/**
 * Mock dla interfejsu SerwisKomunikacji.

 * Cel: Weryfikacja BEHAWIORALNA, czy SerwisKomunikacji został wywołany zgodnie ze zdefiniowanym
 * kontraktem, w tym przypadku - określoną liczbę razy.

 * Zachowanie: Posiada stan (oczekiwanaLiczbaWyslan). Metoda verify() sprawdza
 * ten stan po wykonaniu testu i rzuca błąd, jeśli kontrakt nie został spełniony.

 * Przykład użycia: W teście SystemuPrzypomnienOSzkoleniach ustawienie oczekiwania na 2 wywołania,
 * a następnie automatyczna weryfikacja przez mock po teście.
 */
public class SerwisKomunikacjiMock implements SerwisKomunikacji {
    private int oczekiwanaLiczbaWyslan = 0;
    private int aktualnaLiczbaWyslan = 0;

    public void ustawOczekiwanaLiczbeWyslan(int oczekiwanaLiczba) {
        this.oczekiwanaLiczbaWyslan = oczekiwanaLiczba;
    }

    @Override
    public void wyslijPrzypomnienie(Pracownik pracownik, String temat, String tresc) {
        aktualnaLiczbaWyslan++;
    }

    public void verify() {
        if (aktualnaLiczbaWyslan != oczekiwanaLiczbaWyslan) {
            throw new AssertionError(String.format(
                    "MOCK WERYFIKACJA NIEPOWODNA: Oczekiwano %d wywołań wyslijPrzypomnienie, otrzymano %d.",
                    oczekiwanaLiczbaWyslan, aktualnaLiczbaWyslan
            ));
        }
    }
}
