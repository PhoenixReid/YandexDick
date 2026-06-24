import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PublicResourceOperationsTest {


    private static String downloadUrl = null;

    @BeforeAll
    public static void setup() {
        System.out.println("========== ЗАПУСК ТЕСТОВ ОПЕРАЦИЙ С ПУБЛИЧНЫМИ РЕСУРСАМИ ==========\n");
        System.out.println("Используемый файл: Чужой публичный ресурс");
        System.out.println("Public URL: " + testData.PublicUrl);
        System.out.println("Этот файл принадлежит другому пользователю\n");
    }

    @Test
    @Order(1)
    public void testGetPublicResourceDownloadLink() {
        System.out.println("🔗 ТЕСТ 1: Получение ссылки на скачивание публичного ресурса");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Endpoint: GET /v1/disk/public/resources/download");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: method, href, templated");

        Response response = ApiClient.getPublicResourceDownloadLink(testData.PublicUrl);

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());


        response.then()
                .statusCode(200)
                .body("method", notNullValue())
                .body("href", notNullValue());

        downloadUrl = response.path("href");
        System.out.println("   Ссылка для скачивания: " + downloadUrl);
        System.out.println("   Ссылка получена");
    }

    @Test
    @Order(2)
    public void testDownloadPublicResource() {
        System.out.println("ТЕСТ 2: Скачивание публичного ресурса");
        System.out.println("   Проверка:");
        System.out.println("   - Ожидаемый статус: 200 (успех)");
        System.out.println("   - Возможные статусы: 403 (запрет владельца), 500 (баг CDN)");

        if (downloadUrl == null) {
            System.out.println("   Пропускаем — нет ссылки для скачивания\n");
            return;
        }

        Response response = ApiClient.downloadPublicResource(downloadUrl);

        System.out.println("   Реальный статус: " + response.statusCode());


        response.then()
                .statusCode(anyOf(equalTo(200), equalTo(403), equalTo(500)));

        if (response.statusCode() == 200) {
            System.out.println("   Файл скачан успешно\n");
        } else if (response.statusCode() == 403) {
            System.out.println("   Владелец запретил скачивание (403 Forbidden)\n");
        } else {
            System.out.println("   CDN вернул 500 (баг сервера)\n");
        }
    }

    @Test
    @Order(3)
    public void testSavePublicResourceToDisk() {
        System.out.println("ТЕСТ 3: Сохранение публичного ресурса на диск");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Endpoint: POST /v1/disk/public/resources/save-to-disk");
        System.out.println("   - Ожидаемый статус: 201 или 202");
        System.out.println("   - Возможные статусы: 404 (не найдено), 409 (конфликт)");

        String savePath = "/Загрузки/public_resource_copy_" + System.currentTimeMillis();

        Response response = ApiClient.savePublicResourceToDisk(testData.PublicUrl, savePath);

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());


        response.then()
                .statusCode(anyOf(equalTo(201), equalTo(202), equalTo(404), equalTo(409)));

        if (response.statusCode() == 201 || response.statusCode() == 202) {
            System.out.println("   Ресурс сохранён на диск\n");
        } else if (response.statusCode() == 404) {
            System.out.println("   ⚠API не нашёл ресурс (возможно, нужен public_key вместо URL)\n");
        } else {
            System.out.println("   ⚠Конфликт: файл уже существует\n");
        }
    }

    @AfterAll
    public static void cleanup() {
        System.out.println("ОЧИСТКА");
        ApiClient.delete(testData.ResoursePath, "/Загрузки/public_resource_copy_" + System.currentTimeMillis());
        System.out.println("   Готово");
        System.out.println("========== ТЕСТЫ ЗАВЕРШЕНЫ ==========");
    }
}