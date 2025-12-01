package org.example.ports;

import org.example.model.Pracownik;

public interface SystemAlokacjiZasobow {
    void zarejestrujPrzydzielenie(String idZadania, Pracownik pracownik, double czasH);
}
