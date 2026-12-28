# Quarkus Social

REST API for a small social network, built to study **Quarkus**. Users can publish posts and follow each other, and **only followers can read a user's posts**.

This is a study project, based on this [Udemy course](https://www.udemy.com/course/aprenda-quarkus-e-desenvolva-apis-restful-poderosas-em-java/).

[Demo video](https://youtu.be/hw22KtpEEgU) (in Portuguese)

## Technologies

Java 11, Quarkus 2.3, RESTEasy, Hibernate ORM with Panache, Bean Validation, OpenAPI, JUnit 5, Mockito and REST Assured.

## Structure

| Package | Role |
|---|---|
| `controller` | REST endpoints |
| `core/usecase` | Application rules |
| `core/domain` | Entities, requests and responses |
| `dataprovider/database/repository` | Data access with Panache |
| `infrastructure` | Bean configuration and response helpers |

## Running

Requirement: JDK 11 or 17. This Quarkus version does not support JDK 21.

```shell
./mvnw quarkus:dev
```

The API runs at http://localhost:8080, with Swagger UI at http://localhost:8080/q/swagger-ui.

By default it uses an in-memory H2 database, so there is nothing to install, and the data is lost when the application stops. The PostgreSQL and MySQL settings are commented out in `application.properties`, and `db/db.sql` has the PostgreSQL tables.

## Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/users` | Create a user |
| `GET` | `/users` | List users |
| `PUT` | `/users/{id}` | Update a user |
| `DELETE` | `/users/{id}` | Delete a user |
| `POST` | `/users/{userId}/posts` | Publish a post |
| `GET` | `/users/{userId}/posts` | List a user's posts. The `followerId` header says who is reading |
| `PUT` | `/users/{userId}/followers` | Follow a user |
| `GET` | `/users/{userId}/followers` | List a user's followers |
| `DELETE` | `/users/{userId}/followers?followerId={id}` | Unfollow a user |

## Trying it out

Create two users and a post by the first one:

```shell
curl -X POST localhost:8080/users -H 'Content-Type: application/json' -d '{"name": "Ana", "age": 30}'
curl -X POST localhost:8080/users -H 'Content-Type: application/json' -d '{"name": "Bia", "age": 28}'
curl -X POST localhost:8080/users/1/posts -H 'Content-Type: application/json' -d '{"text": "Hello"}'
```

Bia does not follow Ana yet, so this returns `403`:

```shell
curl -i localhost:8080/users/1/posts -H 'Content-Type: application/json' -H 'followerId: 2'
```

After following, the same request returns the post:

```shell
curl -X PUT localhost:8080/users/1/followers -H 'Content-Type: application/json' -d '{"followerId": 2}'
```

## Tests

```shell
./mvnw test
```

There are unit tests for controllers and use cases, and `FollowerFlowTest` checks the follower rule through the API.

## Known limitations

- There is no authentication: the reader is identified only by the `followerId` header.
- Deleting a user who has posts or followers returns `500`.
- In the followers list, `id` identifies the relationship, not the follower.
