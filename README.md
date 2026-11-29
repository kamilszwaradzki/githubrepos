# GitHub Repos API

[![CI](https://github.com/kamilszwaradzki/githubrepos/actions/workflows/ci.yml/badge.svg)](https://github.com/kamilszwaradzki/githubrepos/actions/workflows/ci.yml)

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

The GitHub API base URL can be changed with the `github.api.base-url` property (default: `https://api.github.com`). Calls to GitHub time out after 2 s when connecting and 5 s when reading (`spring.http.client.connect-timeout`, `spring.http.client.read-timeout`).

## Endpoint

```
GET /repositories/{username}
```

| Status | Meaning                                              |
|--------|------------------------------------------------------|
| 200    | List of non-fork repositories (may be empty)         |
| 404    | GitHub user does not exist                           |
| 502    | GitHub returned data that cannot be read             |
| 503    | GitHub rate limit exceeded                           |
| 503    | GitHub is unreachable, timed out or returned 5xx     |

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
- invalid data in the repository list and in the branch list (502),
- an exceeded rate limit (503),
- a GitHub server error and a timeout (503),
- fetching branches in parallel without exceeding the concurrency limit, with the repository order preserved.

## Design notes

- **Branches are fetched in parallel on virtual threads.** Each repository needs its own `/branches` call, so a user with 30 repositories means 31 HTTP calls. Run one after another, the response time grows with the number of repositories. The calls run on a virtual-thread-per-task executor (Java 21) and are joined in the original order, so the total time is close to the slowest single call. A virtual thread blocked on I/O does not hold an OS thread, so the blocking `RestClient` code stays simple.
- **At most 10 branch calls run at the same time.** Without a limit, a user with 300 repositories would mean 300 simultaneous calls, which triggers GitHub's [secondary rate limit](https://docs.github.com/en/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits). A fair `Semaphore` in `GithubClient` caps the calls in flight. The client is a singleton, so the cap applies to the whole application: concurrent requests to this API share it instead of each getting its own 10. The limit is set by `github.api.max-concurrent-branch-requests` (default: `10`). Waiting on a `Semaphore` does not pin a virtual thread to its OS thread, unlike `synchronized` in Java 21.
- **Each failure has its own status.** Data that cannot be deserialized (for example a branch without `commit`) is a `502`: GitHub answered, but not with what the API promises. An exceeded rate limit (`429`, or `403` with `x-ratelimit-remaining: 0`) and an unreachable or failing GitHub are `503`, because retrying later can succeed. Other `403` responses are not treated as rate limiting.

## Limitations

- No pagination: only the first page of repositories and branches returned by GitHub is used.
- Requests are unauthenticated, so the GitHub rate limit for anonymous clients applies.
