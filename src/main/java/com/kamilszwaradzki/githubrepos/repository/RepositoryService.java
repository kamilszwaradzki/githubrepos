package com.kamilszwaradzki.githubrepos.repository;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executors;

import org.springframework.stereotype.Service;

import com.kamilszwaradzki.githubrepos.github.GithubBranch;
import com.kamilszwaradzki.githubrepos.github.GithubClient;
import com.kamilszwaradzki.githubrepos.github.GithubRepository;

@Service
public class RepositoryService {

    private final GithubClient githubClient;

    public RepositoryService(final GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    public List<Repository> getNonForkRepositories(final String username) {
        final var repositories = githubClient.fetchRepositories(username).stream()
                .filter(repository -> !repository.fork())
                .toList();
        try (final var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            final var futures = repositories.stream()
                    .map(repository -> CompletableFuture.supplyAsync(() -> toRepository(repository), executor))
                    .toList();
            return futures.stream()
                    .map(RepositoryService::join)
                    .toList();
        }
    }

    private Repository toRepository(final GithubRepository githubRepository) {
        final var ownerLogin = githubRepository.owner().login();
        final var branches = githubClient.fetchBranches(ownerLogin, githubRepository.name()).stream()
                .map(RepositoryService::toBranch)
                .toList();
        return new Repository(githubRepository.name(), ownerLogin, branches);
    }

    private static Branch toBranch(final GithubBranch githubBranch) {
        return new Branch(githubBranch.name(), githubBranch.commit().sha());
    }

    private static Repository join(final CompletableFuture<Repository> future) {
        try {
            return future.join();
        } catch (final CompletionException exception) {
            if (exception.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw exception;
        }
    }
}
