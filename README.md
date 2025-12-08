## API Тестирование Stellar Burgers — Автотесты (JUnit4 + RestAssured + Allure)

### Данный проект содержит автоматизированные тесты для API сервиса Stellar Burgers, проверяющие функциональность:

- регистрации и авторизации пользователей, 
- создания заказов, 
- работы с ингредиентами.

### Тесты написаны с использованием:

- Java 11 
- JUnit4 
- RestAssured 
- Allure 
- DataFaker для генерации тестовых данных

## POJO Модели
### User.java
Используется для формирования JSON тела при:
- регистрации, 
- авторизации, 
- удалении пользователя.

### Order.java 
- Используется для отправки тела заказа.

## Step-классы (Allure Steps)
### UserSteps.java
Обёртка над вызовами API для работы с пользователем.

1. createUser(User user)

POST /api/auth/register
Создает нового пользователя.

2. loginUser(User credentials)

POST /api/auth/login
Авторизация пользователя.

3. deleteUser(String bearerToken)

DELETE /api/auth/user
Удаление пользователя по токену.

4. extractAccessToken(response)

Извлекает accessToken из ответа API.

### OrderSteps.java
Шаги работы с заказами и ингредиентами.

1. createOrder(Order order, String bearerToken)

POST /api/orders
Создание заказа с авторизацией.

2. getIngredients()

GET /api/ingredients
Возвращает список всех ингредиентов.

3. getValidIngredientIds()

Возвращает список валидных id ингредиентов:
data._id из ответа.

## Тестовые классы

### CreateUserTests
Тестирует регистрацию пользователя.
Методы:
1.  shouldCreateUserTest

Позитивный тест — успешное создание пользователя.

2. impossibleCreateIdenticalUsersTest

Негативный тест — невозможность создать двух одинаковых пользователей.

3. shouldNotCreateUserWithoutName

Ошибка при попытке регистрации без имени.

4. shouldNotCreateUserWithoutEmail

Ошибка при регистрации без email.

5. shouldNotCreateUserWithoutPassword

Ошибка при регистрации без пароля.

6. shouldNotCreateUserWithEmptyFields

Ошибка при передаче всех пустых обязательных полей.

### LoginUserTests
Тестирует авторизацию пользователя.
Методы:
1. shouldLoginUserTest

Позитивный тест — корректная авторизация.

2. errorAuthorizationWithWrongEmailTest

Авторизация с неверным email.

3. errorAuthorizationWithWrongPasswordTest

Авторизация с неверным паролем.

Перед тестами в @Before создаётся новый пользователь, токен сохраняется.

###  CreateOrderTests
Тестирует функциональность создания заказа.
Методы:
1. shouldCreateOrderWithAuthAndIngredients

Успешное создание заказа с авторизацией и валидными ингредиентами.

2. shouldFailToCreateOrderWithoutAuth

Создание заказа без авторизации (проверка ошибки).

3. shouldFailToCreateOrderWithoutIngredients

Создание заказа без ингредиентов — ожидается ошибка.

4. shouldFailToCreateOrderWithInvalidHash

Создание заказа с некорректным id ингредиентов.

### RestConfig.java

Содержит базовые константы и эндпоинты.

### BaseTest.java
Содержит общую настройку RestAssured:

- базовый URI, 
- ContentType.JSON, 
- фильтры Allure.

Все тесты наследуются от BaseTest.

### Запуск тестов
Через Maven:
mvn clean test

### Формирование отчёта Allure:
allure serve target/allure-results