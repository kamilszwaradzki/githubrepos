package com.kamilszwaradzki.githubrepos.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.kamilszwaradzki.githubrepos.github.GithubInvalidResponseException;
import com.kamilszwaradzki.githubrepos.github.GithubRateLimitException;
import com.kamilszwaradzki.githubrepos.github.GithubUnavailableException;
import com.kamilszwaradzki.githubrepos.github.GithubUserNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(GithubUserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleUserNotFound(final GithubUserNotFoundException exception) {
        return new ErrorResponse(HttpStatus.NOT_FOUND.value(), exception.getMessage());
    }

    @ExceptionHandler(GithubInvalidResponseException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorResponse handleInvalidResponse(final GithubInvalidResponseException exception) {
        log.error("GitHub returned an invalid response", exception);
        return new ErrorResponse(HttpStatus.BAD_GATEWAY.value(), "GitHub API returned an invalid response");
    }

    @ExceptionHandler(GithubRateLimitException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleRateLimit(final GithubRateLimitException exception) {
        log.warn(exception.getMessage());
        return new ErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(), "GitHub API rate limit exceeded");
    }

    @ExceptionHandler(GithubUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse handleUnavailable(final GithubUnavailableException exception) {
        log.error("GitHub API is unavailable", exception);
        return new ErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(), "GitHub API is unavailable");
    }
}
