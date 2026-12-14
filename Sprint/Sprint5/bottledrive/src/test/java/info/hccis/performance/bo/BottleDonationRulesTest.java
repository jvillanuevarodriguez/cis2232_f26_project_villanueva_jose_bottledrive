package info.hccis.performance.bo;

import info.hccis.performance.entity.BottleDonation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BottleDonationRulesTest {

    @Test
    void calculatesRefundForSmallAndLargeContainers() {
        BottleDonation donation = new BottleDonation();
        donation.setSmallContainerCount(15);
        donation.setLargeContainerCount(4);
        donation.setSmallContainerRate(new BigDecimal("0.10"));
        donation.setLargeContainerRate(new BigDecimal("0.25"));

        BottleDonationRules.calculateRefunds(donation);

        assertEquals(new BigDecimal("1.50"), donation.getSmallRefund());
        assertEquals(new BigDecimal("1.00"), donation.getLargeRefund());
        assertEquals(new BigDecimal("2.50"), donation.getTotalRefund());
    }

    @Test
    void roundsEachSubtotalBeforeAddingTheTotal() {
        BottleDonation donation = new BottleDonation();
        donation.setSmallContainerCount(1);
        donation.setLargeContainerCount(1);
        donation.setSmallContainerRate(new BigDecimal("0.105"));
        donation.setLargeContainerRate(new BigDecimal("0.255"));

        BottleDonationRules.calculateRefunds(donation);

        assertEquals(new BigDecimal("0.11"), donation.getSmallRefund());
        assertEquals(new BigDecimal("0.26"), donation.getLargeRefund());
        assertEquals(new BigDecimal("0.37"), donation.getTotalRefund());
    }
}