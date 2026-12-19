package tsn.java.domxml;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Учебный пример разбора XML-файла с помощью стандартного Java DOM API (с защитой от XXE).
 */
public class Launch {

    public static void main(String[] args) {
        // Включаем UTF-8 для корректного вывода кириллицы в консоли NetBeans на JDK 17
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        // Если путь к файлу передан аргументом – читаем его, иначе берём встроенный ресурс /students.xml
        try (InputStream in = (args.length > 0)
                ? Files.newInputStream(Path.of(args[0]))
                : Launch.class.getResourceAsStream("/students.xml")) {
            if (in == null) {
                System.err.println("Файл students.xml не найден!");
                return;
            }
            // Разбираем XML-поток в список студентов и печатаем результат
            List<Student> students = parseStudents(in);
            System.out.println("Список студентов из XML:");
            for (Student s : students) {
                System.out.println("  " + s);
            }
        } catch (Exception e) {
            System.err.println("Ошибка разбора XML: " + e.getMessage());
        }
    }

    /**
     * Загружает XML-документ в DOM-дерево и извлекает все элементы &lt;Student&gt;.
     */
    public static List<Student> parseStudents(InputStream input) throws Exception {
        // Настраиваем безопасную фабрику DOM-парсера (отключаем DOCTYPE для защиты от XXE-атак)
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        // Строим дерево документа и нормализуем текстовые узлы
        Document doc = factory.newDocumentBuilder().parse(input);
        doc.getDocumentElement().normalize();

        // Находим все узлы с тегом <Student>
        NodeList list = doc.getElementsByTagName("Student");
        List<Student> result = new ArrayList<>(list.getLength());
        for (int i = 0; i < list.getLength(); i++) {
            Node node = list.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element el = (Element) node;
                // Считываем значения дочерних тегов <name> и <age>
                String name = el.getElementsByTagName("name").item(0).getTextContent().trim();
                int age = Integer.parseInt(el.getElementsByTagName("age").item(0).getTextContent().trim());
                result.add(new Student(name, age));
            }
        }
        return result;
    }
}
