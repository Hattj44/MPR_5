package org.example.doubles;

import org.example.model.Pracownik;
import org.example.ports.KalendarzDostepnosci;
import org.example.ports.Logowanie;

import java.time.LocalDate;
import java.util.List;

/**
 * Stub dla interfejsu KalendarzDostepnosci.

 * Cel: Dostarczenie predefiniowanej listy dostępnych Pracowników.
 * Służy do kontrolowania danych wejściowych do SystemuPrzydzielaniaZadan.

 * Zachowanie: Zawsze zwraca tę samą listę Pracowników, niezależnie od przekazanych parametrów.

 * Przykład użycia: Konfiguracja listy pracowników, spośród których system powinien wybrać osobę z kompetencjami.
 */
public class KalendarzDostepnosciStub implements KalendarzDostepnosci {
    private final List<Pracownik> dostepni;

    public KalendarzDostepnosciStub(List<Pracownik> dostepniPracownicy) {
        this.dostepni = dostepniPracownicy;
    }

    @Override
    public List<Pracownik> znajdzDostepnych(LocalDate dataOd, LocalDate dataDo, double wymaganyCzasH) {
        return dostepni;
    }
}
