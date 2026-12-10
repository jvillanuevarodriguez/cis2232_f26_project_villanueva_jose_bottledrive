package info.hccis.performance.controllers;

import info.hccis.performance.bo.BottleDonationRules;
import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.repositories.BottleDonationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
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

/** Handles the bottle donation list, search, and maintenance screens. */
@Controller
@RequestMapping("/bottledonation")
public class BottleDonationController {

    private static final String FORM_VIEW = "bottledonation/add";
    private static final String LIST_REDIRECT = "redirect:/bottledonation";

    private final BottleDonationRepository repository;

    /** @param repository the repository that stores bottle donations */
    public BottleDonationController(BottleDonationRepository repository) {
        this.repository = repository;
    }

    /**
     * Lists donations, optionally filtered by part of the depositor's name.
     *
     * @param depositorName optional search text
     * @param model the view model
     * @return the donation list view
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String depositorName, Model model) {
        String search = depositorName.trim();
        model.addAttribute("depositorName", search);
        model.addAttribute("bottleDonations", search.isEmpty()
                ? repository.findAll()
                : repository.findByDepositorNameContainingIgnoreCase(search));
        return "bottledonation/list";
    }

    /**
     * Opens the form with default rates.
     *
     * @param model the view model
     * @return the donation form
     */
    @GetMapping("/add")
    public String add(Model model) {
        BottleDonation donation = new BottleDonation();
        donation.setSmallContainerRate(new BigDecimal("0.10"));
        donation.setLargeContainerRate(new BigDecimal("0.25"));
        model.addAttribute("bottleDonation", donation);
        return FORM_VIEW;
    }

    /**
     * Validates the donation, calculates its refund, and saves it.
     *
     * @param donation the submitted donation
     * @param bindingResult field and business validation errors
     * @return the form on error or a redirect after saving
     */
    @PostMapping("/submit")
    public String submit(@Valid @ModelAttribute("bottleDonation") BottleDonation donation,
            BindingResult bindingResult) {
        if (!bindingResult.hasFieldErrors("donationDate")) {
            BottleDonationRules.dateError(donation.getDonationDate(), LocalDate.now())
                    .ifPresent(message -> bindingResult.rejectValue(
                            "donationDate", "donationDate.invalid", message));
        }
        if (bindingResult.hasErrors()) {
            return FORM_VIEW;
        }

        BottleDonationRules.calculateRefunds(donation);
        repository.save(donation);
        return LIST_REDIRECT;
    }

    /**
     * Loads a donation for editing.
     *
     * @param id the donation ID
     * @param model the view model
     * @return the donation form or a redirect if the record is missing
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Optional<BottleDonation> donation = repository.findById(id);
        if (donation.isPresent()) {
            model.addAttribute("bottleDonation", donation.get());
            return FORM_VIEW;
        }
        return LIST_REDIRECT;
    }

    /**
     * Removes a donation selected from the list.
     *
     * @param id the donation ID
     * @return a redirect to the list
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        repository.findById(id).ifPresent(repository::delete);
        return LIST_REDIRECT;
    }
}
