package info.hccis.performance.bo;

import info.hccis.performance.entity.BottleDonation;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/** Business rules shared by the donation form, REST API, and GraphQL API. */
public final class BottleDonationRules {

    private BottleDonationRules() {
    }

    /**
     * Checks the date of a donation that has already passed required-field validation.
     *
     * @param donationDate the submitted ISO date
     * @param today the current date at the fundraiser
     * @return a validation message, or empty when the date is acceptable
     */
    public static Optional<String> dateError(String donationDate, LocalDate today) {
        try {
            LocalDate date = LocalDate.parse(donationDate);
            if (date.isAfter(today)) {
                return Optional.of("Donation date cannot be in the future.");
            }
            return Optional.empty();
        } catch (DateTimeParseException ex) {
            return Optional.of("Enter a valid donation date in YYYY-MM-DD format.");
        }
    }

    /**
     * Calculates each refund to the nearest cent and stores their sum.
     *
     * @param donation the donation with validated counts and rates
     */
    public static void calculateRefunds(BottleDonation donation) {
        BigDecimal smallRefund = refund(donation.getSmallContainerCount(),
                donation.getSmallContainerRate());
        BigDecimal largeRefund = refund(donation.getLargeContainerCount(),
                donation.getLargeContainerRate());
        donation.setSmallRefund(smallRefund);
        donation.setLargeRefund(largeRefund);
        donation.setTotalRefund(smallRefund.add(largeRefund));
    }

    private static BigDecimal refund(int count, BigDecimal rate) {
        return rate.multiply(BigDecimal.valueOf(count)).setScale(2, RoundingMode.HALF_UP);
    }
}
