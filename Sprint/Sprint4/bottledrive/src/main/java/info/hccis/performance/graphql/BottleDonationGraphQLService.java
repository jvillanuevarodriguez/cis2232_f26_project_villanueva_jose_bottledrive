package info.hccis.performance.graphql;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.repositories.BottleDonationRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import org.springframework.stereotype.Component;

@Component
public class BottleDonationGraphQLService
        implements GraphQLQueryResolver, GraphQLMutationResolver {

    private final BottleDonationRepository repository;
    private final Validator validator;

    public BottleDonationGraphQLService(
            BottleDonationRepository repository,
            Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    public List<BottleDonation> bottleDonations() {
        return repository.findAll();
    }

    public BottleDonation bottleDonation(int id) {
        return repository.findById(id).orElse(null);
    }


    public BottleDonation addBottleDonation(
            String depositorName,
            String donationDate,
            int smallContainerCount,
            int largeContainerCount,
            Double smallContainerRate,
            Double largeContainerRate,
            String notes) {


        BottleDonation donation = new BottleDonation();
        donation.setDepositorName(depositorName);
        donation.setDonationDate(donationDate);
        donation.setSmallContainerCount(smallContainerCount);
        donation.setLargeContainerCount(largeContainerCount);
        donation.setSmallContainerRate(BigDecimal.valueOf(smallContainerRate));
        donation.setLargeContainerRate(BigDecimal.valueOf(largeContainerRate));
        donation.setNotes(notes);

        Set<ConstraintViolation<BottleDonation>> violations =
                validator.validate(donation);

        if (!violations.isEmpty()) {
            StringBuilder errors = new StringBuilder();
            for (ConstraintViolation<BottleDonation> violation : violations) {
                errors.append(violation.getMessage()).append(" ");
            }
            throw new IllegalArgumentException(errors.toString().trim());
        }

        BigDecimal smallRefund = donation.getSmallContainerRate()
                .multiply(BigDecimal.valueOf(smallContainerCount))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal largeRefund = donation.getLargeContainerRate()
                .multiply(BigDecimal.valueOf(largeContainerCount))
                .setScale(2, RoundingMode.HALF_UP);

        donation.setSmallRefund(smallRefund);
        donation.setLargeRefund(largeRefund);
        donation.setTotalRefund(
                smallRefund.add(largeRefund).setScale(2, RoundingMode.HALF_UP));

        return repository.save(donation);
    }
}