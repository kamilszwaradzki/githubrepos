package com.kamilszwaradzki.githubrepos.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kamilszwaradzki.githubrepos.model.RepositoryModel;
import com.kamilszwaradzki.githubrepos.service.GithubClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/repositories")
public class RepositoryController {

    private final GithubClient githubClient;

    public RepositoryController(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    @GetMapping("/{username}")
    public ResponseEntity<?> getRepositories(@PathVariable String username) {
        try {
            List<RepositoryModel> repositories = githubClient.fetchUserReposWithoutForks(username);
            return ResponseEntity.ok(repositories);
        } catch (GithubClient.GithubUserNotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("status", 404, "message", "User not found")
            );
        }
    }
}
