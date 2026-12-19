# TSN_JAVA_XML

Простой учебный пример работы с `java.util.Properties` в форматах XML и `.properties` (**Apache Maven**, **JDK 17 / 21 / 25 LTS**, **UTF-8**, **JUnit 5**).

![Вывод программы TSN_JAVA_XML](screenshot.png)

## Структура (`tsn.java.xml`)

- `Launch.java` – единственный основной класс (чтение `/tsn_data.xml`, обмен `min`/`max`, сохранение в `data/tsn_data.xml` и `data/tsn_data.properties` в UTF-8).

## Запуск

В **Apache NetBeans** откройте проект через `pom.xml` и нажмите **Run (F6)**:

```bash
mvn clean test
mvn exec:java
mvn package
java -jar target/tsn-java-xml-2.0.0.jar
```
