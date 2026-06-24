import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UploadApiTest {

    @BeforeAll
    public static void setup() {
        System.out.println("\n========== ЗАПУСК ТЕСТОВ ЗАГРУЗКИ ==========\n");

        ApiClient.put(testData.ResoursePath, testData.TestFolder);
    }

    @Test
    @Order(1)
    public void testGetUploadLink() {
        System.out.println("📎 ТЕСТ 1: Получение ссылки для загрузки (GET /upload)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: method, href, templated: true, operation_id");

        Response response = ApiClient.getUploadLink(testData.TestFile);

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());


        response.then()
                .statusCode(200)
                .body("method", notNullValue())
                .body("href", notNullValue())
                .body("templated", equalTo(true))  // Документация говорит true
                .body("operation_id", notNullValue());

    }

    @Test
    @Order(2)
    public void testUploadFile() {
        System.out.println("ТЕСТ 2: Загрузка файла (GET + PUT)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - GET /upload: статус 200, поля method, href");
        System.out.println("   - PUT по ссылке: статус 201");


        Response uploadLinkResponse = ApiClient.getUploadLink(testData.TestFile);

        System.out.println("   Статус GET /upload: " + uploadLinkResponse.statusCode());


        uploadLinkResponse.then()
                .statusCode(200)
                .body("method", notNullValue())
                .body("href", notNullValue());

        String uploadUrl = uploadLinkResponse.path("href");


        Response uploadResponse = ApiClient.uploadFile(uploadUrl, testData.TestFileContent);

        System.out.println("   Статус PUT (загрузка): " + uploadResponse.statusCode());


        uploadResponse.then()
                .statusCode(201);

    }

    @Test
    @Order(3)
    public void testUploadFileFromUrl() {
        System.out.println("ТЕСТ 3: Загрузка файла по внешнему URL (POST /upload)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 200 или 202 (асинхронно)");
        System.out.println("   - Ожидаемые поля: method, href, templated");


        String externalUrl = "https://httpbin.org/bytes/1024";
        String uploadPath = "/test_automation_folder/from_url_file.txt";

        Response response = ApiClient.uploadFileFromUrl(uploadPath, externalUrl);

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());


        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(202)))
                .body("method", notNullValue())
                .body("href", notNullValue());

    }


    @AfterAll
    public static void cleanup() {
        System.out.println("ОЧИСТКА: Удаление тестовых данных");

        ApiClient.delete(testData.ResoursePath, testData.TestFolder);

        System.out.println(" Всё удалено");
        System.out.println("========== ТЕСТЫ ЗАВЕРШЕНЫ ==========");
    }
}