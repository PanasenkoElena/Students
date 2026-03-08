import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import ru.courses.main.Student;
import lombok.*;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class StudentsTest {
    @Test
    @DisplayName("Конструктор должен корректно устанавливать имя и инициализировать пустой список")
    void constructorShouldInitializeFields() {
        String testName = "Алексей";
        Student student = new Student(testName);
        assertEquals(testName, student.getName(), "Имя должно совпадать с переданным в конструктор");
        assertNotNull(student.getGrades(), "Список оценок не должен быть null");
        assertTrue(student.getGrades().isEmpty(), "Новый студент должен иметь пустой список оценок");
    }

    @Test
    @DisplayName("Конструктор не должен позволять создавать студента с null-именем")
    void constructorShouldHandleNullName() {
        assertThrows(NullPointerException.class, () -> {
            new Student(null);
        });
    }

    @Test
    void testAddGradeSuccess() throws Exception {
        Student student = new Student("Константин");
        try (CloseableHttpClient mockClient = mock(CloseableHttpClient.class); CloseableHttpResponse mockResponse = mock(CloseableHttpResponse.class); MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockClient);
            HttpEntity entity = new StringEntity("true");
            when(mockResponse.getEntity()).thenReturn(entity);
            when(mockClient.execute(any())).thenReturn(mockResponse);
            student.addGrade(5);
            assertEquals(1, student.getGrades().size());
            assertEquals(5, student.getGrades().get(0));
        }
    }

    @Test
    void testAddGradeInvalid() throws Exception {
        Student student = new Student("Альфред");
        try (CloseableHttpClient mockClient = mock(CloseableHttpClient.class); CloseableHttpResponse mockResponse = mock(CloseableHttpResponse.class); MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockClient);
            HttpEntity entity = new StringEntity("false");
            when(mockResponse.getEntity()).thenReturn(entity);
            when(mockClient.execute(any())).thenReturn(mockResponse);
            assertThrows(IllegalArgumentException.class, () -> student.addGrade(33));
        }
    }


    @Test
    @DisplayName("Проверка инкапсуляции: оценки нельзя изменить")
    void shouldProtectGradesFromExternalModification() throws IOException, ParseException {
        Student student = new Student("Мирослав");
        try (var mockClient = mock(CloseableHttpClient.class); var mockResponse = mock(CloseableHttpResponse.class); var mockedHttpClients = mockStatic(HttpClients.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockClient);
            when(mockResponse.getEntity()).thenReturn(new StringEntity("true"));
            when(mockClient.execute(any())).thenReturn(mockResponse);
            student.addGrade(2);
            List<Integer> externalGrades = student.getGrades();
            try {
                externalGrades.add(5);
                fail("Должно было быть выброшено UnsupportedOperationException");
            } catch (UnsupportedOperationException e) {
            }
        }
    }


    @Test
    @DisplayName("Проверка равенства (equals и hashCode)")
    void testEqualsAndHashCode() throws Exception {
        try (MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class);
             CloseableHttpClient mockClient = mock(CloseableHttpClient.class);
             CloseableHttpResponse mockResponse = mock(CloseableHttpResponse.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockClient);
            when(mockResponse.getEntity()).thenReturn(new StringEntity("true"));
            when(mockClient.execute(any())).thenReturn(mockResponse);
            Student student1 = new Student("Петр");
            Student student2 = new Student("Петр");
            student1.addGrade(4);
            student2.addGrade(4);
            assertEquals(student1, student2);
            assertEquals(student1.hashCode(), student2.hashCode());
        }
    }

    @Test
    @DisplayName("Смена имени студента")
    void shouldChangeName() {
        Student student = new Student("Старомир");
        student.setName("Новомир");
        assertEquals("Новомир", student.getName());
    }

    @Test
    void testToString() throws Exception {
        try (MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class);
             CloseableHttpClient mockClient = mock(CloseableHttpClient.class);
             CloseableHttpResponse mockResponse = mock(CloseableHttpResponse.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockClient);
            when(mockResponse.getEntity()).thenReturn(new StringEntity("true"));
            when(mockClient.execute(any())).thenReturn(mockResponse);
            Student student = new Student("Олег");
            student.addGrade(3);
            student.addGrade(4);
            String expected = "Student(name=Олег, grades=[3, 4])";
            assertEquals(expected, student.toString(), "Метод toString должен возвращать корректную строку");
        }
    }
    @Test
    @DisplayName("Проверка расчета рейтинга")
    void testRatingWithMock() throws Exception {
        Student student = new Student("Алексей");
        try (MockedStatic<HttpClients> mockedHttpClients = mockStatic(HttpClients.class);
             CloseableHttpClient mockClient = mock(CloseableHttpClient.class);
             CloseableHttpResponse mockResponse = mock(CloseableHttpResponse.class)) {
            mockedHttpClients.when(HttpClients::createDefault).thenReturn(mockClient);
            when(mockResponse.getEntity()).thenReturn(new StringEntity("true"));
            when(mockClient.execute(any())).thenReturn(mockResponse);
            student.addGrade(3);
            student.addGrade(5);
            when(mockResponse.getEntity()).thenReturn(new StringEntity("8"));
            int result = student.raiting();
            assertEquals(8, result, "Метод должен возвращать рейтинг, полученный от сервиса");
            verify(mockClient, atLeastOnce()).execute(argThat(request ->
                    request.getRequestUri().contains("sum=8")
            ));
        }
    }
}

