package com.kamilszwaradzki.githubrepos.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BranchModel {
    @JsonProperty("name")
    private String name;

    @JsonProperty("lastCommitSha")
    private String lastCommitSha;

    public BranchModel(String name, String lastCommitSha) {
        this.name = name;
        this.lastCommitSha = lastCommitSha;
    }

    public String getName() { return name; }
    public String getLastCommitSha() { return lastCommitSha; }
}
