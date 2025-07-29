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
