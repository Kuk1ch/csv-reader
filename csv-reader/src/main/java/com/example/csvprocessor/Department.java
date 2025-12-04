package com.example.csvprocessor;

import java.util.Objects;

/**
 * Класс, представляющий подразделение в организации
 */
public class Department {
    private final int id;
    private final String name;

    /**
     * Конструктор подразделения
     *
     * @param id   уникальный идентификатор подразделения
     * @param name название подразделения
     */
    public Department(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * @return уникальный идентификатор подразделения
     */
    public int getId() {
        return id;
    }

    /**
     * @return название подразделения
     */
    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Department that = (Department) o;
        return id == that.id && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return String.format("Department{id=%d, name='%s'}", id, name);
    }
}