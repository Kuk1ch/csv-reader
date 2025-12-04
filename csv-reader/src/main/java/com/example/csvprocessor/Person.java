package com.example.csvprocessor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Класс, представляющий человека (сотрудника) в организации
 */
public class Person {
    private final int id;
    private final String name;
    private final String gender;
    private final Department department;
    private final double salary;
    private final LocalDate birthDate;

    /**
     * Конструктор человека
     *
     * @param id         уникальный идентификатор
     * @param name       имя человека
     * @param gender     пол
     * @param department подразделение
     * @param salary     зарплата
     * @param birthDate  дата рождения
     */
    public Person(int id, String name, String gender, Department department,
                  double salary, LocalDate birthDate) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.department = department;
        this.salary = salary;
        this.birthDate = birthDate;
    }

    /**
     * @return уникальный идентификатор
     */
    public int getId() {
        return id;
    }

    /**
     * @return имя человека
     */
    public String getName() {
        return name;
    }

    /**
     * @return пол
     */
    public String getGender() {
        return gender;
    }

    /**
     * @return подразделение
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * @return зарплата
     */
    public double getSalary() {
        return salary;
    }

    /**
     * @return дата рождения
     */
    public LocalDate getBirthDate() {
        return birthDate;
    }

    /**
     * @return возраст человека в годах
     */
    public int getAge() {
        return LocalDate.now().getYear() - birthDate.getYear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return id == person.id &&
                Double.compare(person.salary, salary) == 0 &&
                Objects.equals(name, person.name) &&
                Objects.equals(gender, person.gender) &&
                Objects.equals(department, person.department) &&
                Objects.equals(birthDate, person.birthDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, gender, department, salary, birthDate);
    }

    @Override
    public String toString() {
        return String.format(
                "Person{id=%d, name='%s', gender='%s', department=%s, salary=%.2f, birthDate=%s, age=%d}",
                id, name, gender, department, salary,
                birthDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                getAge()
        );
    }
}