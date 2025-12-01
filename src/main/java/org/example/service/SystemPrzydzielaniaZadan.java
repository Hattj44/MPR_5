package org.example.service;

import org.example.model.Pracownik;
import org.example.ports.KalendarzDostepnosci;
import org.example.ports.KonfiguracjaSystemu;
import org.example.ports.RepozytoriumKompetencji;
import org.example.ports.SystemAlokacjiZasobow;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class SystemPrzydzielaniaZadan {
    private final KalendarzDostepnosci kalendarz;
    private final RepozytoriumKompetencji kompetencje;
    private final SystemAlokacjiZasobow alokacja;
    private final KonfiguracjaSystemu konfiguracja;

    public SystemPrzydzielaniaZadan(KalendarzDostepnosci kalendarz, RepozytoriumKompetencji kompetencje,
                                    SystemAlokacjiZasobow alokacja, KonfiguracjaSystemu konfiguracja) {
        this.kalendarz = kalendarz;
        this.kompetencje = kompetencje;
        this.alokacja = alokacja;
        this.konfiguracja = konfiguracja;
    }

    public Optional<Pracownik> przydzielZadanie(String idZadania, Set<String> wymaganeUmiejetnosci, double czasH,
                                                LocalDate dataOd, LocalDate dataDo) {
        List<Pracownik> dostepni = kalendarz.znajdzDostepnych(dataOd, dataDo, czasH);

        for (Pracownik p : dostepni) {
            if (kompetencje.posiadaWymaganeKompetencje(p, wymaganeUmiejetnosci)) {
                alokacja.zarejestrujPrzydzielenie(idZadania, p, czasH);
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }
}
