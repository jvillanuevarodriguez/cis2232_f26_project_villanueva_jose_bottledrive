package info.hccis.performance.rest;

import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.jpa.entity.TicketOrder;
import info.hccis.performance.repositories.BottleDonationRepository;
import info.hccis.performance.repositories.TicketOrderRepository;
import java.util.ArrayList;
import java.util.Optional;
import javax.validation.Validator;
import javax.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

class RestServicesTest {

    private final BottleDonationRepository donationRepository =
            mock(BottleDonationRepository.class);
    private final TicketOrderRepository ticketRepository =
            mock(TicketOrderRepository.class);

    private final BottleDonationService donationService =
            new BottleDonationService(donationRepository, mock(Validator.class));
    private final TicketOrderService ticketService =
            new TicketOrderService(ticketRepository);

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

    @Test
    void getAllTicketOrdersReturnsStoredOrder() {
        TicketOrder order = mock(TicketOrder.class);
        ArrayList<TicketOrder> orders = new ArrayList<>();
        orders.add(order);
        when(ticketRepository.findAll()).thenReturn(orders);

        assertEquals(orders, ticketService.getAll());
    }

    @Test
    void getMissingTicketOrderReturns204() throws Exception {
        when(ticketRepository.findById(999)).thenReturn(Optional.empty());

        Response response = ticketService.getTicketOrderById(999);

        assertEquals(204, response.getStatus());
    }

    @Test
    void createValidDonationReturns201AndCalculatedRefund() {
        when(donationRepository.save(any(BottleDonation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Response response = donationService.create(
                donationJson(LocalDate.now().minusDays(1)));

        assertEquals(201, response.getStatus());
        BottleDonation savedDonation = (BottleDonation) response.getEntity();
        assertEquals(new BigDecimal("2.50"), savedDonation.getTotalRefund());
        verify(donationRepository).save(savedDonation);
    }

    @Test
    void createFutureDonationReturns400AndDoesNotSave() {
        Response response = donationService.create(
                donationJson(LocalDate.now().plusDays(1)));

        assertEquals(400, response.getStatus());
        assertEquals(
                Collections.singletonMap("message", "Donation date cannot be in the future."),
                response.getEntity());
        verify(donationRepository, never()).save(any(BottleDonation.class));
    }

    private String donationJson(LocalDate date) {
        return "{"
                + "\"depositorName\":\"REST Test\","
                + "\"donationDate\":\"" + date + "\","
                + "\"smallContainerCount\":15,"
                + "\"largeContainerCount\":4,"
                + "\"smallContainerRate\":0.10,"
                + "\"largeContainerRate\":0.25"
                + "}";
    }
}