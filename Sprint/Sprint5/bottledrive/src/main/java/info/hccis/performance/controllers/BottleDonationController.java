package info.hccis.performance.controllers;

import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.bo.BottleDonationRules;
import info.hccis.performance.repositories.BottleDonationRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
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


@Controller
@RequestMapping("/bottledonation")
public class BottleDonationController {

    private final BottleDonationRepository repository;

    public BottleDonationController(BottleDonationRepository repository) {
        this.repository = repository;
    }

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

    @GetMapping("/add")
    public String add(Model model) {
        BottleDonation donation = new BottleDonation();
        donation.setSmallContainerRate(new BigDecimal("0.10"));
        donation.setLargeContainerRate(new BigDecimal("0.25"));

        model.addAttribute("bottleDonation", donation);
        return "bottledonation/add";
    }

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

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Optional<BottleDonation> donation = repository.findById(id);

        if (donation.isPresent()) {
            model.addAttribute("bottleDonation", donation.get());
            return "bottledonation/add";
        }

        return "redirect:/bottledonation";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        repository.deleteById(id);
        return "redirect:/bottledonation";
    }
}