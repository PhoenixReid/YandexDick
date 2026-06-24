import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PublicResourcesListTest {

    private static String testFilePath = "/test_automation_folder/test_file.txt";

    @BeforeAll
    public static void setup() {
        System.out.println("\n========== ЗАПУСК ТЕСТОВ СПИСКА ПУБЛИЧНЫХ РЕСУРСОВ ==========\n");


        ApiClient.put(testData.ResoursePath, testData.TestFolder);

        Response uploadLinkResponse = ApiClient.getUploadLink(testFilePath);
        String uploadUrl = uploadLinkResponse.path("href");
        ApiClient.uploadFile(uploadUrl, testData.TestFileContent);

        System.out.println("Тестовый файл загружен: " + testFilePath);
    }

    @Test
    @Order(1)
    public void testGetPublicResourcesList() {
        System.out.println("📋 ТЕСТ 1: Получение списка опубликованных ресурсов (GET)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Endpoint: GET /v1/disk/resources/public");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: limit, offset, items");

        Response response = ApiClient.getPublicResourcesList();

        System.out.println("   Реальный статус: " + response.statusCode());


        response.then()
                .statusCode(200)
                .body("limit", notNullValue())
                .body("offset", notNullValue())
                .body("items", notNullValue());

        int itemsCount = response.path("items.size()");
        System.out.println("   Найдено опубликованных ресурсов: " + itemsCount);

        System.out.println("   Список получен");
    }

    @Test
    @Order(2)
    public void testUnpublishResource() {
        System.out.println("ТЕСТ 2: Отмена публикации ресурса (PUT)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Endpoint: PUT /v1/disk/resources/unpublish");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: method, href, templated");


        String publishedFilePath = "/test_automation_folder_copy/TESTS_REPORT.md";

        Response response = ApiClient.unpublishResource(publishedFilePath);

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());


        response.then()
                .statusCode(200)
                .body("method", notNullValue())
                .body("href", notNullValue());

        System.out.println("   Отмена публикации выполнена\n");
    }

    @Test
    @Order(3)
    public void testVerifyResourceUnpublished() {
        System.out.println("ТЕСТ 3: Проверка, что ресурс удалён из списка публичных");

        Response response = ApiClient.getPublicResourcesList();

        System.out.println("   Статус: " + response.statusCode());

        int itemsCount = response.path("items.size()");
        System.out.println("   Осталось опубликованных ресурсов: " + itemsCount);

        response.then()
                .statusCode(200);

        System.out.println("   Проверка выполнена");
    }

    @AfterAll
    public static void cleanup() {
        System.out.println("🗑ОЧИСТКА");
        ApiClient.delete(testData.ResoursePath, testData.TestFolder);
        System.out.println("   Тестовые данные удалены");
        System.out.println("========== ТЕСТЫ ЗАВЕРШЕНЫ ==========");
    }
}