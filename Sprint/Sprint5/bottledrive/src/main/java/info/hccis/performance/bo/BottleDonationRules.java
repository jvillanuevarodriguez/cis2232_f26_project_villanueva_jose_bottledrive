package info.hccis.performance.bo;

import info.hccis.performance.entity.BottleDonation;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public final class BottleDonationRules {

    private BottleDonationRules() {
    }

    public static Optional<String> dateError(String donationDate, LocalDate today) {
        try {
            if (LocalDate.parse(donationDate).isAfter(today)) {
                return Optional.of("Donation date cannot be in the future.");
            }
            return Optional.empty();
        } catch (DateTimeParseException ex) {
            return Optional.of("Enter a valid donation date.");
        }
    }

    public static void calculateRefunds(BottleDonation donation) {
        BigDecimal smallRefund = donation.getSmallContainerRate()
                .multiply(BigDecimal.valueOf(donation.getSmallContainerCount()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal largeRefund = donation.getLargeContainerRate()
                .multiply(BigDecimal.valueOf(donation.getLargeContainerCount()))
                .setScale(2, RoundingMode.HALF_UP);

        donation.setSmallRefund(smallRefund);
        donation.setLargeRefund(largeRefund);
        donation.setTotalRefund(smallRefund.add(largeRefund));
    }
}