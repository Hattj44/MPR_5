package org.example.doubles;

import org.example.ports.Logowanie;
import org.example.ports.RepozytoriumPracownikow;

/**
 * Dummy dla interfejsu Logowanie.

 * Cel: Wypełnienie parametru Logowanie w konstruktorze SystemuPrzypomnienOSzkoleniach.
 * Jest używany, gdy logowanie jest nieistotne dla weryfikacji logiki biznesowej.

 * Zachowanie: Metody nie wykonują żadnych działań.
 */
public class LogowanieDummy implements Logowanie {
    @Override
    public void logujInfo(String wiadomosc){
        //nic nie robi
    }
}
