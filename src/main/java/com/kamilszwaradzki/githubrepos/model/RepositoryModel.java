package com.kamilszwaradzki.githubrepos.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RepositoryModel {
    @JsonProperty("repositoryName")
    private String repositoryName;

    @JsonProperty("ownerLogin")
    private String ownerLogin;

    @JsonProperty("branches")
    private List<BranchModel> branches;

    public RepositoryModel(String repositoryName, String ownerLogin, List<BranchModel> branches) {
        this.repositoryName = repositoryName;
        this.ownerLogin = ownerLogin;
        this.branches = branches;
    }

    public String getRepositoryName() { return repositoryName; }
    public String getOwnerLogin() { return ownerLogin; }
    public List<BranchModel> getBranches() { return branches; }
}
