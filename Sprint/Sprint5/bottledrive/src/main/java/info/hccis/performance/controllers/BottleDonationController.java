package info.hccis.performance.controllers;

import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.bo.BottleDonationRules;
import info.hccis.performance.repositories.BottleDonationRepository;
import java.math.BigDecimal;
import java.util.Optional;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;


/**
 * Handles the donation list, search and forms for adding and editing bottle donations.
 */
@Controller
@RequestMapping("/bottledonation")
public class BottleDonationController {

    private final BottleDonationRepository repository;

    /**
     * Creates the controller with the repository used to manage donations.
     *
     * @param repository the repository for bottle donations
     */
    public BottleDonationController(BottleDonationRepository repository) {
        this.repository = repository;
    }

    /**
     * Lists all donations or filters them by part of the depositor's name, ignoring case.
     *
     * @param depositorName the search text, or a blank string to show all donations
     * @param model holds the search text and matching donations
     * @return the donation list view
     */
    @GetMapping
    public String list(
            @RequestParam(name = "depositorName", defaultValue = "") String depositorName,
            Model model) {
        String search = depositorName.trim();

        model.addAttribute("bottleDonation", new BottleDonation());
        model.addAttribute("depositorName", search);
        model.addAttribute("bottleDonations", search.isEmpty()
                ? repository.findAll()
                : repository.findByDepositorNameContainingIgnoreCase(search));

        return "bottledonation/list";
    }

    /**
     * Opens a new donation form with the default rates for both container sizes.
     *
     * @param model holds the new donation
     * @return the donation form view
     */
    @GetMapping("/add")
    public String add(Model model) {
        BottleDonation donation = new BottleDonation();
        donation.setSmallContainerRate(new BigDecimal("0.10"));
        donation.setLargeContainerRate(new BigDecimal("0.25"));

        model.addAttribute("bottleDonation", donation);
        return "bottledonation/add";
    }

    /**
     * Validates a new or edited donation and rejects future dates.
     * For valid entries, calculates the refunds before saving the donation.
     *
     * @param donation the submitted donation
     * @param bindingResult holds field errors and validation messages
     * @return the form if validation fails, otherwise a redirect to the donation list
     */
    @PostMapping("/submit")
    public String submit(
            @Valid @ModelAttribute("bottleDonation") BottleDonation donation,
            BindingResult bindingResult) {

        if (!bindingResult.hasFieldErrors("donationDate")) {
            BottleDonationRules.dateError(donation.getDonationDate(), LocalDate.now())
                    .ifPresent(message -> bindingResult.rejectValue(
                            "donationDate", "donationDate.invalid", message));
        }

        if (bindingResult.hasErrors()) {
            return "bottledonation/add";
        }

        BottleDonationRules.calculateRefunds(donation);
        repository.save(donation);
        return "redirect:/bottledonation";
    }

    /**
     * Loads an existing donation into the same form used to add donations.
     *
     * @param id the ID of the donation to edit
     * @param model holds the donation if found
     * @return the form if found, otherwise a redirect to the donation list
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Optional<BottleDonation> donation = repository.findById(id);

        if (donation.isPresent()) {
            model.addAttribute("bottleDonation", donation.get());
            return "bottledonation/add";
        }

        return "redirect:/bottledonation";
    }

    /**
     * Deletes a donation by ID.
     * If no donation has that ID, nothing is deleted.
     *
     * @param id the ID of the donation to delete
     * @return a redirect to the donation list
     */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        // Ignore ids that no longer exist so a stale link cannot cause an error page.
        if (repository.existsById(id)) {
            repository.deleteById(id);
        }
        return "redirect:/bottledonation";
    }
}