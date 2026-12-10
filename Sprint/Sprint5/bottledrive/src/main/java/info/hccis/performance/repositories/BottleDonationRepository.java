package info.hccis.performance.repositories;

import info.hccis.performance.entity.BottleDonation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Provides persistence and depositor-name search for bottle donations. */
public interface BottleDonationRepository
        extends JpaRepository<BottleDonation, Integer> {

    /**
     * Finds donations whose depositor name contains the given text, ignoring case.
     *
     * @param depositorName part of the depositor name
     * @return matching donations
     */
    List<BottleDonation> findByDepositorNameContainingIgnoreCase(String depositorName);
}
