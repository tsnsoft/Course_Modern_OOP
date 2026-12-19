# TSN_JAVA_DOM_XML_DEMO

Простой учебный пример разбора XML-файла через стандартный Java DOM API с защитой от XXE (**Apache Maven**, **JDK 17 / 21 / 25 LTS**, **JUnit 5**).

![Вывод программы TSN_JAVA_DOM_XML_DEMO](screenshot.png)

## Структура (`tsn.java.domxml`)

- `Student.java` – модель студента (`record`).
- `Launch.java` – чтение `/students.xml` из `src/main/resources` и вывод в консоль (UTF-8).

## Запуск

В **Apache NetBeans** откройте проект через `pom.xml` и нажмите **Run (F6)**:

```bash
mvn clean test
mvn exec:java
mvn package
java -jar target/tsn-java-dom-xml-demo-2.0.0.jar
```
