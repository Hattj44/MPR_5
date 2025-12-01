package org.example.core;

import org.example.model.Pracownik;
import org.example.model.Stanowisko;
import org.example.model.ZespolProjektowy;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

public class ZarzadzaniePracownikami {
    private final List<Pracownik> listaPracownikow;
    private final Map<String, List<Integer>> historiaOcen;
    private final List<ZespolProjektowy> listaZespolow;

    private static final Map<Stanowisko, Double> MAX_PENSJE = Map.of(
            Stanowisko.PREZES, 40000.0,
            Stanowisko.WICEPREZES, 30000.0,
            Stanowisko.MANAGER, 18000.0,
            Stanowisko.PROGRAMISTA, 13000.0,
            Stanowisko.STAZYSTA, 5000.0
    );

    public ZarzadzaniePracownikami() {
        this.listaPracownikow = new ArrayList<>();
        this.historiaOcen = new HashMap<>();
        this.listaZespolow = new ArrayList<>();
    }



    //dodaje nowego pracownika
    public boolean addPracownik(Pracownik nowyPracownik) {
        //Walidacja unikalnosci emailu
        boolean emailIstnieje = listaPracownikow.stream()
                .anyMatch(p -> p.getAdresEmail().equals(nowyPracownik.getAdresEmail()));
        if (emailIstnieje) {
            System.out.println("Pracownik z adresem " + nowyPracownik.getAdresEmail() + " istnieje");
            return false;
        }
        listaPracownikow.add(nowyPracownik);
        return true;
    }

    //wyswietla liste wszystkich
    public List<Pracownik> wyswietlWszystkichPracownikow() {
        return Collections.unmodifiableList(listaPracownikow);
    }

    //wyszukanie pracownikow w konkretnej firmie
    public List<Pracownik> wyszukajPracownikowWgFirmy(String nazwaFirmy) {
        return listaPracownikow.stream()
                .filter(p -> p.getNazwaFirmy().equalsIgnoreCase(nazwaFirmy))
                .collect(Collectors.toList());
    }

    //grupowanie pracownikow w kolejnosci alfabetycznej wedlug nazwiska
    public List<Pracownik> posortujPracownikowWgNazwiska() {
        List<Pracownik> posortowanaLista = new ArrayList<>(listaPracownikow);
        //Comporator
        Comparator<Pracownik> comparatorWgNazwiska = (p1, p2) -> {
            String nazwisko1 = p1.getImieNazwisko().substring(p1.getImieNazwisko().lastIndexOf(' ') + 1);
            String nazwisko2 = p2.getImieNazwisko().substring(p2.getImieNazwisko().lastIndexOf(' ') + 1);
            return nazwisko1.compareToIgnoreCase(nazwisko2);
        };

        posortowanaLista.sort(comparatorWgNazwiska);
        return posortowanaLista;
    }

    //grupowanie pracownikow wedlug zajmowanego stanowiska
    public Map<Stanowisko, List<Pracownik>> grupujPracownikowWgStanowiska() {
        return listaPracownikow.stream()
                .collect(Collectors.groupingBy(Pracownik::getStanowiskoSluzbowe));
    }

    //zliczanie liczby pracownikow na kazdym stanowisku
    public Map<Stanowisko, Long> zliczPracownikowNaStanowisku() {
        return listaPracownikow.stream()
                .collect(Collectors.groupingBy(Pracownik::getStanowiskoSluzbowe, Collectors.counting()));
    }



    //obliczanie sredniego wynagrodzenia w calej organizacji
    public double obliczSrednieWynagrodzenie() {
        if (listaPracownikow.isEmpty()) {
            return 0.0;
        }

        double sumaWynagrodzen = listaPracownikow.stream()
                .mapToDouble(Pracownik::getWynagrodzenie)
                .sum();

        return sumaWynagrodzen / listaPracownikow.size();
    }

    //identyfikacja pracownika z najwyzszym wynagrodzeniem
    public Optional<Pracownik> znajdzPracownikaZNajwyzszymWynagrodzeniem() {
        return listaPracownikow.stream()
                .max(Comparator.comparingDouble(Pracownik::getWynagrodzenie));
    }

    //-----

    public Optional<Pracownik> znajdzPracownika(String email) {
        return listaPracownikow.stream()
                .filter(p -> p.getAdresEmail().equals(email))
                .findFirst();
    }
//Moduł awansów i podwyżek:

    public boolean awansujPracownika(String email, Stanowisko noweStanowisko) {
        Pracownik pracownik = znajdzPracownika(email).orElse(null);
        if (pracownik == null)
            return false;

        if (noweStanowisko.getPoziomHierarchii() <= pracownik.getStanowiskoSluzbowe().getPoziomHierarchii()) {
            System.out.println("Błąd: Nie można awansować na to samo lub niższe stanowisko.");
            return false;
        }

        pracownik.setStanowiskoSluzbowe(noweStanowisko);

        if (pracownik.getWynagrodzenie() < noweStanowisko.getBazowaPensja()) {
            pracownik.setWynagrodzenie(noweStanowisko.getBazowaPensja());
        }
        return true;
    }

    public boolean przyznajPodwyzkeProcentowa(String email, double procent) {
        Pracownik pracownik = znajdzPracownika(email).orElse(null);
        if (pracownik == null || procent <= 0) return false;

        double aktualneWynagrodzenie = pracownik.getWynagrodzenie();
        double nowaPensja = aktualneWynagrodzenie * (1 + procent / 100.0);
        double maxPensja = MAX_PENSJE.getOrDefault(pracownik.getStanowiskoSluzbowe(), Double.MAX_VALUE);

        if (nowaPensja > maxPensja) {
            System.out.println("Błąd: Nowa pensja przekracza maksymalny limit dla tego stanowiska (" + maxPensja + ").");
            return false;
        }

        pracownik.setWynagrodzenie(nowaPensja);
        return true;
    }

    //System oceny pracowniczej:

    public void dodajOcene(String email, int ocena) {
        if (ocena < 1 || ocena > 5) {
            throw new IllegalArgumentException("Ocena musi być w skali od 1 do 5.");
        }
        if (znajdzPracownika(email).isEmpty()) {
            throw new IllegalArgumentException("Pracownik o podanym emailu nie istnieje.");
        }

        historiaOcen.computeIfAbsent(email, k -> new ArrayList<>()).add(ocena);
    }

    public double obliczSredniaOcen(String email) {
        List<Integer> oceny = historiaOcen.getOrDefault(email, Collections.emptyList());
        if (oceny.isEmpty()) return 0.0;

        return oceny.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    public List<Pracownik> znajdzPracownikowZNajlepszymiOcenami(double minSrednia) {
        return listaPracownikow.stream()
                .filter(p -> obliczSredniaOcen(p.getAdresEmail()) >= minSrednia)
                .sorted(Comparator.comparingDouble((Pracownik p) -> this.obliczSredniaOcen(p.getAdresEmail())).reversed())
                .collect(Collectors.toList());
    }

    public Map<String, List<Integer>> getHistoriaOcen() {
        return Collections.unmodifiableMap(historiaOcen);
    }

    //Analiza stażu pracy:

    public Period obliczStazPracy(String email, LocalDate dzisiejszaData) {
        Pracownik pracownik = znajdzPracownika(email).orElse(null);
        if (pracownik == null) return Period.ZERO;

        if (pracownik.getDataZatrudnienia().isAfter(dzisiejszaData)) {
            return Period.ZERO;
        }

        return Period.between(pracownik.getDataZatrudnienia(), dzisiejszaData);
    }

    public List<Pracownik> filtrujWgStazu(int minLat, int maxLat, LocalDate dzisiejszaData) {
        return listaPracownikow.stream()
                .filter(p -> {
                    Period staz = obliczStazPracy(p.getAdresEmail(), dzisiejszaData);
                    int lata = staz.getYears();
                    return lata >= minLat && lata <= maxLat;
                })
                .collect(Collectors.toList());
    }

    public List<Pracownik> znajdzJubileuszowychPracownikow(LocalDate dzisiejszaData) {
        return listaPracownikow.stream()
                .filter(p -> {
                    Period staz = obliczStazPracy(p.getAdresEmail(), dzisiejszaData);
                    return staz.getYears() > 0 && staz.getMonths() == 0 && staz.getDays() == 0;
                })
                .collect(Collectors.toList());
    }

    //Zarządzanie zespołami projektowymi:

    public Optional<ZespolProjektowy> znajdzZespol(String nazwa) {
        return listaZespolow.stream()
                .filter(z -> z.getNazwa().equals(nazwa))
                .findFirst();
    }

    public boolean utworzZespol(String nazwa, int maxLiczba, Set<Stanowisko> wymaganeStanowiska) {
        if (znajdzZespol(nazwa).isPresent()) return false;
        listaZespolow.add(new ZespolProjektowy(nazwa, maxLiczba, wymaganeStanowiska));
        return true;
    }

    public boolean dodajPracownikaDoZespolu(String emailPracownika, String nazwaZespolu) {
        Pracownik pracownik = znajdzPracownika(emailPracownika).orElse(null);
        ZespolProjektowy zespol = znajdzZespol(nazwaZespolu).orElse(null);

        if (pracownik == null || zespol == null) return false;

        boolean juzPrzypisany = listaZespolow.stream()
                .anyMatch(z -> z.getCzlonkowie().contains(pracownik));

        if (juzPrzypisany) {
            System.out.println("Błąd: Pracownik jest już przypisany do innego zespołu.");
            return false;
        }

        if (zespol.getCzlonkowie().size() >= zespol.getMaxLiczba()) {
            System.out.println("Błąd: Zespół osiągnął maksymalną liczebność.");
            return false;
        }

        return zespol.dodajCzlona(pracownik);
    }

    public boolean walidujRoznorodnoscZespolu(Stanowisko stanowisko) {
        Set<Stanowisko> krytyczneStanowiska = Set.of(
                Stanowisko.PROGRAMISTA,
                Stanowisko.MANAGER,
                Stanowisko.WICEPREZES,
                Stanowisko.PREZES
        );

        return krytyczneStanowiska.contains(stanowisko);
    }

    public List<Pracownik> pobierzCzlonkowZespolu(String nazwaZespolu) {
        Optional<ZespolProjektowy> zespol = znajdzZespol(nazwaZespolu);


        return zespol.map(ZespolProjektowy::getCzlonkowie)
                .orElse(Collections.emptyList());
    }






}
