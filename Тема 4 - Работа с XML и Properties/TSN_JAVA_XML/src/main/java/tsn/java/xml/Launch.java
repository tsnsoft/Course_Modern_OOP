package tsn.java.xml;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Properties;

/**
 * Учебный пример работы с java.util.Properties в форматах XML и .properties (UTF-8):
 * чтение матрицы 4x5, обмен минимального и максимального элементов, сохранение результата.
 */
public class Launch {

    public static final int ROWS = 4;
    public static final int COLS = 5;

    public static void main(String[] args) {
        // Включаем UTF-8 для корректного вывода кириллицы в консоли NetBeans на JDK 17
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        // Папка для сохранения файлов результатов (по умолчанию – подпапка data)
        Path dir = (args.length > 0) ? Path.of(args[0]) : Path.of("data");
        Path xmlFile = dir.resolve("tsn_data.xml");
        Path propFile = dir.resolve("tsn_data.properties");

        System.out.println("Работа с Properties (XML и .properties), задача: MAX <-> MIN");
        System.out.println("XML-файл:        " + xmlFile.toAbsolutePath());
        System.out.println("Properties-файл: " + propFile.toAbsolutePath());

        try {
            // Загружаем свойства (из рабочего XML-файла или из встроенного ресурса при первом запуске)
            Properties props = loadProperties(xmlFile);
            int[][] matrix = readMatrix(props, "m", ROWS, COLS);

            System.out.println("\nИсходная матрица:");
            printMatrix(matrix);

            // Выполняем алгоритм варианта: меняем местами минимум и максимум
            int[][] processed = swapMinMax(matrix);
            writeMatrix(props, "r", processed);

            // Сохраняем исходную и обработанную матрицы в XML и .properties
            saveProperties(props, xmlFile, propFile, "Обновлено: " + LocalDateTime.now());

            // Повторно считываем обработанную матрицу из XML для проверки
            System.out.println("\nОбработанная матрица (MAX <-> MIN):");
            printMatrix(readMatrix(loadProperties(xmlFile), "r", ROWS, COLS));
        } catch (IOException e) {
            System.err.println("Ошибка работы с файлами свойств: " + e.getMessage());
        }
    }

    /**
     * Загружает Properties из XML-файла на диске или из ресурса /tsn_data.xml, если файла ещё нет.
     */
    public static Properties loadProperties(Path xmlFile) throws IOException {
        Properties props = new Properties();
        if (Files.exists(xmlFile)) {
            try (InputStream in = Files.newInputStream(xmlFile)) {
                props.loadFromXML(in);
            }
        } else {
            try (InputStream in = Launch.class.getResourceAsStream("/tsn_data.xml")) {
                if (in == null) {
                    throw new IOException("Ресурс /tsn_data.xml не найден");
                }
                props.loadFromXML(in);
            }
        }
        return props;
    }

    /**
     * Сохраняет объект Properties одновременно в XML и в текстовый .properties строго в кодировке UTF-8.
     */
    public static void saveProperties(Properties props, Path xmlFile, Path propFile, String comment) throws IOException {
        Files.createDirectories(xmlFile.toAbsolutePath().getParent());
        try (OutputStream out = Files.newOutputStream(xmlFile)) {
            props.storeToXML(out, comment, StandardCharsets.UTF_8);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(propFile, StandardCharsets.UTF_8)) {
            props.store(writer, comment);
        }
    }

    /**
     * Считывает матрицу заданного размера из Properties по ключам вида prefix + строка + столбец.
     */
    public static int[][] readMatrix(Properties props, String prefix, int rows, int cols) {
        int[][] m = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                m[i][j] = Integer.parseInt(props.getProperty(prefix + i + j, "0").trim());
            }
        }
        return m;
    }

    /**
     * Записывает элементы матрицы в Properties под ключами вида prefix + строка + столбец.
     */
    public static void writeMatrix(Properties props, String prefix, int[][] m) {
        for (int i = 0; i < m.length; i++) {
            for (int j = 0; j < m[i].length; j++) {
                props.setProperty(prefix + i + j, String.valueOf(m[i][j]));
            }
        }
    }

    /**
     * Находит минимальный и максимальный элементы матрицы и меняет их местами (исходный массив не портится).
     */
    public static int[][] swapMinMax(int[][] source) {
        // Копируем исходную матрицу
        int[][] m = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            m[i] = source[i].clone();
        }
        // Ищем координаты минимума и максимума
        int min = m[0][0], max = m[0][0], minI = 0, minJ = 0, maxI = 0, maxJ = 0;
        for (int i = 0; i < m.length; i++) {
            for (int j = 0; j < m[i].length; j++) {
                if (m[i][j] > max) {
                    max = m[i][j]; maxI = i; maxJ = j;
                }
                if (m[i][j] < min) {
                    min = m[i][j]; minI = i; minJ = j;
                }
            }
        }
        // Меняем найденные элементы местами
        int tmp = m[maxI][maxJ];
        m[maxI][maxJ] = m[minI][minJ];
        m[minI][minJ] = tmp;
        return m;
    }

    /** Печатает матрицу в консоль. */
    private static void printMatrix(int[][] m) {
        for (int[] row : m) {
            for (int v : row) {
                System.out.print(v + " ");
            }
            System.out.println();
        }
    }
}
