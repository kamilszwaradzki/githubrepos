package com.kamilszwaradzki.githubrepos.github;

public class GithubInvalidResponseException extends RuntimeException {

    public GithubInvalidResponseException(final String message) {
        super(message);
    }
}
