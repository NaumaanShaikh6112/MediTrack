package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.BillSummary;

/**
 * Contract for billable entities that calculate charges and generate summaries.
 */
public interface Payable {

    BillSummary generateBill();

    default double calculateTax(double baseAmount) {
        return Math.round(baseAmount * Constants.TAX_RATE * 100.0) / 100.0;
    }

    default String formatCurrency(double amount) {
        return String.format("Rs. %.2f", amount);
    }
}
