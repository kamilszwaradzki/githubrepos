# GitHub Repos API

## Opis

Prosta aplikacja RESTowa w Java 21 + Spring Boot 3.5. Umożliwia pobranie wszystkich publicznych, **nie-forkowanych** repozytoriów użytkownika GitHub wraz z listą branchy i ostatnimi commitami.

## Jak uruchomić

Zakładamy, że Java 21 i Maven zostały zainstalowane.

```bash
mvn spring-boot:run
```

## Endpoint

```
GET /repositories/{username}
```

### Przykład sukcesu:
```json
[
  {
    "repositoryName": "Hello-World",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "e1e32a..."
      }
    ]
  }
]
```

### Przykład błędu (404):
```json
{
  "status": 404,
  "message": "User not found"
}
```

## Testy

Aby uruchomić test integracyjny:
```bash
mvn test
```

## Założenia techniczne

- Java 21
- Spring Boot 3.5
- Brak WebFlux
- Brak paginacji
- Jeden test integracyjny (happy path)
- REST Template
- JSON output
- Brak mockowania GitHuba – test prawdziwej integracji

# Uwagi
1.         Struktura projektu

Wiele otrzymanych zadań nie miało poprawnej struktury projektu. Nowe projekty należy wygenerować https://start.spring.io/. Zgodnie z wymogami należy użyć wersję 3.5.3 z Java 21 (zawsze najnowszy LTS). Też należy zrozumieć, które pliki należy pushować do repozytorium, a które nie. Pomaga nam w tym wygenerowany plik .gitignore. Mało projektów posiadało sensowne readme. Jest to pierwsze miejsce, na które się patrzy podczas  przeglądania projektu. Polecam zapoznać się z https://www.makeareadme.com/

 

2.         Testy

Do wykonania testu integracyjnego potrzebne było:

- Postawienie kontekstu Springa do testów @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)

- Konfiguracja clienta @AutoConfigureWebTestClient i wstrzyknięcie WebTestClienta do zapytań http (strzał w Pana/Pani własną aplikację)

- Użycie Wiremocka to emulowania zewnętrznego serwera http https://github.com/wiremock/wiremock-spring-boot. Nasze testy nie mogą łączyć się do realnych zewnętrznych usług.

 

W testach integracyjnych porównujemy odpowiedź w formacie JSON. Dużo osób użyło Hamcrest// MockMvcResultMatchers. Jest to ciężkie do utrzymania w realnych projektach. Warto użyć https://github.com/skyscreamer/JSONassert lub deserializacji/serializacji w Javie za pomocną ObjectMappera.

 

Do testów integracyjnych nigdy nie używany MockMvc. https://rieckpil.de/spring-boot-testing-mockmvc-vs-webtestclient-vs-testresttemplate/

 

Na koniec warto pomyśleć nad testem logicznie i zaprezentować w Wiremock taki model który posiada forki oraz nie-forki, aby sprawdzić czy logika aplikacji jest poprawna.

 

3.         Praca z usługami HTTP

Nie używamy RestTemplatki w Spring. Została ona zastąpiona przez WebClient a następnie przez RestClient. Bardzo ważne jest, aby nie tworzyć RestClienta przez new. RestClient.Builder jest zarządzanym beanem przez Springa i należy go wykorzystywać w dependecy injection.

 

Jeżeli komunikujemy się z zewnętrznymi usługami nie możemy akceptować String/JsonNode/JsonTree/Object etc. Nie wstrzykujemy ObjectMappera bezpośrednio. Spring nam obsługuje deserializację/serializację. Nasz client musi zwrócić nam już gotowy obiekt do pracy (record, który sami napisaliśmy), jeżeli jest z tym problem należy użyć adnotacji Jacksona na rekordach.

 

W zadaniach często przewijał się błąd logiczny: if(repos=null) return List.of(). Jeżeli zewnętrzna usługa daje nam złe dane, nie możemy tego chować tylko:
- poprawnie skonfigurować Jacksona

- rzucić wyjątek biznesowy.

 

Jeżeli z API dostajemy pustą listę, to też nie jest sytuacja na wyjątek. Jest to całkowicie poprawna odpowiedź serwera i należy ją zaakceptować. Biznesowo konto na github nie musi mieć repozytoriów.

 

4.         Nie używanie typów

ResponseEntity<?> nie jest akceptowalnym typem w kontrolerze. Musimy zwracać konkretny typ zarządzany przez nas (List<Repository> a nie String/Object/JsonNode etc). Wynikało to u wielu osób z braku znajomości obsługi błędów w Spring Boot i używania try/catch zamias użycia mechanizmów frameworka. https://www.baeldung.com/exception-handling-for-rest-with-spring Pojawiały się też pracowania na strukturach typu   List<Map<String, Object>>, jest to błąd dyskwalifikujący. W kodzie powinny przewijać się słowa biznesowe, definiowane przez nasze klasy/recordy (Repository, Branch, Github, etc). W komercyjnym kodzie praktycznie nigdy nie ma potrzeby rzutowania. Od kodu typu:  (String) repo.get("name")) od razu powinna nam się zapalić czerwona lampka.

 

5.         Język polski w kodzie

Nie używamy języka polskiego w kodzie, ani w src/ ani w /test ani w Readme ani w pakietowaniu.

 

6.         Niemutowalność/obecny syntax języka Java

Obecnie Java (jak i całe programowanie) dąży do niemutowalności. Za tymi zmianami podąża też Java. Dostajemy wiele projektów które bliższe są Javy 6 niż 21 z punktu widzenia składni kodu

- klasy z getterami/seterami zamiast recordów

- zbyt częste używanie for/if/continue. Do pracy z kolekcjami używamy Stream API z javy 8

- Warto zapoznać się różnicami pomiędzy .toList() i Collectors.toList() https://dev.to/syedrasique718/tolist-vs-collectorstolist-whats-the-difference-in-java-ppi

- brak zmiennej var

- nie używanie final tam gdzie możemy https://www.baeldung.com/java-final. Warto zapoznać się co daje final do parametrów metod.

- nie używany set/add

 

Jest to bardzo ważne aby pokazać znajomość syntaxu z najnowszego LTS, więc na ten moment jest to Java 21 ale niedługo Java 25.

 

7.         Inne

Warto dodać w kodzie proste logowanie.

Wstrzykujemy przez konstruktor.

Nie piszemy kodu, który nic nie robi na przyszłość.
