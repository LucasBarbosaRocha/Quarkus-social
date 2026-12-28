package io.github.lucasbarbosarocha.quarkussocial.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

@QuarkusTest
class FollowerFlowTest {

    @Test
    void shouldShowPostsOnlyToFollowers() {
        // GIVEN
        int author = createUser("Author");
        int follower = createUser("Follower");
        int stranger = createUser("Stranger");
        given().contentType(ContentType.JSON).body("{\"text\": \"Hello\"}")
                .post("/users/" + author + "/posts").then().statusCode(201);

        // WHEN
        follow(author, follower, 200);

        // THEN
        given().contentType(ContentType.JSON).get("/users/" + author + "/followers")
                .then().statusCode(200)
                .body("followersCount", equalTo(1))
                .body("content[0].name", equalTo("Follower"));
        listPosts(author, follower, 200);
        listPosts(author, stranger, 403);

        // WHEN
        given().contentType(ContentType.JSON).queryParam("followerId", follower)
                .delete("/users/" + author + "/followers").then().statusCode(200);

        // THEN
        given().contentType(ContentType.JSON).get("/users/" + author + "/followers")
                .then().body("content", hasSize(0));
        listPosts(author, follower, 403);
    }

    @Test
    void shouldReturnNotFoundWhenFollowerDoesNotExist() {
        follow(createUser("Author"), 9999, 404);
    }

    private int createUser(String name) {
        return given().contentType(ContentType.JSON).body("{\"name\": \"" + name + "\", \"age\": 30}")
                .post("/users").then().statusCode(201).extract().path("id");
    }

    private void follow(int userId, int followerId, int expectedStatus) {
        given().contentType(ContentType.JSON).body("{\"followerId\": " + followerId + "}")
                .put("/users/" + userId + "/followers").then().statusCode(expectedStatus);
    }

    private void listPosts(int userId, int followerId, int expectedStatus) {
        given().contentType(ContentType.JSON).header("followerId", followerId)
                .get("/users/" + userId + "/posts").then().statusCode(expectedStatus);
    }
}
