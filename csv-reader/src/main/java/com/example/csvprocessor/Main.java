package com.example.csvprocessor;

import java.io.IOException;
import java.util.List;

/**
 * Главный класс приложения для обработки CSV файла с данными о людях
 */
public class Main {

    private static final String CSV_FILE_PATH = "people.csv";

    /**
     * Точка входа в программу
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        System.out.println("=== CSV Data Processor ===");
        System.out.println("Загрузка данных из файла: " + CSV_FILE_PATH);

        try {
            CsvDataLoader loader = new CsvDataLoader();
            List<Person> people = loader.loadPeopleFromCsv(CSV_FILE_PATH);

            System.out.printf("Успешно загружено %d человек%n", people.size());
            System.out.printf("Создано %d подразделений%n", loader.getDepartmentCache().size());

            // Выводим первых 10 человек для проверки
            System.out.println("\nПервые 10 человек из списка:");
            people.stream().limit(10).forEach(System.out::println);

            // Анализируем данные
            DataAnalyzer analyzer = new DataAnalyzer(people);
            analyzer.printStatistics();

            // Расширенная статистика
            analyzer.printExtendedStatistics();

            // Демонстрация дополнительных возможностей
            demonstrateAdditionalFeatures(analyzer, loader);

        } catch (IOException e) {
            System.err.println("Ошибка при загрузке файла: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Неожиданная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Демонстрирует дополнительные возможности анализа данных
     *
     * @param analyzer анализатор данных
     * @param loader загрузчик данных
     */
    private static void demonstrateAdditionalFeatures(DataAnalyzer analyzer, CsvDataLoader loader) {
        System.out.println("\n=== ДОПОЛНИТЕЛЬНЫЕ ВОЗМОЖНОСТИ ===");

        // Самые молодые сотрудники
        System.out.println("\nСамые молодые сотрудники (топ-5):");
        analyzer.getPeopleSortedByAgeAsc().stream()
                .limit(5)
                .forEach(person -> System.out.printf("  %s: %d лет (зарплата: %.2f)%n",
                        person.getName(), person.getAge(), person.getSalary()));

        // Информация по подразделениям
        System.out.println("\nДетальная информация по подразделениям:");
        loader.getDepartmentCache().values().forEach(department -> {
            List<Person> deptPeople = analyzer.getPeopleByDepartment(department);
            double maxSalary = analyzer.getMaxSalaryByDepartment().get(department);
            double minSalary = analyzer.getMinSalaryByDepartment().get(department);
            double avgSalary = analyzer.getAverageSalaryByDepartment().get(department);
            double avgAge = analyzer.getAverageAgeByDepartment().get(department);

            System.out.printf("%nПодразделение: %s%n", department.getName());
            System.out.printf("  Количество сотрудников: %d%n", deptPeople.size());
            System.out.printf("  Макс. зарплата: %.2f%n", maxSalary);
            System.out.printf("  Мин. зарплата: %.2f%n", minSalary);
            System.out.printf("  Сред. зарплата: %.2f%n", avgSalary);
            System.out.printf("  Сред. возраст: %.1f лет%n", avgAge);
        });

        // Общая статистика по зарплатам
        System.out.println("\nОбщая статистика по зарплатам:");
        double totalSalary = analyzer.getPeopleSortedBySalaryDesc().stream()
                .mapToDouble(Person::getSalary)
                .sum();
        double avgSalary = totalSalary / analyzer.getTotalPeopleCount();

        System.out.printf("Общий фонд зарплат: %.2f%n", totalSalary);
        System.out.printf("Средняя зарплата: %.2f%n", avgSalary);

        // Люди с высокой зарплатой
        double highSalaryThreshold = 8000;
        List<Person> highEarners = analyzer.getPeopleWithSalaryAbove(highSalaryThreshold);
        System.out.printf("\nЛюди с зарплатой выше %.2f: %d человек%n",
                highSalaryThreshold, highEarners.size());
    }
}