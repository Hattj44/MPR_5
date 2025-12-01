package org.example.doubles;

import org.example.ports.Logowanie;
import org.example.ports.SystemPlikow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Spy dla interfejsu SystemPlikow.

 * Cel: Śledzenie operacji zapisu do pliku w SystemieEksportuDanychPracownikow.

 * Zachowanie: Rejestruje ścieżkę, zawartość i tryb zapisu każdego wywołania metody zapiszDoPliku.
 * Umożliwia weryfikację, czy sformatowane dane zostały przekazane do systemu plików.
 */
public class SystemPlikowSpy implements SystemPlikow {
    public static class ZapisDoPliku {
        public final String sciezka;
        public final String zawartosc;
        public final String trybZapisu;
        public ZapisDoPliku(String sciezka, String zawartosc, String trybZapisu) {
            this.sciezka = sciezka;
            this.zawartosc = zawartosc;
            this.trybZapisu = trybZapisu;
        }
    }
    private final List<ZapisDoPliku> historiaZapisu = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void zapiszDoPliku(String sciezka, String zawartosc, String trybZapisu) {
        historiaZapisu.add(new ZapisDoPliku(sciezka, zawartosc, trybZapisu));
    }

    public List<ZapisDoPliku> pobierzHistorieZapisu() {
        return historiaZapisu;
    }

}
