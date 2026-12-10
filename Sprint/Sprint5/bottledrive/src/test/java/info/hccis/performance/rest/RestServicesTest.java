package info.hccis.performance.rest;

import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.repositories.BottleDonationRepository;
import java.util.Optional;
import javax.validation.Validator;
import javax.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RestServicesTest {

    private final BottleDonationRepository donationRepository =
            mock(BottleDonationRepository.class);

    private final BottleDonationService donationService =
            new BottleDonationService(donationRepository, mock(Validator.class));

    @Test
    void getExistingDonationReturns200AndDonation() {
        BottleDonation donation = new BottleDonation();
        when(donationRepository.findById(10)).thenReturn(Optional.of(donation));

        Response response = donationService.getById(10);

        assertEquals(200, response.getStatus());
        assertSame(donation, response.getEntity());
    }

    @Test
    void deleteExistingDonationReturns204AndDeletesIt() {
        BottleDonation donation = new BottleDonation();
        when(donationRepository.findById(10)).thenReturn(Optional.of(donation));

        Response response = donationService.deleteById(10);

        assertEquals(204, response.getStatus());
        verify(donationRepository).delete(donation);
    }
}
