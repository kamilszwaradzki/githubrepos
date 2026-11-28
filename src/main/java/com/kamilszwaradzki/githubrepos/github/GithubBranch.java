package com.kamilszwaradzki.githubrepos.github;

import java.util.Objects;

public record GithubBranch(String name, Commit commit) {

    public GithubBranch {
        Objects.requireNonNull(name, "GitHub branch 'name' is missing");
        Objects.requireNonNull(commit, "GitHub branch 'commit' is missing");
    }

    public record Commit(String sha) {

        public Commit {
            Objects.requireNonNull(sha, "GitHub commit 'sha' is missing");
        }
    }
}
