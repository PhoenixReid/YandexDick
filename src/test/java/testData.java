import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class testData {
    public static final String Token = readToken();
    public static final String BaseURL = "https://cloud-api.yandex.net";
    public static final String ResoursePath = "/v1/disk/resources" ;
    public static final String TestFolder = "/test_automation_folder";
    public static final String TestFolderCopy = "/test_automation_folder_copy";
    public static final String ResoursePathCopyPath = "/v1/disk/resources/copy";
    public static final String UploadPath = "/v1/disk/resources/upload";
    public static final String DownloadPath = "/v1/disk/resources/download";
    public static final String FilesPath = "/v1/disk/resources/files";
    public static final String TestFile = "/test_automation_folder/test_file.txt";
    public static final String TestFileContent = "Привет, Яндекс Диск! Это тестовый файл.";
    public static final String PublicKey = "https://disk.yandex.ru/i/gYi5WyskHQj2UA";
    public static final String PublicUrl = "https://disk.yandex.ru/i/fvH5fhFRSODmQQ";

    private static String readToken() {
        try {
            return Files.readString(Path.of("Токен.txt")).trim();
        } catch (IOException e) {
            throw new RuntimeException("Не найден Токен.txt!", e);
        }
    }
}
