package tsn.java.domxml;

/**
 * Компактная модель (record) для хранения имени и возраста студента из XML-документа.
 */
public record Student(String name, int age) {

    @Override
    public String toString() {
        return "Name = " + name + ", Age = " + age;
    }
}
