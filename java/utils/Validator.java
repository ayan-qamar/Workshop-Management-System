package utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

// turns form text into clean values or throws AppException with the field name
public final class Validator {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private Validator() {
    }

    public static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new AppException(field + " is required.");
        }
        if (value.trim().length() > 100) {
            throw new AppException(field + " is too long (max 100 characters).");
        }
        return value.trim();
    }

    public static String optional(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    public static String phone(String value) {
        String v = required(value, "Phone").replaceAll("[\\s-]", "");
        if (!v.matches("\\+?\\d{7,15}")) {
            throw new AppException("Phone must be 7 to 15 digits, e.g. 03001234567.");
        }
        return v;
    }

    public static String email(String value) {
        String v = optional(value);
        if (v != null && !v.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new AppException("Email is not valid.");
        }
        return v;
    }

    public static String regNo(String value) {
        String v = required(value, "Reg No").toUpperCase().replaceAll("\\s+", "-");
        if (!v.matches("[A-Z0-9-]{2,15}")) {
            throw new AppException("Reg No can only have letters, digits and dashes.");
        }
        return v;
    }

    public static int number(String value, String field, int min, int max) {
        try {
            int n = Integer.parseInt(required(value, field).replace(",", ""));
            if (n < min || n > max) {
                throw new AppException(field + " must be between " + min + " and " + max + ".");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new AppException(field + " must be a whole number.");
        }
    }

    public static Integer optionalNumber(String value, String field, int min, int max) {
        return optional(value) == null ? null : number(value, field, min, max);
    }

    public static double money(String value, String field) {
        try {
            double d = Double.parseDouble(required(value, field).replace(",", ""));
            if (d < 0 || d > 10_000_000) {
                throw new AppException(field + " must be between 0 and 10,000,000.");
            }
            return d;
        } catch (NumberFormatException e) {
            throw new AppException(field + " must be a number.");
        }
    }

    public static LocalDate date(String value, String field) {
        try {
            return LocalDate.parse(required(value, field), DATE);
        } catch (DateTimeParseException e) {
            throw new AppException(field + " must be a real date in yyyy-MM-dd format.");
        }
    }

    public static LocalDate optionalDate(String value, String field) {
        return optional(value) == null ? null : date(value, field);
    }

    public static String password(String value) {
        if (value == null || value.length() < 6) {
            throw new AppException("Password must be at least 6 characters.");
        }
        return value;
    }
}
