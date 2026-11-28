package com.kamilszwaradzki.githubrepos.github;

import java.util.Objects;

public record GithubRepository(String name, Owner owner, boolean fork) {

    public GithubRepository {
        Objects.requireNonNull(name, "GitHub repository 'name' is missing");
        Objects.requireNonNull(owner, "GitHub repository 'owner' is missing");
    }

    public record Owner(String login) {

        public Owner {
            Objects.requireNonNull(login, "GitHub owner 'login' is missing");
        }
    }
}
