# GitHub Repos API

A REST API that lists all public, **non-fork** GitHub repositories of a given user, together with each repository's branches and the SHA of the last commit on every branch.

Built with Java 21 and Spring Boot 3.5. It calls the [GitHub REST API](https://docs.github.com/en/rest) through Spring's `RestClient`.

## Requirements

- Java 21
- Maven 3.9+ (or the bundled Maven Wrapper `./mvnw`)

## Running

```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080`.

The GitHub API base URL can be changed with the `github.api.base-url` property (default: `https://api.github.com`).

## Endpoint

```
GET /repositories/{username}
```

| Status | Meaning                                              |
|--------|------------------------------------------------------|
| 200    | List of non-fork repositories (may be empty)         |
| 404    | GitHub user does not exist                           |
| 502    | GitHub API failed or returned an invalid response    |

### Example: success

```bash
curl http://localhost:8080/repositories/octocat
```

```json
[
  {
    "repositoryName": "Hello-World",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "master",
        "lastCommitSha": "7fd1a60b01f91b314f59955a4e4d4e80d8edf11d"
      }
    ]
  }
]
```

A user with no repositories returns `200` with an empty list: `[]`.

### Example: user not found

```bash
curl http://localhost:8080/repositories/this-user-does-not-exist-123
```

```json
{
  "status": 404,
  "message": "GitHub user 'this-user-does-not-exist-123' not found"
}
```

## Tests

```bash
./mvnw test
```

The integration tests start the application on a random port and call it with `WebTestClient`. GitHub is replaced by a [WireMock](https://github.com/wiremock/wiremock-spring-boot) server, so the tests never call the real API. They cover:

- filtering out forks (the stubs contain both fork and non-fork repositories),
- a user with no repositories,
- a user that does not exist (404),
- an invalid GitHub response (502).

## Limitations

- No pagination: only the first page of repositories and branches returned by GitHub is used.
- Requests are unauthenticated, so the GitHub rate limit for anonymous clients applies.
