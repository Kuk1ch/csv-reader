package com.example.csvprocessor;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Класс для загрузки данных о людях из CSV файла
 */
public class CsvDataLoader {

    private static final char CSV_SEPARATOR = ';';
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final Map<String, Department> departmentCache = new HashMap<>();
    private int departmentIdCounter = 1;

    /**
     * Загружает данные о людях из CSV файла
     *
     * @param csvFilePath путь к CSV файлу в ресурсах
     * @return список людей, загруженных из файла
     * @throws IOException если произошла ошибка чтения файла
     * @throws IllegalArgumentException если данные в файле некорректны
     */
    public List<Person> loadPeopleFromCsv(String csvFilePath) throws IOException {
        List<Person> people = new ArrayList<>();

        try (InputStream in = getClass().getClassLoader().getResourceAsStream(csvFilePath);
             Reader reader = in == null ? null : new InputStreamReader(in, "UTF-8")) {

            if (reader == null) {
                throw new FileNotFoundException("Файл не найден: " + csvFilePath);
            }

            // Используем правильный конструктор для OpenCSV с сепаратором
            CSVReader csvReader = new CSVReaderBuilder(reader)
                    .withCSVParser(new CSVParserBuilder().withSeparator(CSV_SEPARATOR).build())
                    .build();

            List<String[]> allLines = csvReader.readAll();
            int lineNumber = 0;

            for (String[] nextLine : allLines) {
                lineNumber++;

                // Пропускаем заголовок
                if (lineNumber == 1) {
                    continue;
                }

                try {
                    Person person = parsePerson(nextLine, lineNumber);
                    if (person != null) {
                        people.add(person);
                    }
                } catch (Exception e) {
                    System.err.printf("Ошибка при обработке строки %d: %s%n", lineNumber, e.getMessage());
                    // Продолжаем обработку следующих строк
                }
            }

            csvReader.close();

        } catch (CsvException e) {
            throw new IOException("Ошибка парсинга CSV: " + e.getMessage(), e);
        }

        return people;
    }

    /**
     * Парсит строку CSV в объект Person (адаптировано под ваш формат)
     *
     * @param fields     массив полей из CSV строки
     * @param lineNumber номер строки для сообщений об ошибках
     * @return объект Person или null, если строка некорректна
     */
    private Person parsePerson(String[] fields, int lineNumber) {
        // Отладочная информация
        System.out.printf("Строка %d: количество полей = %d%n", lineNumber, fields.length);
        if (fields.length > 0) {
            System.out.printf("Строка %d: первое поле = '%s'%n", lineNumber, fields[0]);
        }

        if (fields.length < 6) {
            System.err.printf("Строка %d: недостаточно полей (ожидается 6, получено %d)%n",
                    lineNumber, fields.length);
            // Если fields[0] содержит всю строку, попробуем разделить вручную
            if (fields.length == 1 && fields[0].contains(";")) {
                System.out.println("Попытка ручного разделения строки...");
                fields = fields[0].split(";", -1); // -1 чтобы сохранить пустые поля
                System.out.printf("После ручного разделения: %d полей%n", fields.length);
            }
        }

        // Проверяем после возможного ручного разделения
        if (fields.length < 6) {
            System.err.printf("Строка %d: все еще недостаточно полей (%d)%n", lineNumber, fields.length);
            return null;
        }

        try {
            int id = parseId(fields[0], lineNumber);
            String name = parseName(fields[1], lineNumber);
            String gender = parseGender(fields[2], lineNumber);
            LocalDate birthDate = parseBirthDate(fields[3], lineNumber);
            Department department = parseDepartment(fields[4], lineNumber);
            double salary = parseSalary(fields[5], lineNumber);

            if (id == -1 || name == null || gender == null ||
                    department == null || salary == -1 || birthDate == null) {
                return null;
            }

            return new Person(id, name, gender, department, salary, birthDate);

        } catch (Exception e) {
            System.err.printf("Ошибка парсинга строки %d: %s%n", lineNumber, e.getMessage());
            return null;
        }
    }

    private int parseId(String field, int lineNumber) {
        try {
            return Integer.parseInt(field.trim());
        } catch (NumberFormatException e) {
            System.err.printf("Строка %d: некорректный ID '%s'%n", lineNumber, field);
            return -1;
        }
    }

    private String parseName(String field, int lineNumber) {
        String name = field.trim();
        if (name.isEmpty()) {
            System.err.printf("Строка %d: имя не может быть пустым%n", lineNumber);
            return null;
        }
        return name;
    }

    private String parseGender(String field, int lineNumber) {
        String gender = field.trim();
        String genderLower = gender.toLowerCase();

        // Поддержка как русского, так и английского написания
        if (genderLower.equals("male") || genderLower.equals("мужской") || genderLower.equals("м")) {
            return "Male";
        } else if (genderLower.equals("female") || genderLower.equals("женский") || genderLower.equals("ж")) {
            return "Female";
        } else {
            System.err.printf("Строка %d: некорректный пол '%s'%n", lineNumber, field);
            return null;
        }
    }

    private Department parseDepartment(String field, int lineNumber) {
        String departmentName = field.trim();
        if (departmentName.isEmpty()) {
            System.err.printf("Строка %d: название подразделения не может быть пустым%n", lineNumber);
            return null;
        }

        return departmentCache.computeIfAbsent(departmentName,
                name -> new Department(departmentIdCounter++, name));
    }

    private double parseSalary(String field, int lineNumber) {
        try {
            double salary = Double.parseDouble(field.trim());
            if (salary < 0) {
                System.err.printf("Строка %d: зарплата не может быть отрицательной: %.2f%n",
                        lineNumber, salary);
                return -1;
            }
            return salary;
        } catch (NumberFormatException e) {
            System.err.printf("Строка %d: некорректная зарплата '%s'%n", lineNumber, field);
            return -1;
        }
    }

    private LocalDate parseBirthDate(String field, int lineNumber) {
        try {
            return LocalDate.parse(field.trim(), DATE_FORMATTER);
        } catch (Exception e) {
            System.err.printf("Строка %d: некорректная дата рождения '%s'%n", lineNumber, field);
            return null;
        }
    }

    /**
     * @return кэш подразделений, созданных при загрузке
     */
    public Map<String, Department> getDepartmentCache() {
        return Collections.unmodifiableMap(departmentCache);
    }
}