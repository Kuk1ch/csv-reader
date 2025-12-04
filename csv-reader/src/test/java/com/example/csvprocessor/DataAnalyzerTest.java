package com.example.csvprocessor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit тесты для класса DataAnalyzer
 */
class DataAnalyzerTest {

    private List<Person> testPeople;
    private DataAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        Department itDept = new Department(1, "IT отдел");
        Department hrDept = new Department(2, "Отдел кадров");

        testPeople = Arrays.asList(
                new Person(1, "Иван Иванов", "Мужской", itDept, 85000.50,
                        LocalDate.of(1985, 5, 15)),
                new Person(2, "Мария Петрова", "Женский", hrDept, 75000.00,
                        LocalDate.of(1990, 11, 22)),
                new Person(3, "Алексей Сидоров", "Мужской", itDept, 92000.75,
                        LocalDate.of(1982, 3, 3)),
                new Person(4, "Елена Козлова", "Женский", hrDept, 65000.25,
                        LocalDate.of(1993, 7, 18))
        );

        analyzer = new DataAnalyzer(testPeople);
    }

    @Test
    void testGetTotalPeopleCount() {
        assertEquals(4, analyzer.getTotalPeopleCount());
    }

    @Test
    void testGetPeopleCountByDepartment() {
        Map<Department, Long> countByDept = analyzer.getPeopleCountByDepartment();

        assertEquals(2, countByDept.size());
        assertEquals(2, countByDept.get(new Department(1, "IT отдел")));
        assertEquals(2, countByDept.get(new Department(2, "Отдел кадров")));
    }

    @Test
    void testGetAverageSalaryByDepartment() {
        Map<Department, Double> avgSalaryByDept = analyzer.getAverageSalaryByDepartment();

        Department itDept = new Department(1, "IT отдел");
        Department hrDept = new Department(2, "Отдел кадров");

        assertEquals(88500.625, avgSalaryByDept.get(itDept), 0.001);
        assertEquals(70000.125, avgSalaryByDept.get(hrDept), 0.001);
    }

    @Test
    void testGetGenderDistribution() {
        Map<String, Long> genderDist = analyzer.getGenderDistribution();

        assertEquals(2, genderDist.size());
        assertEquals(2, genderDist.get("Мужской"));
        assertEquals(2, genderDist.get("Женский"));
    }

    @Test
    void testGetPeopleWithSalaryAbove() {
        List<Person> highEarners = analyzer.getPeopleWithSalaryAbove(80000);

        assertEquals(2, highEarners.size());
        assertTrue(highEarners.stream().allMatch(person -> person.getSalary() > 80000));
    }

    @Test
    void testGetPeopleByDepartment() {
        Department itDept = new Department(1, "IT отдел");
        List<Person> itPeople = analyzer.getPeopleByDepartment(itDept);

        assertEquals(2, itPeople.size());
        assertTrue(itPeople.stream().allMatch(person ->
                person.getDepartment().getName().equals("IT отдел")));
    }

    @Test
    void testGetPeopleSortedBySalaryDesc() {
        List<Person> sorted = analyzer.getPeopleSortedBySalaryDesc();

        assertEquals(4, sorted.size());
        assertTrue(sorted.get(0).getSalary() >= sorted.get(1).getSalary());
        assertTrue(sorted.get(1).getSalary() >= sorted.get(2).getSalary());
        assertTrue(sorted.get(2).getSalary() >= sorted.get(3).getSalary());
    }

    @Test
    void testGetAge() {
        Person person = testPeople.get(0);
        int expectedAge = LocalDate.now().getYear() - 1985;

        assertEquals(expectedAge, person.getAge());
    }
}