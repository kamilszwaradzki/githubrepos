package com.kamilszwaradzki.githubrepos.github;

public class GithubUnavailableException extends RuntimeException {

    public GithubUnavailableException(final String message) {
        super(message);
    }

    public GithubUnavailableException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
