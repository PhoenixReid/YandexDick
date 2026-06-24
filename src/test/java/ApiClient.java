import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ApiClient {

    public static Response get(String endpoint, String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .get(endpoint);
    }


    public static Response get(String endpoint) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .when()
                .get(endpoint);
    }



    public static Response put(String endpoint, String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .put(endpoint);
    }



    public static Response post(String endpoint, String from, String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("from", from)
                .queryParam("path", path)
                .when()
                .post(endpoint);
    }




    public static Response delete(String endpoint, String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .delete(endpoint);
    }

    public static Response getUploadLink(String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .get(testData.UploadPath);
    }


    public static Response uploadFile(String uploadUrl, String content) {
        return given()
                .header("Content-Type", "text/plain; charset=UTF-8")
                .body(content)
                .when()
                .put(uploadUrl);
    }


    public static Response getDownloadLink(String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .get(testData.DownloadPath);
    }


    public static Response downloadFile(String downloadUrl) {
        return given()
                .when()
                .get(downloadUrl);
    }


    public static Response getFilesList(String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .get(testData.FilesPath);
    }


    public static Response renameResource(String path, String newName) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .queryParam("path", path)
                .body("{\"name\":\"" + newName + "\"}")
                .when()
                .patch(testData.ResoursePath);
    }

    public static Response uploadFileFromUrl(String path, String externalUrl) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .queryParam("url", externalUrl)
                .when()
                .post(testData.UploadPath);
    }

    public static Response getPublicResource(String publicKey) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Accept", "application/json")
                .queryParam("public_key", publicKey)
                .when()
                .get("/v1/disk/public/resources");
    }

    public static Response deleteFileToTrash(String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .delete(testData.ResoursePath);
    }


    public static Response getTrashContents() {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .when()
                .get("/v1/disk/trash/resources");
    }


    public static Response getTrashResource(String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .get("/v1/disk/trash/resources");
    }


    public static Response clearTrash() {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .when()
                .delete("/v1/disk/trash/resources");
    }

    public static Response getPublicResourceFiles(String publicKey) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Accept", "application/json")
                .queryParam("public_key", publicKey)
                .when()
                .get("/v1/disk/public/resources/files");
    }

    public static Response publishResource(String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .queryParam("path", path)
                .body("{\"public\": true}")
                .when()
                .patch(testData.ResoursePath);
    }

    public static Response getPublicResourcesList() {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .when()
                .get("/v1/disk/resources/public");
    }


    public static Response unpublishResource(String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("path", path)
                .when()
                .put("/v1/disk/resources/unpublish");
    }

    public static Response getDiskInfo() {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .when()
                .get("/v1/disk");
    }

    public static Response savePublicResourceToDisk(String publicKey, String path) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Authorization", "OAuth " + testData.Token)
                .header("Accept", "application/json")
                .queryParam("public_key", publicKey)
                .queryParam("path", path)
                .when()
                .post("/v1/disk/public/resources/save-to-disk");
    }


    public static Response getPublicResourceDownloadLink(String publicKey) {
        return given()
                .baseUri(testData.BaseURL)
                .header("Accept", "application/json")
                .queryParam("public_key", publicKey)
                .when()
                .get("/v1/disk/public/resources/download");
    }


    public static Response downloadPublicResource(String downloadUrl) {
        return given()
                .when()
                .get(downloadUrl);
    }

}
