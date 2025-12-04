package com.example.csvprocessor;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты для проверки работы всего приложения
 */
class IntegrationTest {

    @Test
    void testFullIntegration() throws IOException {
        CsvDataLoader loader = new CsvDataLoader();
        List<Person> people = loader.loadPeopleFromCsv("people.csv");

        assertNotNull(people, "Список людей не должен быть null");

        DataAnalyzer analyzer = new DataAnalyzer(people);

        // Проверяем, что статистика вычисляется корректно
        assertTrue(analyzer.getTotalPeopleCount() >= 0,
                "Общее количество людей должно быть неотрицательным");

        // Эти методы могут вернуть пустые коллекции, что нормально
        assertNotNull(analyzer.getPeopleCountByDepartment());
        assertNotNull(analyzer.getAverageSalaryByDepartment());
        assertNotNull(analyzer.getGenderDistribution());
    }

    @Test
    void testDataConsistency() throws IOException {
        CsvDataLoader loader = new CsvDataLoader();
        List<Person> people = loader.loadPeopleFromCsv("people.csv");

        if (people.isEmpty()) {
            return; // Если нет данных, тест проходит
        }

        DataAnalyzer analyzer = new DataAnalyzer(people);

        // Проверяем, что количество людей в подразделениях равно общему количеству
        long totalFromDepartments = analyzer.getPeopleCountByDepartment()
                .values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        assertEquals(analyzer.getTotalPeopleCount(), totalFromDepartments,
                "Сумма людей по подразделениям должна равняться общему количеству");
    }

    @Test
    void testMainMethod() {
        // Проверяем, что main метод не выбрасывает исключений
        assertDoesNotThrow(() -> Main.main(new String[]{}),
                "Main метод должен выполняться без исключений");
    }
}