import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PublicResourcesTest {

    // Публичный URL файла TESTS_REPORT.md
    private static final String PublicKey = "https://disk.yandex.ru/i/gYi5WyskHQj2UA";

    @BeforeAll
    public static void setup() {
        System.out.println("\n========== ЗАПУСК ТЕСТОВ ПУБЛИЧНЫХ РЕСУРСОВ ==========\n");
        System.out.println("📄 Используемый публичный файл: TESTS_REPORT.md");
        System.out.println("🔑 Public URL: " + PublicKey + "\n");
    }

    @Test
    @Order(1)
    public void testGetPublicResourceMetadata() {
        System.out.println("ТЕСТ 1: Получение метаинформации о публичном ресурсе");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Endpoint: GET /v1/disk/public/resources");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: path, type, name, public_key, public_url");

        Response response = ApiClient.getPublicResource(PublicKey);

        System.out.println("   Реальный статус: " + response.statusCode());


        response.then()
                .statusCode(200)
                .body("path", notNullValue())
                .body("type", notNullValue())
                .body("name", equalTo("TESTS_REPORT.md"))
                .body("public_key", notNullValue())
                .body("public_url", notNullValue());

        System.out.println("   Имя файла: " + response.path("name"));
        System.out.println("   Тип: " + response.path("type"));
        System.out.println("   Размер: " + response.path("size") + " байт");
        System.out.println("   Public key (внутренний): " + response.path("public_key"));
        System.out.println("   Public URL: " + response.path("public_url"));
        System.out.println("   Метаинформация получена\n");
    }

    @AfterAll
    public static void cleanup() {
        System.out.println("🗑ОЧИСТКА");
        System.out.println("   Публичный файл остаётся доступным");
        System.out.println("========== ТЕСТЫ ЗАВЕРШЕНЫ ==========");
    }
}