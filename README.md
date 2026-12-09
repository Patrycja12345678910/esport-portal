# Esport Portal

Aplikacja webowa do prezentowania i analizowania danych dotyczących
rozgrywek esportowych dla gier Counter-Strike 2 oraz League of Legends.

## Spis treści

- [Technologie](#technologie)
- [Zewnętrzne API](#zewnętrzne-api)
- [Projekt bazy danych](#projekt-bazy-danych)
- [Docker](#docker)
- [Konfiguracja](#konfiguracja)
- [Aktualny stan projektu](#aktualny-stan-projektu)
    - [Etap 1 - analiza i przygotowanie projektu](#etap-1---analiza-i-przygotowanie-projektu)
    - [Etap 2 - integracja i synchronizacja danych](#etap-2---integracja-i-synchronizacja-danych)
    - [Etap 3 - REST API, model domenowy i testy](#etap-3---rest-api-model-domenowy-i-testy)
    - [Etap 4 - moduł analityczny](#etap-4---moduł-analityczny)
- [Dalsze prace](#dalsze-prace)


## Technologie

### Backend
- Kotlin
- Spring Boot
- Gradle
- Java 21

### Baza danych
- PostgreSQL 16

### Frontend
- React (planowany w kolejnych etapach)

### Infrastruktura
- Docker
- Docker Compose
- VPS Mikr.us
- Git / GitHub

## Zewnętrzne API

W projekcie wykorzystywane są dwa zewnętrzne źródła danych:

- **PandaScore API** - główne źródło danych dla Counter-Strike 2 i League of Legends, obejmujące mecze, turnieje, drużyny oraz zawodników.
- **Cito API** - dodatkowe źródło danych o drużynach, wykorzystywane do ich dopasowywania i identyfikacji między źródłami.

Dane pobierane z zewnętrznych API są przetwarzane i zapisywane
w lokalnej bazie PostgreSQL.

W projekcie zastosowano synchronizację przyrostową, deduplikację rekordów
oraz mapowanie identyfikatorów zewnętrznych drużyn.

## Projekt bazy danych

Zaprojektowano model danych aplikacji obejmujący m.in.:
- gry,
- turnieje i etapy turniejów,
- mecze,
- mapy,
- drużyny,
- zawodników i składy drużyn,
- statystyki zawodników,
- użytkowników,
- ulubione drużyny i turnieje.

Wstępny diagram ERD przygotowany podczas pierwszego etapu projektu.
Diagram zostanie zaktualizowany po zakończeniu prac nad strukturą bazy danych:

![Diagram ERD](docs/erd.svg?v=2)

## Docker

Projekt wykorzystuje Docker oraz Docker Compose.

Aktualnie uruchamiane są dwa kontenery:

- `esport-backend` - aplikacja Kotlin/Spring Boot,
- `esport-postgres` - baza PostgreSQL.

Backend komunikuje się z bazą PostgreSQL wewnątrz sieci Docker.

Uruchomienie projektu:

```bash
docker compose up --build
```

## Konfiguracja

Konfiguracja bazy danych przekazywana jest do kontenerów za pomocą
zmiennych środowiskowych.

Przykładowa konfiguracja znajduje się w pliku `.env.example`.

Plik `.env` zawierający lokalne dane konfiguracyjne nie jest przechowywany
w repozytorium.

## Aktualny stan projektu

### Etap 1 - analiza i przygotowanie projektu

W ramach pierwszego etapu wykonano:

- [x] analizę wymagań projektu,
- [x] wybór technologii,
- [x] wybór gier: Counter-Strike 2 i League of Legends,
- [x] wybór źródeł danych: PandaScore API oraz Cito API,
- [x] zaprojektowanie modelu bazy danych i diagramu ERD,
- [x] utworzenie szkieletu backendu w Kotlin/Spring Boot,
- [x] konfigurację PostgreSQL,
- [x] przygotowanie Dockerfile dla backendu,
- [x] konfigurację Docker Compose dla backendu i PostgreSQL,
- [x] uruchomienie oraz przetestowanie komunikacji backendu z bazą danych,
- [x] przygotowanie VPS i instalację Docker oraz Docker Compose.

### Etap 2 - integracja i synchronizacja danych

W ramach drugiego etapu wykonano:

#### Integracja PandaScore API

- integrację z PandaScore API dla Counter-Strike 2 i League of Legends,
- utworzenie klienta API z wykorzystaniem `RestClient`,
- pobieranie meczów nadchodzących, trwających i zakończonych,
- pobieranie danych zawodników,
- przygotowanie klas DTO do odbierania danych z API,
- przetwarzanie i zapisywanie meczów, turniejów, etapów turniejów,
  drużyn i zawodników w PostgreSQL,
- obsługę meczów, dla których nie są jeszcze znane drużyny.

#### Synchronizacja i deduplikacja danych

- implementację importu początkowego meczów,
- implementację synchronizacji przyrostowej obejmującej nowe,
  zmienione i usunięte rekordy,
- zapisywanie czasu ostatniej pomyślnej synchronizacji,
- aktualizację istniejących rekordów na podstawie `externalId`,
- ograniczanie powstawania duplikatów w bazie danych,
- zapisywanie zawodników i ich powiązań z drużynami,
- przechowywanie historii przynależności zawodników do drużyn,
- przygotowanie automatycznej synchronizacji za pomocą `@Scheduled`.

#### Integracja Cito API

- dodanie drugiego źródła danych - Cito API,
- pobieranie danych drużyn z Cito,
- implementację mechanizmu dopasowywania drużyn do rekordów
  zapisanych w bazie danych,
- przygotowanie mapowania identyfikatorów zewnętrznych drużyn,
- zapisywanie powiązań między drużynami pochodzącymi
  z różnych źródeł,
- ograniczanie liczby zapytań do API,
- przygotowanie harmonogramu synchronizacji danych Cito.

#### Obsługa błędów i audyt

- konfigurację timeoutów dla zapytań do API,
- dodanie mechanizmu ponawiania nieudanych zapytań (`retry`),
- obsługę błędu HTTP 429 i nagłówka `Retry-After`,
- przygotowanie rate limitera ograniczającego częstotliwość zapytań,
- dodanie mechanizmu circuit breaker z wykorzystaniem Resilience4j,
- zapisywanie historii importów i synchronizacji w PostgreSQL,
- rejestrowanie statusów `RUNNING`, `SUCCESS` i `FAILED`,
- zapisywanie liczby pobranych i pominiętych rekordów
  oraz komunikatów błędów,
- rejestrowanie wykorzystania zapytań do Cito API,
- dodanie migracji bazy danych za pomocą Flyway.

#### Weryfikacja działania

- przetestowano pobieranie i zapisywanie danych CS2 i LoL,
- przetestowano ręczne uruchamianie synchronizacji obu gier,
- sprawdzono brak zduplikowanych identyfikatorów meczów,
- przetestowano import zawodników,
- sprawdzono zapisywanie historii importów i synchronizacji,
- przetestowano integrację Cito i dopasowywanie drużyn.


Póki co import początkowy meczów wykorzystuje ograniczoną liczbę stron API
i nie obejmuje pełnej historii rozgrywek.


### Etap 3 - REST API, model domenowy i testy

W ramach trzeciego etapu wykonano:

#### Implementacja REST API

- przygotowanie endpointów umożliwiających pobieranie danych
  o meczach, turniejach, drużynach i zawodnikach,
- przygotowanie podstawowego rankingu drużyn na podstawie wyników meczów,
- przygotowanie porównywarki drużyn uwzględniającej statystyki
  oraz wyniki bezpośrednich spotkań (head-to-head),
- utworzenie klas DTO służących do zwracania danych przez API,
- rozbudowę warstwy repozytoriów, serwisów i kontrolerów,
- dodanie paginacji, sortowania i filtrowania danych,
- dodanie możliwości pobierania szczegółowych informacji na podstawie ID,
- uwzględnienie logicznego usuwania meczów,
- wprowadzenie wersjonowania API (`/api/v1`).

#### Walidacja i dokumentacja API

- dodanie walidacji parametrów przekazywanych do API,
- obsługę nieprawidłowych parametrów i brakujących zasobów,
- przygotowanie globalnej obsługi wyjątków za pomocą `@RestControllerAdvice`,
- ujednolicenie formatu odpowiedzi błędów zgodnie z RFC 7807,
- przygotowanie dokumentacji API z wykorzystaniem OpenAPI i Swagger UI.

#### Testy

- przygotowanie testów jednostkowych serwisów z wykorzystaniem
  JUnit 5 i Mockito,
- przetestowanie obliczania podstawowego rankingu i porównywania drużyn,
- przygotowanie testów endpointów REST API z wykorzystaniem MockMvc,
- sprawdzenie poprawności odpowiedzi, paginacji, filtrowania
  oraz obsługi błędów,
- konfigurację Testcontainers z bazą PostgreSQL 16,
- przygotowanie testów integracyjnych repozytoriów,
- przygotowanie testów procesu importowania danych z PandaScore,
- sprawdzenie poprawności importu, deduplikacji, aktualizacji
  oraz logicznego usuwania meczów,

Uruchomiono wszystkie testy backendu i wszystkie zakończyły się poprawnie.

### Etap 4 - moduł analityczny

W ramach czwartego etapu wykonano:

#### Ranking Elo

- implementację własnego rankingu drużyn na podstawie algorytmu Elo,
- przyjęcie początkowej wartości 1500 punktów Elo dla każdej drużyny,
- obliczanie prawdopodobieństwa zwycięstwa na podstawie punktów Elo,
- aktualizowanie punktów drużyn po każdym zakończonym meczu,
- uwzględnienie rangi turnieju przy obliczaniu współczynnika K,
- rozszerzenie modelu bazy danych o informacje dotyczące rangi
  etapu turnieju,
- rozszerzenie synchronizacji PandaScore o pobieranie rangi turniejów,
- obliczanie rankingu na podstawie meczów w kolejności chronologicznej,
- przygotowanie historii zmian punktów Elo oraz pozycji drużyn
  w rankingu.

#### Forma drużyn

- obliczanie formy drużyny na podstawie ostatnich N meczów,
- obliczanie liczby zwycięstw i porażek,
- obliczanie procentu wygranych meczów (win rate),
- przygotowanie listy ostatnich wyników w postaci W (wygrana)
  i L (przegrana),
- obliczanie aktualnej serii zwycięstw lub porażek,
- dodanie możliwości określenia liczby analizowanych meczów.

#### Head-to-head i porównywarka drużyn

- rozbudowę wcześniej przygotowanej porównywarki drużyn,
- uwzględnienie punktów Elo oraz aktualnej formy obu drużyn,
- przygotowanie historii bezpośrednich spotkań dwóch drużyn,
- obliczanie liczby zwycięstw, porażek i remisów
  w bezpośrednich spotkaniach,
- obliczanie procentu zwycięstw w bezpośrednich spotkaniach.

#### Ewaluacja rankingu

- przygotowanie mechanizmu sprawdzającego skuteczność algorytmu Elo
  w przewidywaniu wyników meczów,
- podział danych historycznych na zbiór treningowy (80%)
  i zbiór testowy (20%),
- obliczanie prawdopodobieństwa zwycięstwa przed rozegraniem meczu,
- porównywanie przewidywanych wyników z rzeczywistymi wynikami meczów,
- obliczanie trafności przewidywań (Accuracy),
- obliczanie błędu przewidywanych prawdopodobieństw (Brier Score),
- aktualizowanie punktów Elo po każdym przeanalizowanym meczu.

#### Rozbudowa REST API

- rozszerzenie endpointu rankingu o punkty Elo,
- rozszerzenie endpointu porównywarki drużyn,
- dodanie endpointu historii rankingu:
  `/api/v1/rankings/history`,
- dodanie endpointu formy drużyny:
  `/api/v1/teams/{id}/form`,
- dodanie endpointu ewaluacji rankingu:
  `/api/v1/rankings/evaluation`,
- aktualizację dokumentacji API w Swagger UI.

#### Testy

- przygotowanie testów jednostkowych algorytmu Elo,
- sprawdzenie poprawności obliczania prawdopodobieństwa zwycięstwa,
- sprawdzenie aktualizacji punktów Elo po zakończeniu meczu,
- sprawdzenie doboru współczynnika K do rangi turnieju,
- przetestowanie obliczania formy drużyny,
- przetestowanie historii zmian rankingu,
- przetestowanie ewaluacji rankingu, również w przypadku braku meczów,
- dostosowanie wcześniejszych testów do rozbudowanego modułu
  analitycznego.

Dodano 8 nowych testów jednostkowych.
Uruchomiono wszystkie testy backendu, które zakończyły się poprawnie.

#### Weryfikacja działania

- sprawdzono działanie nowych endpointów REST API,
- sprawdzono obliczanie rankingu oraz historii punktów Elo,
- sprawdzono działanie formy i porównywarki drużyn,
- przeprowadzono ewaluację rankingu na danych zapisanych w bazie
  dla Counter-Strike 2 oraz League of Legends.

Wyniki wstępnej ewaluacji:

| Gra | Liczba meczów | Zbiór treningowy | Zbiór testowy | Accuracy | Brier Score |
| --- | ---: | ---: | ---: | ---: | ---: |
| CS2 | 619 | 495 | 124 | 53,23% | 0,2521 |
| LoL | 60 | 48 | 12 | 41,67% | 0,2604 |

Wyniki ewaluacji mają charakter wstępny ze względu na ograniczoną
liczbę dostępnych danych historycznych, szczególnie dla League of Legends.

Moduł analityczny wykorzystuje wspólną logikę dla obu gier:
Counter-Strike 2 oraz League of Legends.


Wizualizacja rankingu, historii zmian pozycji oraz porównywarki
drużyn zostanie przygotowana podczas implementacji frontendu.

## Dalsze prace



