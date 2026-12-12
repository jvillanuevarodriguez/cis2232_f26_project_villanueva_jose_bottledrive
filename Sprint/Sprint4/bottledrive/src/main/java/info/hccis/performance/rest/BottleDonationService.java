package info.hccis.performance.rest;

import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.repositories.BottleDonationRepository;
import java.util.List;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Optional;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;
import javax.validation.Validator;
import com.google.gson.Gson;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;

@Path("/BottleDonationService/bottleDonations")
public class BottleDonationService {

    private final BottleDonationRepository repository;
    private final Validator validator;

    @Autowired
    public BottleDonationService(BottleDonationRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @DELETE
    @Path("/{id}")
    public Response deleteById(@PathParam("id") int id) {
        Optional<BottleDonation> donation = repository.findById(id);

        if (!donation.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        repository.delete(donation.get());
        return Response.noContent().build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<BottleDonation> getAll() {
        return repository.findAll();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getById(@PathParam("id") int id) {
        Optional<BottleDonation> donation = repository.findById(id);

        if (donation.isPresent()) {
            return Response.ok(donation.get()).build();
        }

        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(String json) {
        BottleDonation donation;

        try {
            donation = new Gson().fromJson(json, BottleDonation.class);
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid JSON request.")
                    .build();
        }

        if (donation == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Donation data is required.")
                    .build();
        }

        Set<ConstraintViolation<BottleDonation>> violations = validator.validate(donation);

        if (!violations.isEmpty()) {
            StringBuilder errors = new StringBuilder();

            for (ConstraintViolation<BottleDonation> violation : violations) {
                errors.append(violation.getMessage()).append(" ");
            }

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(errors.toString().trim())
                    .build();
        }

        donation.setId(0);

        BigDecimal smallRefund = donation.getSmallContainerRate()
                .multiply(BigDecimal.valueOf(donation.getSmallContainerCount()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal largeRefund = donation.getLargeContainerRate()
                .multiply(BigDecimal.valueOf(donation.getLargeContainerCount()))
                .setScale(2, RoundingMode.HALF_UP);

        donation.setSmallRefund(smallRefund);
        donation.setLargeRefund(largeRefund);
        donation.setTotalRefund(smallRefund.add(largeRefund).setScale(2, RoundingMode.HALF_UP));

        BottleDonation savedDonation = repository.save(donation);

        return Response.status(Response.Status.CREATED)
                .entity(savedDonation)
                .build();
    }
    }




