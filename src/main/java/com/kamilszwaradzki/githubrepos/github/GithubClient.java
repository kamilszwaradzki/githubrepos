package com.kamilszwaradzki.githubrepos.github;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GithubClient {

    private static final Logger log = LoggerFactory.getLogger(GithubClient.class);

    private static final MediaType GITHUB_JSON = MediaType.parseMediaType("application/vnd.github+json");

    private final RestClient restClient;

    /**
     * Shared by all incoming requests, so the limit holds for the whole application:
     * GitHub's secondary rate limit counts concurrent calls per client, not per request.
     */
    private final Semaphore branchRequestPermits;

    public GithubClient(final RestClient.Builder restClientBuilder,
                        @Value("${github.api.base-url}") final String baseUrl,
                        @Value("${github.api.max-concurrent-branch-requests}") final int maxConcurrentBranchRequests) {
        if (maxConcurrentBranchRequests < 1) {
            throw new IllegalArgumentException("github.api.max-concurrent-branch-requests must be at least 1");
        }
        this.branchRequestPermits = new Semaphore(maxConcurrentBranchRequests, true);
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeaders(headers -> headers.setAccept(List.of(GITHUB_JSON)))
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    final var status = response.getStatusCode().value();
                    if (isRateLimited(response)) {
                        throw new GithubRateLimitException("GitHub rate limit exceeded on %s (status %d)"
                                .formatted(request.getURI(), status));
                    }
                    throw new GithubUnavailableException("GitHub returned status %d for %s"
                            .formatted(status, request.getURI()));
                })
                .build();
    }

    public List<GithubRepository> fetchRepositories(final String username) {
        log.info("Fetching repositories of GitHub user '{}'", username);
        final var description = "repositories of user '%s'".formatted(username);
        final var repositories = call(description, () -> restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (request, response) -> {
                    log.warn("GitHub user '{}' not found", username);
                    throw new GithubUserNotFoundException(username);
                })
                .body(new ParameterizedTypeReference<List<GithubRepository>>() {}));
        log.debug("GitHub user '{}' has {} repositories", username, repositories.size());
        return repositories;
    }

    public List<GithubBranch> fetchBranches(final String owner, final String repositoryName) {
        log.debug("Fetching branches of repository '{}/{}'", owner, repositoryName);
        final var description = "branches of repository '%s/%s'".formatted(owner, repositoryName);
        acquireBranchRequestPermit(description);
        try {
            return call(description, () -> restClient.get()
                    .uri("/repos/{owner}/{repository}/branches", owner, repositoryName)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GithubBranch>>() {}));
        } finally {
            branchRequestPermits.release();
        }
    }

    private void acquireBranchRequestPermit(final String description) {
        try {
            branchRequestPermits.acquire();
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new GithubUnavailableException("Interrupted while waiting to fetch " + description, exception);
        }
    }

    private static boolean isRateLimited(final ClientHttpResponse response) throws IOException {
        if (response.getStatusCode().isSameCodeAs(HttpStatus.TOO_MANY_REQUESTS)) {
            return true;
        }
        final var headers = response.getHeaders();
        return response.getStatusCode().isSameCodeAs(HttpStatus.FORBIDDEN)
                && ("0".equals(headers.getFirst("x-ratelimit-remaining")) || headers.containsKey(HttpHeaders.RETRY_AFTER));
    }

    private static <T> T call(final String description, final Supplier<T> request) {
        final T body;
        try {
            body = request.get();
        } catch (final ResourceAccessException exception) {
            throw new GithubUnavailableException("Could not reach GitHub to fetch " + description, exception);
        } catch (final RestClientException exception) {
            if (exception.getCause() instanceof HttpMessageNotReadableException) {
                throw new GithubInvalidResponseException("GitHub returned unreadable " + description, exception);
            }
            throw new GithubUnavailableException("GitHub call failed for " + description, exception);
        }
        if (body == null) {
            throw new GithubInvalidResponseException("GitHub returned no body for " + description);
        }
        return body;
    }
}
