package com.kamilszwaradzki.githubrepos.github;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GithubClient {

    private static final Logger log = LoggerFactory.getLogger(GithubClient.class);

    private static final MediaType GITHUB_JSON = MediaType.parseMediaType("application/vnd.github+json");

    private final RestClient restClient;

    public GithubClient(final RestClient.Builder restClientBuilder,
                        @Value("${github.api.base-url}") final String baseUrl) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .defaultHeaders(headers -> headers.setAccept(List.of(GITHUB_JSON)))
                .build();
    }

    public List<GithubRepository> fetchRepositories(final String username) {
        log.info("Fetching repositories of GitHub user '{}'", username);
        final var repositories = restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (request, response) -> {
                    log.warn("GitHub user '{}' not found", username);
                    throw new GithubUserNotFoundException(username);
                })
                .body(new ParameterizedTypeReference<List<GithubRepository>>() {});
        if (repositories == null) {
            throw new GithubInvalidResponseException("GitHub returned no body for repositories of user '%s'".formatted(username));
        }
        log.debug("GitHub user '{}' has {} repositories", username, repositories.size());
        return repositories;
    }

    public List<GithubBranch> fetchBranches(final String owner, final String repositoryName) {
        log.debug("Fetching branches of repository '{}/{}'", owner, repositoryName);
        final var branches = restClient.get()
                .uri("/repos/{owner}/{repository}/branches", owner, repositoryName)
                .retrieve()
                .body(new ParameterizedTypeReference<List<GithubBranch>>() {});
        if (branches == null) {
            throw new GithubInvalidResponseException("GitHub returned no body for branches of repository '%s/%s'".formatted(owner, repositoryName));
        }
        return branches;
    }
}
