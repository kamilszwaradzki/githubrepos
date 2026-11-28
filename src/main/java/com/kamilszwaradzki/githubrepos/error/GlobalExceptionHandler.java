package com.kamilszwaradzki.githubrepos.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import com.kamilszwaradzki.githubrepos.github.GithubInvalidResponseException;
import com.kamilszwaradzki.githubrepos.github.GithubUserNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(GithubUserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleUserNotFound(final GithubUserNotFoundException exception) {
        return new ErrorResponse(HttpStatus.NOT_FOUND.value(), exception.getMessage());
    }

    @ExceptionHandler({GithubInvalidResponseException.class, RestClientException.class})
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorResponse handleGithubFailure(final RuntimeException exception) {
        log.error("GitHub API call failed", exception);
        return new ErrorResponse(HttpStatus.BAD_GATEWAY.value(), "GitHub API returned an invalid response");
    }
}
