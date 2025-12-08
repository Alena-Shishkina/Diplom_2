package ru.yandex.practicum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.practicum.model.User;
import ru.yandex.practicum.steps.UserSteps;

import java.util.UUID;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.*;

@DisplayName("Login User API tests")
public class LoginUserTests extends BaseTest {

    private static final String MSG_INCORRECT_CREDENTIALS = "email or password are incorrect";

    private final UserSteps userSteps = new UserSteps();
    private User user;
    private String createdAccessToken;

    @Before
    public void setUp() {
        Faker faker = new Faker();
        String unique = UUID.randomUUID().toString().substring(0, 8);

        user = new User()
                .setEmail("test+" + unique + "@example.com")
                .setPassword(faker.internet().password(8, 16))
                .setName(faker.name().firstName() + "_" + unique);

        ValidatableResponse createResponse = userSteps.createUser(user).statusCode(SC_OK);
        String token = userSteps.extractAccessToken(createResponse);
        assertNotNull("Access token должен быть получен после регистрации", token);

        createdAccessToken = token;
        user.setAccessToken(createdAccessToken);
    }

    @Test
    @DisplayName("Успешная авторизация пользователя")
    @Description("Позитивный тест: пользователь успешно авторизуется и получает accessToken")
    public void shouldLoginUserTest() {
        ValidatableResponse response = userSteps.loginUser(new User().setEmail(user.getEmail()).setPassword(user.getPassword()))
                .statusCode(SC_OK);

        response.body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Авторизация с неверным email")
    @Description("Негативный тест: попытка логина с неверным email должна вернуть 401 и сообщение об ошибке")
    public void errorAuthorizationWithWrongEmailTest() {
        User wrongEmailUser = new User()
                .setEmail("nonexistent+" + UUID.randomUUID().toString().substring(0, 6) + "@example.com")
                .setPassword(user.getPassword());

        userSteps.loginUser(wrongEmailUser)
                .statusCode(SC_UNAUTHORIZED)
                .body("message", equalTo(MSG_INCORRECT_CREDENTIALS));
    }

    @Test
    @DisplayName("Авторизация с неверным password")
    @Description("Негативный тест: попытка логина с неверным паролем должна вернуть 401 и сообщение об ошибке")
    public void errorAuthorizationWithWrongPasswordTest() {
        User wrongPasswordUser = new User()
                .setEmail(user.getEmail())
                .setPassword("wrong_password_" + UUID.randomUUID().toString().substring(0, 6));

        userSteps.loginUser(wrongPasswordUser)
                .statusCode(SC_UNAUTHORIZED)
                .body("message", equalTo(MSG_INCORRECT_CREDENTIALS));
    }

    @After
    public void tearDown() {
        if (createdAccessToken != null && !createdAccessToken.isEmpty()) {
            try {
                ValidatableResponse delResp = userSteps.deleteUser(createdAccessToken);
                int status = delResp.extract().statusCode();
                if (status == SC_ACCEPTED || status == SC_OK) {
                    System.out.println("Пользователь успешно удалён, статус: " + status);
                } else {
                    System.out.println("Удаление пользователя вернуло статус: " + status +
                            ", тело: " + delResp.extract().asString());
                }
            } catch (Exception e) {
                System.out.println("Ошибка при удалении пользователя: " + e.getMessage());
            }
        } else {
            System.out.println("Токен не был получен. Удаление пользователя невозможно.");
        }
    }
}