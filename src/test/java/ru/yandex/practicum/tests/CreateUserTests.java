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
import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

@DisplayName("Create User API tests")
public class CreateUserTests extends BaseTest {

    private static final String MSG_REQUIRED_FIELDS = "Email, password and name are required fields";
    private static final String MSG_USER_EXISTS = "User already exists";

    private final UserSteps userSteps = new UserSteps();
    private User user;
    private String createdAccessToken;

    @Before
    public void setUp() {
        Faker faker = new Faker();
        String unique = UUID.randomUUID().toString().substring(0, 8);

        String email = "test+" + unique + "@" + "example.com";

        user = new User()
                .setEmail(email)
                .setPassword(faker.internet().password(8, 16))
                .setName(faker.name().firstName() + "_" + unique);

        createdAccessToken = null;
    }

    @Test
    @DisplayName("Создание пользователя с заполненными полями")
    @Description("Позитивный тест: регистрация нового пользователя")
    public void shouldCreateUserTest() {
        ValidatableResponse response = userSteps.createUser(user).statusCode(SC_OK);


        response.body("accessToken", notNullValue());
        String token = userSteps.extractAccessToken(response);
        assertNotNull("Access token должен быть в ответе", token);
        createdAccessToken = token;
    }

    @Test
    @DisplayName("Ошибка создания одинаковых пользователей")
    @Description("Негативный тест: повторная регистрация одного и того же email должна вернуть ошибку")
    public void impossibleCreateIdenticalUsersTest() {

        ValidatableResponse first = userSteps.createUser(user).statusCode(SC_OK);
        String token = userSteps.extractAccessToken(first);
        assertNotNull("После первой регистрации должен вернуться токен", token);
        createdAccessToken = token;

        userSteps.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(MSG_USER_EXISTS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Ошибка: создание пользователя без name")
    @Description("Негативный тест: отсутствует name")
    public void shouldNotCreateUserWithoutName() {
        user.setName("");
        userSteps.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(MSG_REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Ошибка: создание пользователя без email")
    @Description("Негативный тест: отсутствует email")
    public void shouldNotCreateUserWithoutEmail() {
        user.setEmail("");
        userSteps.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(MSG_REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Ошибка: создание пользователя без password")
    @Description("Негативный тест: отсутствует password")
    public void shouldNotCreateUserWithoutPassword() {
        user.setPassword("");
        userSteps.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(MSG_REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Ошибка: создание пользователя без email, password, name")
    @Description("Негативный тест: все обязательные поля пустые")
    public void shouldNotCreateUserWithEmptyFields() {
        user.setEmail("");
        user.setPassword("");
        user.setName("");
        userSteps.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(MSG_REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @After
    public void tearDown() {
        if (createdAccessToken != null && !createdAccessToken.isEmpty()) {
            try {
                ValidatableResponse delResp = userSteps.deleteUser(createdAccessToken);
                int status = delResp.extract().statusCode();
                if (status == SC_ACCEPTED || status == SC_OK) {
                    System.out.println("Пользователь успешно удалён, статус: " + status);

                    createdAccessToken = null;
                } else {
                    System.out.println("Удаление пользователя вернуло статус: " + status +
                            ", тело: " + delResp.extract().asString());
                }
            } catch (Exception e) {

                System.out.println("Ошибка при удалении пользователя: " + e.getMessage());
            }
        } else {
            System.out.println("Пользователь не был создан или токен отсутствует. Удаление не требуется.");
        }
    }
}