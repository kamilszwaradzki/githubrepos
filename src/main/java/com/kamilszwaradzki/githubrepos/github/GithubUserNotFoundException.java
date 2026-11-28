package com.kamilszwaradzki.githubrepos.github;

public class GithubUserNotFoundException extends RuntimeException {

    public GithubUserNotFoundException(final String username) {
        super("GitHub user '%s' not found".formatted(username));
    }
}
