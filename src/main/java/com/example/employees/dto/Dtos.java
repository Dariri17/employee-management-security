package com.example.employees.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

/** Усі DTO зібрані в одному класі у вигляді record. */
public final class Dtos {

    private Dtos() {}

    public record EmployeeRequest(
            @NotBlank(message = "Ім'я обов'язкове") String firstName,
            @NotBlank(message = "Прізвище обов'язкове") String lastName,
            @NotBlank(message = "Email обов'язковий")
            @Email(message = "Некоректний email") String email,
            String position,
            @NotNull(message = "Зарплата обов'язкова")
            @Positive(message = "Зарплата має бути додатною") BigDecimal salary,
            @NotNull(message = "Потрібно вказати departmentId") Long departmentId) {
    }

    public record EmployeeResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            String position,
            BigDecimal salary,
            Long departmentId,
            String departmentName,
            Set<String> projects) {
    }

    public record DepartmentRequest(
            @NotBlank(message = "Назва відділу обов'язкова") String name) {
    }

    public record DepartmentResponse(Long id, String name) {
    }

    public record ProjectRequest(
            @NotBlank(message = "Назва проєкту обов'язкова") String name,
            String description) {
    }

    public record ProjectResponse(Long id, String name, String description) {
    }
}
