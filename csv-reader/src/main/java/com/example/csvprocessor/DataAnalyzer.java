package com.example.csvprocessor;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Класс для анализа данных о людях
 */
public class DataAnalyzer {
    private final List<Person> people;

    /**
     * Конструктор анализатора
     *
     * @param people список людей для анализа
     */
    public DataAnalyzer(List<Person> people) {
        this.people = new ArrayList<>(people);
    }

    /**
     * @return общее количество людей
     */
    public int getTotalPeopleCount() {
        return people.size();
    }

    /**
     * @return количество людей по подразделениям
     */
    public Map<Department, Long> getPeopleCountByDepartment() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        Person::getDepartment,
                        Collectors.counting()
                ));
    }

    /**
     * @return средняя зарплата по подразделениям
     */
    public Map<Department, Double> getAverageSalaryByDepartment() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        Person::getDepartment,
                        Collectors.averagingDouble(Person::getSalary)
                ));
    }

    /**
     * @return максимальная зарплата по подразделениям
     */
    public Map<Department, Double> getMaxSalaryByDepartment() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        Person::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.mapping(Person::getSalary, Collectors.toList()),
                                salaries -> Collections.max(salaries)
                        )
                ));
    }

    /**
     * @return минимальная зарплата по подразделениям
     */
    public Map<Department, Double> getMinSalaryByDepartment() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        Person::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.mapping(Person::getSalary, Collectors.toList()),
                                salaries -> Collections.min(salaries)
                        )
                ));
    }

    /**
     * @return распределение людей по полу
     */
    public Map<String, Long> getGenderDistribution() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        Person::getGender,
                        Collectors.counting()
                ));
    }

    /**
     * @return распределение людей по возрасту (группы по 10 лет)
     */
    public Map<String, Long> getAgeDistribution() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        person -> {
                            int age = person.getAge();
                            int ageGroup = (age / 10) * 10;
                            return ageGroup + "-" + (ageGroup + 9);
                        },
                        Collectors.counting()
                ));
    }

    /**
     * Находит людей с зарплатой выше указанной
     *
     * @param minSalary минимальная зарплата
     * @return список людей с зарплатой выше указанной
     */
    public List<Person> getPeopleWithSalaryAbove(double minSalary) {
        return people.stream()
                .filter(person -> person.getSalary() > minSalary)
                .collect(Collectors.toList());
    }

    /**
     * Находит людей по подразделению
     *
     * @param department подразделение
     * @return список людей в указанном подразделении
     */
    public List<Person> getPeopleByDepartment(Department department) {
        return people.stream()
                .filter(person -> person.getDepartment().equals(department))
                .collect(Collectors.toList());
    }

    /**
     * @return список людей, отсортированный по зарплате (по убыванию)
     */
    public List<Person> getPeopleSortedBySalaryDesc() {
        return people.stream()
                .sorted(Comparator.comparingDouble(Person::getSalary).reversed())
                .collect(Collectors.toList());
    }

    /**
     * @return список людей, отсортированный по возрасту (по возрастанию)
     */
    public List<Person> getPeopleSortedByAgeAsc() {
        return people.stream()
                .sorted(Comparator.comparingInt(Person::getAge))
                .collect(Collectors.toList());
    }

    /**
     * @return список людей, отсортированный по возрасту (по убыванию)
     */
    public List<Person> getPeopleSortedByAgeDesc() {
        return people.stream()
                .sorted(Comparator.comparingInt(Person::getAge).reversed())
                .collect(Collectors.toList());
    }

    /**
     * @return топ-N самых высокооплачиваемых сотрудников
     */
    public List<Person> getTopEarners(int count) {
        return people.stream()
                .sorted(Comparator.comparingDouble(Person::getSalary).reversed())
                .limit(count)
                .collect(Collectors.toList());
    }

    /**
     * @return топ-N самых старших сотрудников
     */
    public List<Person> getOldestEmployees(int count) {
        return getPeopleSortedByAgeDesc().stream()
                .limit(count)
                .collect(Collectors.toList());
    }

    /**
     * @return распределение зарплат по диапазонам
     */
    public Map<String, Long> getSalaryDistribution() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        person -> {
                            double salary = person.getSalary();
                            if (salary < 2000) return "0-2000";
                            else if (salary < 4000) return "2000-4000";
                            else if (salary < 6000) return "4000-6000";
                            else if (salary < 8000) return "6000-8000";
                            else return "8000+";
                        },
                        Collectors.counting()
                ));
    }

    /**
     * @return средний возраст по подразделениям
     */
    public Map<Department, Double> getAverageAgeByDepartment() {
        return people.stream()
                .collect(Collectors.groupingBy(
                        Person::getDepartment,
                        Collectors.averagingInt(Person::getAge)
                ));
    }

    /**
     * Выводит статистику по данным
     */
    public void printStatistics() {
        System.out.println("\n=== СТАТИСТИКА ===");
        System.out.println("Общее количество людей: " + getTotalPeopleCount());

        System.out.println("\nРаспределение по полу:");
        getGenderDistribution().forEach((gender, count) ->
                System.out.printf("  %s: %d человек%n", gender, count));

        System.out.println("\nКоличество людей по подразделениям:");
        getPeopleCountByDepartment().forEach((dept, count) ->
                System.out.printf("  %s: %d человек%n", dept.getName(), count));

        System.out.println("\nСредняя зарплата по подразделениям:");
        getAverageSalaryByDepartment().forEach((dept, avgSalary) ->
                System.out.printf("  %s: %.2f%n", dept.getName(), avgSalary));

        System.out.println("\nРаспределение по возрастам:");
        getAgeDistribution().forEach((ageGroup, count) ->
                System.out.printf("  %s лет: %d человек%n", ageGroup, count));
    }

    /**
     * Выводит расширенную статистику по данным
     */
    public void printExtendedStatistics() {
        System.out.println("\n=== РАСШИРЕННАЯ СТАТИСТИКА ===");

        System.out.println("\nТоп-10 самых высокооплачиваемых сотрудников:");
        getTopEarners(10).forEach(person ->
                System.out.printf("  %s: %.2f (возраст: %d)%n",
                        person.getName(), person.getSalary(), person.getAge()));

        System.out.println("\nТоп-10 самых старших сотрудников:");
        getOldestEmployees(10).forEach(person ->
                System.out.printf("  %s: %d лет (зарплата: %.2f)%n",
                        person.getName(), person.getAge(), person.getSalary()));

        System.out.println("\nРаспределение зарплат:");
        getSalaryDistribution().forEach((range, count) ->
                System.out.printf("  %s: %d человек%n", range, count));

        System.out.println("\nСредний возраст по подразделениям:");
        getAverageAgeByDepartment().forEach((dept, avgAge) ->
                System.out.printf("  %s: %.1f лет%n", dept.getName(), avgAge));
    }
}