import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class DiskConnectionTest {




    @BeforeAll
    public static void setup() {

        RestAssured.baseURI = testData.BaseURL;
    }

    @Test
    public void testDiskConnection() {

        Response response = ApiClient.get("/v1/disk/");  // ← всего 1 строка!

        response.then()
                .statusCode(200)
                .body("total_space", greaterThan(0L))
                .body("used_space", notNullValue());

        System.out.println("=== Ответ от API ===");
        System.out.println(response.asPrettyString());
    }
}