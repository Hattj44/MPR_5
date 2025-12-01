package org.example.service;

import org.example.model.Certyfikat;
import org.example.ports.Logowanie;
import org.example.ports.RepozytoriumCertyfikatow;
import org.example.ports.SerwisKomunikacji;

import java.util.List;

public class SystemPrzypomnienOSzkoleniach {
    private final RepozytoriumCertyfikatow certyfikaty;
    private final SerwisKomunikacji serwisKomunikacji;
    private final Logowanie logowanie;

    public SystemPrzypomnienOSzkoleniach(RepozytoriumCertyfikatow certyfikaty, SerwisKomunikacji serwisKomunikacji,
                                         Logowanie logowanie) {
        this.certyfikaty = certyfikaty;
        this.serwisKomunikacji = serwisKomunikacji;
        this.logowanie = logowanie;
    }

    public int sprawdz() {
        logowanie.logujInfo("Rozpoczynam sprawdzanie wygasających certyfikatów.");
        // Logika filtruje certyfikaty wygasające w ciągu 30 dni
        List<Certyfikat> wygasajace = certyfikaty.znajdzWygasajaceWCiagu(30);
        int liczbaWyslanych = 0;

        for (Certyfikat c : wygasajace) {
            String temat = "PILNE: Wygasający certyfikat " + c.getNazwaSzkolenia();
            String tresc = String.format(
                    "Dzień dobry, %s! Twój certyfikat z zakresu %s wygasa dnia %s.",
                    c.getPracownik().getImieNazwisko(), c.getNazwaSzkolenia(), c.getDataWaznosci().toString()
            );
            serwisKomunikacji.wyslijPrzypomnienie(c.getPracownik(), temat, tresc);
            liczbaWyslanych++;
        }
        logowanie.logujInfo("Zakończono. Wysłano " + liczbaWyslanych + " przypomnień.");
        return liczbaWyslanych;
    }
}
