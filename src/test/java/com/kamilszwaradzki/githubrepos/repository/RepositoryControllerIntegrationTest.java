package com.kamilszwaradzki.githubrepos.repository;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import com.github.tomakehurst.wiremock.WireMockServer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@EnableWireMock(@ConfigureWireMock(name = "github", baseUrlProperties = "github.api.base-url"))
class RepositoryControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @InjectWireMock("github")
    private WireMockServer github;

    @Test
    void shouldReturnOnlyNonForkRepositoriesWithBranches() throws Exception {
        // given
        github.stubFor(get(urlEqualTo("/users/octocat/repos")).willReturn(okJson("""
                [
                  {"name": "hello-world", "fork": false, "owner": {"login": "octocat"}},
                  {"name": "forked-repo", "fork": true,  "owner": {"login": "octocat"}},
                  {"name": "spoon-knife", "fork": false, "owner": {"login": "octocat"}}
                ]
                """)));
        github.stubFor(get(urlEqualTo("/repos/octocat/hello-world/branches")).willReturn(okJson("""
                [
                  {"name": "main",    "commit": {"sha": "sha-hello-main"}},
                  {"name": "develop", "commit": {"sha": "sha-hello-develop"}}
                ]
                """)));
        github.stubFor(get(urlEqualTo("/repos/octocat/spoon-knife/branches")).willReturn(okJson("""
                [
                  {"name": "main", "commit": {"sha": "sha-spoon-main"}}
                ]
                """)));

        // when
        final var responseBody = getRepositories("octocat", HttpStatus.OK);

        // then
        JSONAssert.assertEquals("""
                [
                  {
                    "repositoryName": "hello-world",
                    "ownerLogin": "octocat",
                    "branches": [
                      {"name": "main",    "lastCommitSha": "sha-hello-main"},
                      {"name": "develop", "lastCommitSha": "sha-hello-develop"}
                    ]
                  },
                  {
                    "repositoryName": "spoon-knife",
                    "ownerLogin": "octocat",
                    "branches": [
                      {"name": "main", "lastCommitSha": "sha-spoon-main"}
                    ]
                  }
                ]
                """, responseBody, JSONCompareMode.STRICT);
        github.verify(0, getRequestedFor(urlEqualTo("/repos/octocat/forked-repo/branches")));
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoRepositories() throws Exception {
        // given
        github.stubFor(get(urlEqualTo("/users/empty-user/repos")).willReturn(okJson("[]")));

        // when
        final var responseBody = getRepositories("empty-user", HttpStatus.OK);

        // then
        JSONAssert.assertEquals("[]", responseBody, JSONCompareMode.STRICT);
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        // given
        github.stubFor(get(urlEqualTo("/users/unknown-user/repos")).willReturn(aResponse()
                .withStatus(404)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                        {"message": "Not Found", "status": "404"}
                        """)));

        // when
        final var responseBody = getRepositories("unknown-user", HttpStatus.NOT_FOUND);

        // then
        JSONAssert.assertEquals("""
                {"status": 404, "message": "GitHub user 'unknown-user' not found"}
                """, responseBody, JSONCompareMode.STRICT);
    }

    @Test
    void shouldReturnBadGatewayWhenGithubReturnsInvalidData() throws Exception {
        // given
        github.stubFor(get(urlEqualTo("/users/octocat/repos")).willReturn(okJson("""
                [
                  {"name": "hello-world", "fork": false}
                ]
                """)));

        // when
        final var responseBody = getRepositories("octocat", HttpStatus.BAD_GATEWAY);

        // then
        JSONAssert.assertEquals("""
                {"status": 502, "message": "GitHub API returned an invalid response"}
                """, responseBody, JSONCompareMode.STRICT);
    }

    private String getRepositories(final String username, final HttpStatus expectedStatus) {
        return webTestClient.get()
                .uri("/repositories/{username}", username)
                .exchange()
                .expectStatus().isEqualTo(expectedStatus)
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();
    }
}
