package com.kamilszwaradzki.githubrepos.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;

import com.kamilszwaradzki.githubrepos.model.BranchModel;
import com.kamilszwaradzki.githubrepos.model.RepositoryModel;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GithubClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public List<RepositoryModel> fetchUserReposWithoutForks(String username) {
        try {
            String reposUrl = "https://api.github.com/users/" + username + "/repos";
            ResponseEntity<List<RepoResponse>> reposResponse = restTemplate.exchange(
                reposUrl, HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {}
            );

            return reposResponse.getBody().stream()
                .filter(repo -> !repo.fork)
                .map(repo -> new RepositoryModel(
                    repo.name,
                    repo.owner.login,
                    getBranches(username, repo.name)
                ))
                .collect(Collectors.toList());

        } catch (HttpClientErrorException.NotFound e) {
            throw new GithubUserNotFound();
        }
    }

    private List<BranchModel> getBranches(String username, String repoName) {
        String branchesUrl = "https://api.github.com/repos/" + username + "/" + repoName + "/branches";
        ResponseEntity<List<BranchResponse>> branchResponse = restTemplate.exchange(
            branchesUrl, HttpMethod.GET, null,
            new ParameterizedTypeReference<>() {}
        );

        return branchResponse.getBody().stream()
            .map(branch -> new BranchModel(branch.name, branch.commit.sha))
            .collect(Collectors.toList());
    }

    private static class RepoResponse {
        public String name;
        public boolean fork;
        public Owner owner;

        static class Owner {
            public String login;
        }
    }

    private static class BranchResponse {
        public String name;
        public Commit commit;

        static class Commit {
            public String sha;
        }
    }

    public static class GithubUserNotFound extends RuntimeException {}
}
