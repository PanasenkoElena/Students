import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.*;
import java.util.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
// java -jar RestApp.jar

public class RestTest {
    private int currentStudentId;
    private String currentStudentName;
    private Map<String, Object> studentData;
    private List<Integer> marks;
    private List<Integer> createdIds = new ArrayList<>();

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "http://localhost:8080";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());

    }

    private Integer createStudent(String name) {
        Map<String, Object> studentData = new HashMap<>();
        studentData.put("name", name);
        String responseBody = given()
                .contentType(ContentType.JSON)
                .body(studentData)
                .when()
                .post("/student")
                .then()
                .statusCode(201)
                .extract()
                .asString()
                .trim();
        int id= Integer.parseInt(responseBody);
        createdIds.add(id);
        return id;
    }

    private Integer createStudentWithMarks(String name, List<Integer> marks) {
        Map<String, Object> studentData = new HashMap<>();
        studentData.put("name", name);
        studentData.put("marks", marks);
        String responseBody = given()
                .contentType(ContentType.JSON)
                .body(studentData)
                .when()
                .post("/student")
                .then()
                .statusCode(201)
                .extract()
                .asString()
                .trim();
       int id= Integer.parseInt(responseBody);
        createdIds.add(id);
        return id;
    }

    @BeforeEach
    public void createStudentBeforeTest(TestInfo testInfo) {
        System.out.println("\n>>> RUNNING: " + testInfo.getDisplayName());
        System.out.println("--------------------------------------------");
      currentStudentName = "Student_" + new Random().nextInt(1000);
        currentStudentId = createStudent(currentStudentName);

    }
    @AfterEach
    public void deleteEverything() {
        System.out.println("--- Авто-очистка созданных данных ---");
        for (Integer id : createdIds) {
            given().pathParam("id", id)
                    .when().delete("/student/{id}")
                    .then().statusCode(anyOf(is(200), is(404))); // Игнорируем, если уже удален
        }
    }

    @Test
    @DisplayName("Успешное получение существующего студента")
    public void testGetStudentSuccess() {
        System.out.println("Успешное получение существующего студента");
        given().log().all()
                .pathParam("id", currentStudentId)
                .when()
                .get("/student/{id}")
                .then()
                .log()
                .ifError()
                .statusCode(200)
                .body("name", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("Студента не существует")
    public void testGetStudentNotFound() {
        given().pathParam("id", -10).when().get("/student/{id}").then()
                .log().all().log().ifStatusCodeMatches(not(404)).statusCode(404);
    }

    @Test
    @DisplayName("Успешное создание нового студента")
    public void testCreateNewStudent() {
        Map<String, Object> student = new HashMap<>();
        currentStudentId=currentStudentId+1;
        student.put("id", currentStudentId);
        student.put("name", "Александр");
        given().contentType(ContentType.JSON).body(student).when().post("/student").then()
                .log().all().statusCode(201);
        given().log().all()
                .pathParam("id", currentStudentId)
                .when()
                .get("/student/{id}")
                .then()
                .log()
                .ifError()
                .statusCode(200)
                .body("name", not(emptyOrNullString()));

    }

    @Test
    @DisplayName("Успешное обновление существующего студента")
    public void testUpdateExistingStudent() {
        Map<String, Object> updateData = new HashMap<>(); // Создаем новый Map
        updateData.put("id", currentStudentId);
        updateData.put("name", "Новомир");
        updateData.put("marks",List.of(2,2,2));

        given().contentType(ContentType.JSON)
                .body(updateData) // Отправляем updateData, а не studentData
                .when().post("/student").then()
                .statusCode(201);
        given().log().all()
                .pathParam("id", currentStudentId)
                .when()
                .get("/student/{id}")
                .then()
                .log()
                .ifError()
                .statusCode(200)
                .body("name", not(emptyOrNullString()));
    }

   @Test
    @DisplayName("Создание студента с пустым Ид")
    public void testCreateStudentWithNullId() {
        Map<String, Object> student = new HashMap<>();
        student.put("id", null);
        student.put("name", "Без Ид");
       String responseBody =  given()
                .contentType(ContentType.JSON)
                .body(student)
                .when()
                .post("/student")
                .then()
                .statusCode(201)
                .extract().asString().trim();
       assertThat("ID в ответе непустой!", responseBody, not(emptyOrNullString()));
       createdIds.add(Integer.parseInt(responseBody));
   }

    @Test
    @DisplayName("Создание студента с пустым именем")
    public void testCreateStudentEmptyNameReturns400() {
        Map<String, Object> student = new HashMap<>();
        student.put("name", null);
        given().contentType(ContentType.JSON).body(student).when().post("/student").then()
                .log().all().statusCode(400);
    }

    @Test
    @DisplayName("Успешное удаление существующего студента")
    public void testDeleteStudentSuccess() {
        given().pathParam("id", currentStudentId).when().delete("/student/{id}").then()
                .log().all().statusCode(200);

       given().pathParam("id", currentStudentId)
               .when()
               .get("/student/{id}")
               .then()
               .statusCode(404);
        currentStudentId = 0;
    }

    @Test
    @DisplayName("Удаление не существующего студента")
    public void testDeleteStudentNotFound() {
        int nonExistingId = -9;
        given().pathParam("id", nonExistingId).when().delete("/student/{id}").then()
                .log().all().statusCode(404);
    }

    @Test
    @DisplayName("Запрос лучших студентов, нет студентов")
    public void testTopStudentEmptyBase() {
        given().pathParam("id", currentStudentId).when().delete("/student/{id}").then()
                .log().all().statusCode(200);
        given().when().get("/topStudent").then()
                .statusCode(200).body(is(emptyOrNullString()));

    }

    @Test
    @DisplayName("Запрос лучших студентов, нет оценок")
    public void testTopStudentNoGrades() {
        given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200)
                .body(is(emptyOrNullString()));
    }

    @Test
    @DisplayName("Запрос лучших студентов, есть один студент с максимальной средней оценкой")
    public void testTopStudentSingleWinner() {
        given().pathParam("id", currentStudentId)
                .when()
                .delete("/student/{id}")
                .then().log()
                .ifValidationFails()
                .statusCode(200);
        currentStudentName = "Student_" + new Random().nextInt(1000);
      currentStudentId=  createStudentWithMarks(currentStudentName, List.of(2,2,2));
        currentStudentName = "Student_" + new Random().nextInt(1000);
       int currentStudentId1=  createStudentWithMarks(currentStudentName, List.of(5));
        String responseBody=given().when().get("/topStudent").then()
                .statusCode(200).body("$", hasSize(1)).body("[0].name", not(emptyOrNullString())).extract()
                .asPrettyString();

       /* given().pathParam("id", currentStudentId1)
                .when()
                .delete("/student/{id}");*/
    }

    @Test
    @DisplayName("Запрос лучших студентов, есть несколько студентов")
    public void testTopStudentMultipleWinners() {
        System.out.println("Запрос лучших студентов, есть несколько студентов");
        given().pathParam("id", currentStudentId)
                .when()
                .delete("/student/{id}")
                .then()
                .statusCode(200);
        currentStudentName = "Student_" + new Random().nextInt(1000);
       currentStudentId=  createStudentWithMarks(currentStudentName, List.of(2,2,2));
        currentStudentName = "Student_" + new Random().nextInt(1000);
        int currentStudentId1=  createStudentWithMarks(currentStudentName, List.of(3,3,3));
        currentStudentName = "Student_" + new Random().nextInt(1000);
        int currentStudentId2=  createStudentWithMarks(currentStudentName, List.of(4,4,4,4));
        currentStudentName = "Student_" + new Random().nextInt(1000);
        int currentStudentId3=  createStudentWithMarks(currentStudentName, List.of(4,4,4,4));
          given()
                .when()
                .get("/topStudent")
                .then()
                .statusCode(200).body("$", hasSize(greaterThan(1)))
                .body("id",  containsInAnyOrder(currentStudentId2,currentStudentId3));

    /*    given().pathParam("id", currentStudentId1)
                .when()
                .delete("/student/{id}");
        given().pathParam("id", currentStudentId2)
                .when()
                .delete("/student/{id}");
        given().pathParam("id", currentStudentId3)
                .when()
                .delete("/student/{id}");*/

    }
}
