package org.example.doubles;

import org.example.model.Pracownik;
import org.example.ports.SystemAlokacjiZasobow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Spy dla interfejsu SystemAlokacjiZasobow.

 * Cel: Śledzenie, czy system zarejestrował przydzielenie, dla kogo i z jakimi parametrami.
 * Umożliwia weryfikację BEHAWIORU SystemuPrzydzielaniaZadan.

 * Zachowanie: Zapisuje każdy obiekt Przydzielenie do wewnętrznej listy (historii).
 * Udostępnia metody do sprawdzenia historii i liczby wywołań.

 * Przykład użycia: W teście weryfikacja, czy przydzielenie zostało zarejestrowane DOKŁADNIE
 * dla tego pracownika, który został wybrany przez logikę.
 */
public class SystemAlokacjiZasobowSpy implements SystemAlokacjiZasobow {
    public static class Przydzielenie {
        public final String idZadania;
        public final Pracownik pracownik;
        public final double czasH;
        public Przydzielenie(String idZadania, Pracownik pracownik, double czasH) {
            this.idZadania = idZadania;
            this.pracownik = pracownik;
            this.czasH = czasH;
        }
    }
    private final List<Przydzielenie> historia = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void zarejestrujPrzydzielenie(String idZadania, Pracownik pracownik, double czasH) {
        historia.add(new Przydzielenie(idZadania, pracownik, czasH));
    }

    public List<Przydzielenie> pobierzHistoriePrzydzielen() {
        return historia;
    }
    public int liczbaWywołań() {
        return historia.size();
    }

}
