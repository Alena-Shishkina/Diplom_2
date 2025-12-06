package ru.yandex.practicum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.practicum.model.Order;
import ru.yandex.practicum.model.User;
import ru.yandex.practicum.steps.OrderSteps;
import ru.yandex.practicum.steps.UserSteps;

import java.util.List;
import java.util.UUID;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

@DisplayName("Create Order API tests")
public class CreateOrderTests extends BaseTest {

    private final UserSteps userSteps = new UserSteps();
    private final OrderSteps orderSteps = new OrderSteps();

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

        createdAccessToken = null;
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и правильными ингредиентами")
    @Description("Позитивный тест: создание нового заказа")
    public void shouldCreateOrderWithAuthAndIngredients() {

        List<String> validIngredients = OrderSteps.getValidIngredientIds();
        assertNotNull("Список валидных ингредиентов не должен быть null", validIngredients);
        assertFalse("Список валидных ингредиентов не должен быть пуст", validIngredients.isEmpty());

        userSteps.createUser(user).statusCode(SC_OK);
        ValidatableResponse loginResponse = userSteps.loginUser(new User().setEmail(user.getEmail()).setPassword(user.getPassword()));
        String token = userSteps.extractAccessToken(loginResponse);
        assertNotNull("Токен после логина должен быть получен", token);
        createdAccessToken = token;

        Order order = new Order(validIngredients);
        ValidatableResponse response = orderSteps.createOrder(order, createdAccessToken);
        response
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Позитивный кейс API: создание публичного заказа")
    public void shouldCreateOrderWithoutAuth() {

        List<String> validIngredients = OrderSteps.getValidIngredientIds();
        assertNotNull(validIngredients);
        assertFalse(validIngredients.isEmpty());

        Order order = new Order(List.of(validIngredients.get(0)));
        ValidatableResponse response = orderSteps.createOrderWithoutAuth(order);

        response
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Негативный тест: без выбора ингредиентов нельзя создать заказ")
    public void shouldFailToCreateOrderWithoutIngredients() {

        userSteps.createUser(user).statusCode(SC_OK);
        ValidatableResponse loginResponse = userSteps.loginUser(new User().setEmail(user.getEmail()).setPassword(user.getPassword()));
        String token = userSteps.extractAccessToken(loginResponse);
        assertNotNull(token);
        createdAccessToken = token;


        Order emptyOrder = new Order();
        ValidatableResponse response = orderSteps.createOrder(emptyOrder, createdAccessToken);

        response
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("Негативный тест: с неверным набором ингредиентов нельзя создать заказ")
    public void shouldFailToCreateOrderWithInvalidHash() {
        userSteps.createUser(user).statusCode(SC_OK);
        ValidatableResponse loginResponse = userSteps.loginUser(new User().setEmail(user.getEmail()).setPassword(user.getPassword()));
        String token = userSteps.extractAccessToken(loginResponse);
        assertNotNull(token);
        createdAccessToken = token;

        List<String> invalidIngredients = List.of("invalid_ingredient_hash");
        Order fakeOrder = new Order(invalidIngredients);

        ValidatableResponse response = orderSteps.createOrder(fakeOrder, createdAccessToken);

        int status = response.extract().statusCode();
        assertEquals("Ожидается 500 при неверных id ингредиентов, фактически: " + status, SC_INTERNAL_SERVER_ERROR, status);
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
        }
    }
}