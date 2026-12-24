package org.recipes.user.controller;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.recipes.MariaDbIntegrationTest;
import org.recipes.testutils.RecipeHelper;
import org.recipes.testutils.UserHelper;
import org.recipes.user.dto.UpdateUserRequest;
import org.recipes.user.dto.User;
import org.recipes.user.dto.UserStats;
import org.recipes.user.dto.UserWithStats;
import org.recipes.user.entity.UserEntity;
import org.recipes.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.recipes.testutils.UserHelper.USER_1;

public class UserControllerIntTest extends MariaDbIntegrationTest {

    @Autowired UserRepository userRepository;
    @Autowired UserHelper userHelper;
    @Autowired RecipeHelper recipeHelper;

    @Test
    void canGetAllUsers() {
        // given
        userHelper.saveUsers();

        // when
        Response response = given()
                .header("Authorization", userHelper.getUser1Token())
                .get("/user/get-all");

        // then
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.getBody().as(User[].class))
                .extracting(User::getUserId)
                .containsExactlyInAnyOrder(1, 2);
    }

    @Test
    void getUserWithStats_returns_user_details_for_valid_token() {
        // given
        recipeHelper.saveRecipes();

        // when
        Response response = given()
                .headers("Authorization", userHelper.getUser1Token())
                .when()
                .get("/user/get-with-stats");
        final UserWithStats userResponse = response.as(UserWithStats.class);

        // then
        final UserEntity user = userRepository.findById(USER_1.getUserId()).get();

        assertThat(userResponse).isEqualTo(UserWithStats.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .secondName(user.getSecondName())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .stats(UserStats.builder()
                        .dateJoined(user.getCreatedDate().toLocalDate())
                        .recipes(1L)
                        .ingredients(4L)
                        .build())
                .build());
    }

    @Test
    void canGetUserById() {
        // given
        userHelper.saveUsers();
        // when
        Response response = given()
                .header("Authorization", userHelper.getUser2Token())
                .get("/user/get/2");
        // then
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.getBody().as(User.class))
                .isEqualTo(new User(2, "name2", "surname2", "email2@domain.com", "avatar_2"));
    }

    @Test
    void canDeleteUser() {
        // given
        userHelper.saveUsers();
        // when
        Response response = given()
                .header("Authorization", userHelper.getUser2Token())
                .delete("/user/delete/2");

        // then
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.getBody().asString()).isEqualTo("Successfully deleted user 2");
        assertThat(userRepository.existsById(2)).isFalse();
    }

    @Test
    void canUpdateUser() {
        // given
        userHelper.saveUsers();

        UpdateUserRequest request = UpdateUserRequest.builder()
                .userId(USER_1.getUserId())
                .firstName("newFirstName")
                .secondName("newSecondName")
                .email("newemail@domain.com")
                .build();
        UserEntity updatedUser = UserEntity.builder()
                .userId(USER_1.getUserId())
                .firstName("newFirstName")
                .secondName("newSecondName")
                .email("newemail@domain.com")
                .avatar(USER_1.getAvatar())
                .build();

        // when
        Response response = given()
                .header("Authorization", userHelper.getUser1Token())
                .body(request)
                .contentType(ContentType.JSON)
                .when()
                .put("/user/update");

        // then
        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(userRepository.findById(1).get()).usingRecursiveComparison()
                .ignoringFields("recipes", "createdDate")
                .isEqualTo(updatedUser);
    }
}
