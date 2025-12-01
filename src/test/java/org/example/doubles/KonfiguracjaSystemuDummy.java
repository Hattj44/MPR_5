package org.example.doubles;

import org.example.ports.KonfiguracjaSystemu;

/**
 * Dummy dla interfejsu KonfiguracjaSystemu.

 * Cel: Służy wyłącznie do zaspokojenia zależności w konstruktorze SystemuPrzydzielaniaZadan,
 * gdy konfiguracja nie jest używana w danym scenariuszu testowym

 * Zachowanie: Jeśli metoda zostanie przypadkowo wywołana, rzuci wyjątek,
 * sygnalizując błąd w teście.
 */
public class KonfiguracjaSystemuDummy implements KonfiguracjaSystemu {
    @Override
    public String pobierzParametr(String klucz) {
        throw new UnsupportedOperationException("Dummy KonfiguracjaSystemu nie powinna być wywołana.");
    }
}
