import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ResourceApiTest {

    @BeforeAll
    public static void setup() {
        System.out.println("\n========== ЗАПУСК ТЕСТОВ ==========\n");
        ApiClient.delete(testData.ResoursePath, testData.TestFolder);
        ApiClient.delete(testData.ResoursePath, testData.TestFolderCopy);
    }

    @Test
    @Order(1)
    public void testCreateFolder() {
        System.out.println("📁 ТЕСТ 1: Создание папки (PUT)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: method, href, templated: true");

        Response response = ApiClient.put(testData.ResoursePath, testData.TestFolder);

        System.out.println("   Реальный статус: " + response.statusCode());
        System.out.println("   Реальный ответ: " + response.asPrettyString());


        response.then()
                .statusCode(200)  // Документация говорит 200
                .body("method", notNullValue())
                .body("href", notNullValue())
                .body("templated", equalTo(true));  // Документация говорит true

    }

    @Test
    @Order(2)
    public void testCopyFolder() {
        System.out.println(" ТЕСТ 2: Копирование папки (POST)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 202 (асинхронно) или 201 (синхронно)");

        Response response = ApiClient.post(
                testData.ResoursePathCopyPath,
                testData.TestFolder,
                testData.TestFolderCopy
        );

        System.out.println("   Реальный статус: " + response.statusCode());


        response.then()
                .statusCode(anyOf(equalTo(202), equalTo(201)));  // Документация допускает оба варианта


    }

    @Test
    @Order(3)
    public void testGetResourceInfo() {
        System.out.println("🔍 ТЕСТ 3: Метаинформация о ресурсе (GET)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: path, type, name, created, modified, size");

        Response response = ApiClient.get(testData.ResoursePath, testData.TestFolderCopy);

        System.out.println("   Реальный статус: " + response.statusCode());


        response.then()
                .statusCode(200)
                .body("path", notNullValue())
                .body("type", notNullValue())
                .body("name", notNullValue())
                .body("created", notNullValue())
                .body("modified", notNullValue())
                .body("size", notNullValue());


    }

    @Test
    @Order(4)
    public void testUploadFile() {
        System.out.println("⬆️  ТЕСТ 4: Загрузка файла (GET + PUT)");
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
    @Order(5)
    public void testGetFilesList() {
        System.out.println(" ТЕСТ 5: Список файлов (GET)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемая структура: limit, offset, items (на верхнем уровне)");

        Response response = ApiClient.get(testData.ResoursePath, testData.TestFolder);

        System.out.println("   Реальный статус: " + response.statusCode());


        response.then()
                .statusCode(200)
                .body("limit", notNullValue())
                .body("offset", notNullValue())
                .body("items", notNullValue());  // Документация говорит items на верхнем уровне


    }

    @Test
    @Order(6)
    public void testDownloadFile() {
        System.out.println("️  ТЕСТ 6: Скачивание файла (GET)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - GET /download: статус 200, поля method, href");
        System.out.println("   - GET по ссылке: статус 200, содержимое файла");


        Response downloadLinkResponse = ApiClient.getDownloadLink(testData.TestFile);

        System.out.println("   Статус GET /download: " + downloadLinkResponse.statusCode());


        downloadLinkResponse.then()
                .statusCode(200)
                .body("method", notNullValue())
                .body("href", notNullValue());

        String downloadUrl = downloadLinkResponse.path("href");


        Response downloadResponse = ApiClient.downloadFile(downloadUrl);

        System.out.println("   Статус скачивания: " + downloadResponse.statusCode());


        downloadResponse.then()
                .statusCode(200)
                .body(equalTo(testData.TestFileContent));


    }

    @Test
    @Order(7)
    public void testRenameFile() {
        System.out.println("✏️  ТЕСТ 7: Переименование файла (PATCH)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Файл должен быть переименован");

        String newFileName = "renamed_file.txt";
        String oldFilePath = testData.TestFile;
        String newFilePath = testData.TestFolder + "/" + newFileName;


        Response renameResponse = ApiClient.renameResource(oldFilePath, newFileName);

        System.out.println("   Статус PATCH: " + renameResponse.statusCode());


        renameResponse.then()
                .statusCode(200);


        Response oldFileCheck = ApiClient.get(testData.ResoursePath, oldFilePath);

        System.out.println("   Статус проверки старого имени: " + oldFileCheck.statusCode());


        oldFileCheck.then()
                .statusCode(404);

        Response newFileCheck = ApiClient.get(testData.ResoursePath, newFilePath);

        System.out.println("   Статус проверки нового имени: " + newFileCheck.statusCode());

        newFileCheck.then()
                .statusCode(200)
                .body("name", equalTo(newFileName));  // Имя должно измениться

    }

    @Test
    @Order(8)
    public void testDeleteFolder() {
        System.out.println("️  ТЕСТ 8: Удаление папки (DELETE)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Ожидаемый статус: 204 (пустое тело) или 202 (асинхронно)");

        Response response = ApiClient.delete(testData.ResoursePath, testData.TestFolder);

        System.out.println("   Реальный статус: " + response.statusCode());

        response.then()
                .statusCode(anyOf(equalTo(204), equalTo(202)));  // Документация допускает оба варианта


    }

    @AfterAll
    public static void cleanup() {
        System.out.println("🗑️  ОЧИСТКА: Удаление тестовых данных");

        ApiClient.delete(testData.ResoursePath, testData.TestFolder);
        ApiClient.delete(testData.ResoursePath, testData.TestFolderCopy);

        System.out.println("  Всё удалено");
    }
}