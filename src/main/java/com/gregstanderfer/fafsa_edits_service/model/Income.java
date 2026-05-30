package com.gregstanderfer.fafsa_edits_service.model;

import java.math.BigDecimal;

/**
 * Income figures. parentIncome is only expected for dependent students.
 * BigDecimal is used because these are monetary amounts.
 */
public record Income(
        BigDecimal studentIncome,
        BigDecimal parentIncome) {
}
