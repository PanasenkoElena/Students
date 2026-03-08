import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.courses.main.Student;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    @DisplayName("Добавление корректной оценки")
    void shouldAddValidGrade() {
        Student student = new Student("Александр");
        student.addGrade(5);
        assertEquals(1, student.getGrades().size());
        assertEquals(5, student.getGrades().get(0));
    }

    @Test
    @DisplayName("Исключение при неверной оценке")
    void shouldThrowExceptionForInvalidGrade() {
        Student student = new Student("Пафнутий");
        assertThrows(IllegalArgumentException.class, () -> student.addGrade(1));
        assertThrows(IllegalArgumentException.class, () -> student.addGrade(6));
    }

    @Test
    @DisplayName("Проверка инкапсуляции: оценки нельзя изменить")
    void shouldProtectGradesFromExternalModification() {
        Student student = new Student("Мирослав");
        student.addGrade(2);
        List<Integer> externalGrades = student.getGrades();
        assertThrows(UnsupportedOperationException.class, () -> externalGrades.add(5));
    }

    @Test
    @DisplayName("Проверка равенства (equals и hashCode)")
    void testEqualsAndHashCode() {
        Student student1 = new Student("Петр");
        Student student2 = new Student("Петр");
        student1.addGrade(4);
        student2.addGrade(4);
        assertEquals(student1, student2);
        assertEquals(student1.hashCode(), student2.hashCode());
    }

    @Test
    @DisplayName("Смена имени студента")
    void shouldChangeName() {
        Student student = new Student("Старомир");
        student.setName("Новомир");
        assertEquals("Новомир", student.getName());
    }

    @Test
    void testToString() {

        Student student = new Student("Олег");
        student.addGrade(3);
        student.addGrade(4);
        String expected = "Student{name=Олег, marks=[3, 4]}";
        assertEquals(expected, student.toString(), "Метод toString должен возвращать корректную строку");
    }
}

