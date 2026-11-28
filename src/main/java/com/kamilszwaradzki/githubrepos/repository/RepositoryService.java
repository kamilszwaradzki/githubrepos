package com.kamilszwaradzki.githubrepos.repository;

import java.util.List;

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
        return githubClient.fetchRepositories(username).stream()
                .filter(repository -> !repository.fork())
                .map(this::toRepository)
                .toList();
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
}
