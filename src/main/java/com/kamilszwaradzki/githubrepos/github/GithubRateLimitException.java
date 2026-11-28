package com.kamilszwaradzki.githubrepos.github;

public class GithubRateLimitException extends RuntimeException {

    public GithubRateLimitException(final String message) {
        super(message);
    }
}
