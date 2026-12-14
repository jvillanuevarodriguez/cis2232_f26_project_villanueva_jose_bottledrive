package info.hccis.performance.repositories;

import info.hccis.performance.entity.BottleDonation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BottleDonationRepository
        extends JpaRepository<BottleDonation, Integer> {

    /**
     * Finds donations whose depositor name contains the search text.
     *
     * @param depositorName the search text
     * @return matching donations
     */
    List<BottleDonation> findByDepositorNameContainingIgnoreCase(String depositorName);
}