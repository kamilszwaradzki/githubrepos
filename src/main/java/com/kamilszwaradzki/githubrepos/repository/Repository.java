package com.kamilszwaradzki.githubrepos.repository;

import java.util.List;

public record Repository(String repositoryName, String ownerLogin, List<Branch> branches) {
}
