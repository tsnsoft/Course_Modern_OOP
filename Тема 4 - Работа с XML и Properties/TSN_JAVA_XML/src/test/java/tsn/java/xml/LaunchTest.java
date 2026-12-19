package tsn.java.xml;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Модульные тесты JUnit 5 для проверки алгоритма обмена min/max и сохранения Properties в XML.
 */
class LaunchTest {

    @Test
    void swapsMinAndMaxElements() {
        // Проверяем обмен минимального (1) и максимального (9) элементов
        int[][] src = {{4, 5, 6}, {1, 9, 2}};
        int[][] res = Launch.swapMinMax(src);
        assertEquals(9, res[1][0]);
        assertEquals(1, res[1][1]);
    }

    @Test
    void savesAndReloadsMatrixXml(@TempDir Path tempDir) throws IOException {
        // Проверяем цикл записи и обратного чтения матрицы в XML и .properties
        Path xml = tempDir.resolve("test.xml");
        Path prop = tempDir.resolve("test.properties");
        Properties props = new Properties();
        int[][] m = {{1, 2}, {3, 4}};
        Launch.writeMatrix(props, "m", m);
        Launch.saveProperties(props, xml, prop, "Тест UTF-8");

        assertArrayEquals(m, Launch.readMatrix(Launch.loadProperties(xml), "m", 2, 2));
    }
}
