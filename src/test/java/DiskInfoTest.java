import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DiskInfoTest {

    @Test
    @Order(1)
    public void testGetDiskInfo() {
        System.out.println("📊 ТЕСТ: Получение информации о диске (GET /v1/disk)");
        System.out.println("   Проверка по документации:");
        System.out.println("   - Endpoint: GET /v1/disk");
        System.out.println("   - Ожидаемый статус: 200");
        System.out.println("   - Ожидаемые поля: total_space, used_space, trash_size");

        Response response = ApiClient.getDiskInfo();

        System.out.println("   Реальный статус: " + response.statusCode());


        response.then()
                .statusCode(200)
                .body("total_space", notNullValue())
                .body("used_space", notNullValue())
                .body("trash_size", notNullValue())
                .body("max_file_size", notNullValue());


        long totalSpace = ((Number) response.path("total_space")).longValue();
        long usedSpace = ((Number) response.path("used_space")).longValue();
        long trashSize = ((Number) response.path("trash_size")).longValue();
        long maxSize = ((Number) response.path("max_file_size")).longValue();
        long freeSpace = totalSpace - usedSpace;

        System.out.println("   Информация о диске:");
        System.out.println("   Общий объём: " + formatBytes(totalSpace));
        System.out.println("   Использовано: " + formatBytes(usedSpace));
        System.out.println("   Свободно: " + formatBytes(freeSpace));
        System.out.println("   Корзина: " + formatBytes(trashSize));
        System.out.println("   Макс. размер файла: " + formatBytes(maxSize));

        // Дополнительная информация
        String login = response.path("user.login");
        String displayName = response.path("user.display_name");
        System.out.println("   Пользователь:");
        System.out.println("   Логин: " + login);
        System.out.println("   Имя: " + displayName);
        System.out.println("   Информация получена");
    }


    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)) + " MB";
        return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}