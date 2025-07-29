package com.kamilszwaradzki.githubrepos;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class RepositoryControllerIntegrationTest {

    private final RestTemplate restTemplate = new RestTemplate();

    @Test
    void shouldReturnRepositoriesWithBranches() {
        // Given
        String username = "octocat";
        String url = "http://localhost:8080/repositories/" + username;

        // When
        ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();

        Map<String, ?> repo = (Map<String, ?>) response.getBody().get(0);
        assertThat(repo).containsKeys("repositoryName", "ownerLogin", "branches");

        List<?> branches = (List<?>) repo.get("branches");
        if (!branches.isEmpty()) {
            Map<String, ?> branch = (Map<String, ?>) branches.get(0);
            assertThat(branch).containsKeys("name", "lastCommitSha");
        }
    }
}
