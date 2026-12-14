package ru.ifmo.se.parser;

import org.springframework.stereotype.Component;
import ru.ifmo.se.dto.request.FlatImportData;
import ru.ifmo.se.exception.ImportValidationException;
import ru.ifmo.se.model.Furnish;
import ru.ifmo.se.model.Transport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class FlatTxtParser {
    public List<FlatImportData> parse(InputStream inputStream) {
        List<FlatImportData> flats = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                try {
                    FlatImportData flat = parseLine(line, lineNumber);
                    flats.add(flat);
                } catch (Exception e) {
                    throw new ImportValidationException(
                            "Ошибка в строке " + lineNumber + ": " + e.getMessage(), e
                    );
                }
            }

        } catch (IOException e) {
            throw new ImportValidationException("Ошибка чтения файла: " + e.getMessage(), e);
        }

        if (flats.isEmpty()) {
            throw new ImportValidationException("Файл не содержит данных для импорта");
        }

        return flats;
    }

    private FlatImportData parseLine(String line, int lineNumber) {
        String[] parts = line.split(";");

        if (parts.length < 11) {
            throw new IllegalArgumentException(
                    "Недостаточно полей (ожидается минимум 11, получено " + parts.length + ")"
            );
        }

        String name = parseString(parts[0], "name", true);
        long area = parseLong(parts[1], "area", true);
        Integer price = parseInteger(parts[2], "price", true);
        Boolean balcony = parseBoolean(parts[3], "balcony", true);
        long timeToMetroOnFoot = parseLong(parts[4], "timeToMetroOnFoot", true);
        Integer numberOfRooms = parseInteger(parts[5], "numberOfRooms", false);
        Long floor = parseLong(parts[6], "floor", false);
        Furnish furnish = parseEnum(parts[7], "furnish", false, Furnish.class);
        Transport transport = parseEnum(parts[8], "transport", false, Transport.class);
        Float coordinatesX = parseFloat(parts[9], "coordinates.x", true);
        Float coordinatesY = parseFloat(parts[10], "coordinates.y", true);

        String houseName = parts.length > 11 ? parseString(parts[11], "house.name", false) : null;
        Long houseYear = parts.length > 12 ? parseLong(parts[12], "house.year", false) : null;
        Long houseFlatsOnFloor = parts.length > 13 ? parseLong(parts[13], "house.numberOfFlatsOnFloor", false) : null;

        validateConstraints(name, area, price, balcony, timeToMetroOnFoot,
                numberOfRooms, floor, coordinatesX, coordinatesY,
                houseName, houseYear, houseFlatsOnFloor);

        return new FlatImportData(
                name, area, price, balcony, timeToMetroOnFoot, numberOfRooms, floor,
                furnish, transport, coordinatesX, coordinatesY,
                houseName, houseYear, houseFlatsOnFloor
        );
    }

    private void validateConstraints(
            String name, long area, Integer price, Boolean balcony, long timeToMetroOnFoot,
            Integer numberOfRooms, Long floor, Float coordinatesX, Float coordinatesY,
            String houseName, Long houseYear, Long houseFlatsOnFloor) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Поле name не может быть пустым");
        }

        if (area <= 0) {
            throw new IllegalArgumentException("Поле area должно быть больше 0");
        }

        if (price == null || price <= 0) {
            throw new IllegalArgumentException("Поле price должно быть больше 0");
        }

        if (balcony == null) {
            throw new IllegalArgumentException("Поле balcony не может быть null");
        }

        if (timeToMetroOnFoot <= 0) {
            throw new IllegalArgumentException("Поле timeToMetroOnFoot должно быть больше 0");
        }

        if (numberOfRooms != null && numberOfRooms <= 0) {
            throw new IllegalArgumentException("Поле numberOfRooms должно быть больше 0");
        }

        if (floor != null && floor <= 0) {
            throw new IllegalArgumentException("Поле floor должно быть больше 0");
        }

        if (coordinatesX == null) {
            throw new IllegalArgumentException("Поле coordinates.x не может быть null");
        }

        if (coordinatesY == null || coordinatesY <= -504) {
            throw new IllegalArgumentException("Поле coordinates.y должно быть больше -504");
        }

        if (houseName != null && houseName.isBlank()) {
            throw new IllegalArgumentException("Поле house.name не может быть пустым");
        }

        if (houseYear != null && (houseYear <= 0 || houseYear > 256)) {
            throw new IllegalArgumentException("Поле house.year должно быть больше 0 и не больше 256");
        }

        if (houseFlatsOnFloor != null && houseFlatsOnFloor <= 0) {
            throw new IllegalArgumentException("Поле house.numberOfFlatsOnFloor должно быть больше 0");
        }
    }

    private String parseString(String value, String fieldName, boolean required) {
        value = value.trim();
        if (required && value.isEmpty()) {
            throw new IllegalArgumentException("Поле " + fieldName + " обязательно");
        }
        return value.isEmpty() ? null : value;
    }

    private Long parseLong(String value, String fieldName, boolean required) {
        value = value.trim();
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Поле " + fieldName + " обязательно");
            }
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть целым числом");
        }
    }

    private Integer parseInteger(String value, String fieldName, boolean required) {
        value = value.trim();
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Поле " + fieldName + " обязательно");
            }
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть целым числом");
        }
    }

    private Float parseFloat(String value, String fieldName, boolean required) {
        value = value.trim();
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Поле " + fieldName + " обязательно");
            }
            return null;
        }
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле " + fieldName + " должно быть числом");
        }
    }

    private Boolean parseBoolean(String value, String fieldName, boolean required) {
        value = value.trim();
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Поле " + fieldName + " обязательно");
            }
            return null;
        }
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException("Поле " + fieldName + " должно быть true или false");
    }

    private <T extends Enum<T>> T parseEnum(String value, String fieldName, boolean required, Class<T> enumClass) {
        value = value.trim();
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Поле " + fieldName + " обязательно");
            }
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Поле " + fieldName + " должно быть одним из: " + java.util.Arrays.toString(enumClass.getEnumConstants())
            );
        }
    }
}