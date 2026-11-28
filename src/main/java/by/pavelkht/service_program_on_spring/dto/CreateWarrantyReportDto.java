package by.pavelkht.service_program_on_spring.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 DTO приходит с фронта для формирования акта по гарантии.
 Включает в себя Период и список гарантийных заказов за этот период
 */

public record CreateWarrantyReportDto(
        @NotNull
        LocalDate dateFrom,

        @NotNull
        LocalDate dateTo,

        @NotEmpty
        List<Long> orderIds
) {}
