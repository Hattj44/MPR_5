## Dokumentacja Projektu 



---

### I. Zaprojektowane Interfejsy 


#### Moduł Przydzielania Zadań

| Interfejs (Port) | Opis |
| :--- | :--- |
| `KalendarzDostepnosci` | Pobiera dane o dostępności pracowników z kalendarza zewnętrznego. |
| `RepozytoriumKompetencji` | Pobiera i weryfikuje kompetencje pracownika. |
| `SystemAlokacjiZasobow` | Rejestruje przydzielenie zadania w systemie alokacji zasobów (zewnętrzny efekt uboczny). |
| `KonfiguracjaSystemu` | Pobiera globalne parametry systemu (np. priorytety, reguły). |

####  Moduł Przypomnienia o Szkoleniach

| Interfejs (Port) | Opis |
| :--- | :--- |
| `RepozytoriumCertyfikatow` | Pobiera listę certyfikatów i ich dat ważności z bazy danych. |
| `SerwisKomunikacji` | Odpowiada za wysyłkę powiadomień i wiadomości e-mail. |
| `Logowanie` | Odpowiada za zapis zdarzeń systemowych do logów. |

####  Moduł Eksport Danych Pracowników

| Interfejs (Port) | Opis |
| :--- | :--- |
| `RepozytoriumPracownikow` | Pobiera pełną listę pracowników z bazy danych. |
| `FormatterDanych` | Odpowiada za transformację obiektów `Pracownik` do formatu docelowego (np. CSV, JSON). |
| `SystemPlikow` | Odpowiada za zapis sformatowanych danych do systemu plików. |

---

### II. Wybor Atrap Testowych 
####  Moduł: System Przydzielania Zadań

| Interfejs | Wybrana Atrapa | Uzasadnienie Wyboru |
| :--- | :--- | :--- |
| `KalendarzDostepnosci` | **Stub** | **Cel:** Kontrola listy dostępnych pracowników. Zwraca **stałe, predefiniowane** dane, aby testować logikę wyboru i filtrowania w serwisie. |
| `RepozytoriumKompetencji` | **Fake** | **Cel:** Testowanie logiki domenowej (czy zbiór A zawiera zbiór B). **Fake** zawiera uproszczoną, ale **działającą logikę** w pamięci, co pozwala na realistyczne testowanie *kryterium kompetencji* bez faktycznej bazy danych. |
| `SystemAlokacjiZasobow` | **Spy** | **Cel:** Weryfikacja, czy po wybraniu pracownika, system **zarejestrował** to zdarzenie w zewnętrznym systemie. **Spy** rejestruje wywołanie (liczbę i parametry) do późniejszej inspekcji. |
| `KonfiguracjaSystemu` | **Dummy** | **Cel:** Wypełnienie zależności w konstruktorze. Ten interfejs nie jest używany w logice przydzielania, stąd **Dummy** jest najprostszym wyborem. |

####  Moduł: System Przypomnień o Szkoleniach

| Interfejs | Wybrana Atrapa | Uzasadnienie Wyboru |
| :--- | :--- | :--- |
| `RepozytoriumCertyfikatow` | **Stub** | **Cel:** Kontrola danych wejściowych. Zwraca **ustaloną listę** certyfikatów, które mają wygasnąć, co pozwala testować logikę pętli przypomnień. |
| `SerwisKomunikacji` | **Mock** | **Cel:** Weryfikacja **kontraktu behawioralnego**. Mock ma zdefiniowane oczekiwania (**np. oczekiwano 2 wywołań wysyłki**). Po wykonaniu testu weryfikuje, czy te oczekiwania zostały spełnione. |
| `Logowanie` | **Dummy** | **Cel:** Uproszczenie testu. Logowanie jest efektem ubocznym, który nie wpływa na logikę przypomnień, stąd **Dummy**. |

####  Moduł: System Eksportu Danych Pracowników

| Interfejs | Wybrana Atrapa | Uzasadnienie Wyboru |
| :--- | :--- | :--- |
| `RepozytoriumPracownikow` | **Fake** | **Cel:** Dostarczenie listy pracowników bez dostępu do bazy. **Fake** jest stosowany, aby imitować prawdziwe zachowanie repozytorium. |
| `FormatterDanych` | **Stub** | **Cel:** Izolacja testu od złożonej logiki formatowania. **Stub** zwraca **stały ciąg znaków**, co pozwala skupić się na weryfikacji, czy ten ciąg został poprawnie przekazany do systemu plików. |
| `SystemPlikow` | **Spy** | **Cel:** Weryfikacja efektu ubocznego (zapisu). **Spy** rejestruje parametry wywołania (ścieżka, zawartość), aby upewnić się, że sformatowane dane zostały przekazane do zapisu z poprawną nazwą pliku. |