package com.example.employeemanagement.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class UtilityService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final AtomicInteger sequence = new AtomicInteger(1);

    public String generateEmployeeCode() {
        String datePart = LocalDate.now().format(DATE_FORMAT);
        int seq = sequence.getAndIncrement();
        return String.format("EMP-%s-%03d", datePart, seq);
    }

    public String formatFullName(String firstName, String lastName) {
        return String.format("%s %s", firstName.trim(), lastName.trim());
    }

    /**
     * Chuẩn hóa họ tên: nếu có khoảng trắng thì tách họ/tên và format qua {@link #formatFullName}.
     */
    public String normalizeEmployeeName(String rawName) {
        String normalized = rawName.trim().replaceAll("\\s+", " ");
        int spaceIndex = normalized.indexOf(' ');
        if (spaceIndex > 0) {
            return formatFullName(
                    normalized.substring(0, spaceIndex),
                    normalized.substring(spaceIndex + 1));
        }
        return normalized;
    }
}
