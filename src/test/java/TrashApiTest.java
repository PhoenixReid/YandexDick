import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TrashApiTest {

    @BeforeAll
    public static void setup() {
        System.out.println("========== ЗАПУСК ТЕСТОВ КОРЗИНЫ ==========");

        ApiClient.clearTrash();

        ApiClient.put(testData.ResoursePath, testData.TestFolder);
    }

    @Test
    @Order(1)
    public void testUploadFile() {
        System.out.println("📤 ШАГ 1: Загрузка файла для удаления");

        Response uploadLinkResponse = ApiClient.getUploadLink(testData.TestFile);
        String uploadUrl = uploadLinkResponse.path("href");

        Response uploadResponse = ApiClient.uploadFile(uploadUrl, testData.TestFileContent);

        uploadResponse.then()
                .statusCode(anyOf(equalTo(200), equalTo(201)));

        System.out.println("   Файл загружен: " + testData.TestFile + "\n");
    }

    @Test
    @Order(2)
    public void testDeleteFileToTrash() {
        System.out.println("ШАГ 2: Удаление файла (перемещение в корзину)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 204 или 202");

        Response response = ApiClient.deleteFileToTrash(testData.TestFile);

        System.out.println("   Реальный статус: " + response.statusCode());

        response.then()
                .statusCode(anyOf(equalTo(204), equalTo(202)));

        System.out.println("   Файл перемещён в корзину");
    }

    @Test
    @Order(3)
    public void testCheckFileInTrash() {
        System.out.println("🔍 ШАГ 3: Проверка наличия файла в корзине");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Файл должен быть в списке");

        Response response = ApiClient.getTrashContents();

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());

        response.then()
                .statusCode(200)
                .body("_embedded.items", notNullValue())
                .body("_embedded.items.name", hasItem("test_file.txt"));

        System.out.println("   Файл найден в корзине");
    }

    @Test
    @Order(4)
    public void testClearTrash() {
        System.out.println("ШАГ 4: Очистка корзины");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 204 или 202");

        Response response = ApiClient.clearTrash();

        System.out.println("   Реальный статус: " + response.statusCode());

        response.then()
                .statusCode(anyOf(equalTo(204), equalTo(202)));

        System.out.println("   Корзина очищена");
    }

    @Test
    @Order(5)
    public void testCheckTrashAfterClear() {
        System.out.println("ШАГ 5: Проверка, что корзина пуста");
        System.out.println("   Проверка:");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Список items должен быть пустым");

        Response response = ApiClient.getTrashContents();

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());

        response.then()
                .statusCode(200)
                .body("_embedded.items", hasSize(0));

        System.out.println("   Корзина действительно пуста\n");
    }

    @AfterAll
    public static void cleanup() {
        System.out.println("️  ФИНАЛЬНАЯ ОЧИСТКА");
        ApiClient.delete(testData.ResoursePath, testData.TestFolder);
        ApiClient.clearTrash();
        System.out.println("    Готово");
    }
}