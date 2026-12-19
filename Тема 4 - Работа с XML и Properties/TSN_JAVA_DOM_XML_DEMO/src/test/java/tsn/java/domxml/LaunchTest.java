package tsn.java.domxml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Модульные тесты JUnit 5 для проверки разбора DOM XML и защиты от XXE.
 */
class LaunchTest {

    @Test
    void parsesBundledStudentsXml() throws Exception {
        // Проверяем чтение встроенного ресурса /students.xml
        try (InputStream in = Launch.class.getResourceAsStream("/students.xml")) {
            List<Student> students = Launch.parseStudents(in);
            assertEquals(3, students.size());
            assertEquals(new Student("Anna", 18), students.get(0));
            assertEquals(new Student("Bob", 21), students.get(2));
        }
    }

    @Test
    void blocksXxeDoctype() {
        // Документ с DOCTYPE должен отклоняться парсером
        String xxe = "<!DOCTYPE Students [ <!ENTITY x \"bad\"> ]><Students><Student><name>&x;</name><age>20</age></Student></Students>";
        assertThrows(Exception.class, () ->
                Launch.parseStudents(new ByteArrayInputStream(xxe.getBytes(StandardCharsets.UTF_8))));
    }
}
