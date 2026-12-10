package info.hccis.performance.controllers;

import info.hccis.performance.dao.BottleDonationDAO;
import info.hccis.performance.entity.ReportDonation;
import info.hccis.performance.util.ReportFileUtility;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Displays and exports bottle donation reports. */
@Controller
@RequestMapping("/report")
public class ReportController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ReportController.class);

    /**
     * Opens the report menu.
     *
     * @return the report list view
     */
    @GetMapping("")
    public String home() {
        return "report/list";
    }

    /**
     * Opens the date-range report form.
     *
     * @param model the view model
     * @return the date report view
     */
    @GetMapping("/donation/date")
    public String reportByDate(Model model) {
        model.addAttribute("reportInput", new ReportDonation());
        return "report/reportDonationDate";
    }

    /**
     * Loads and exports donations for an inclusive date range.
     *
     * @param model the view model
     * @param report the requested date range
     * @return the date report view with results or an error
     */
    @PostMapping("/donation/date/submit")
    public String reportByDateSubmit(
            Model model,
            @ModelAttribute("reportInput") ReportDonation report) {

        try {
            LocalDate start = LocalDate.parse(report.getDateStart());
            LocalDate end = LocalDate.parse(report.getDateEnd());

            if (start.isAfter(end)) {
                model.addAttribute("message",
                        "The start date must be before or equal to the end date.");
                return "report/reportDonationDate";
            }

            BottleDonationDAO dao = new BottleDonationDAO();
            report.setDonations(
                    dao.selectDonations(start.toString(), end.toString()));
            try {
                ReportFileUtility.saveReport("DonationsByDate", report);
            } catch (IOException e) {
                LOGGER.error("Could not save the date report.", e);
                model.addAttribute("fileMessage",
                        "The report loaded, but the text file could not be saved.");
            }
            if (report.getDonations().isEmpty()) {
                model.addAttribute("message", "No donations found.");
            }

        } catch (DateTimeParseException | NullPointerException e) {
            model.addAttribute("message",
                    "Please enter a valid start date and end date.");
        } catch (SQLException e) {
            LOGGER.error("Could not load donations by date.", e);
            model.addAttribute("message",
                    "The report could not be loaded. Please try again.");
        }

        return "report/reportDonationDate";
    }

    /**
     * Opens the depositor report form.
     *
     * @param model the view model
     * @return the depositor report view
     */
    @GetMapping("/donation/depositor")
    public String reportByDepositor(Model model) {
        model.addAttribute("reportInput", new ReportDonation());
        return "report/reportDonationDepositor";
    }

    /**
     * Loads and exports donations for a depositor.
     *
     * @param model the view model
     * @param report the requested depositor
     * @return the depositor report view with results or an error
     */
    @PostMapping("/donation/depositor/submit")
    public String reportByDepositorSubmit(
            Model model,
            @ModelAttribute("reportInput") ReportDonation report) {

        String name = report.getDepositorName();

        if (name == null || name.trim().isEmpty()) {
            model.addAttribute("message", "Please enter a depositor name.");
            return "report/reportDonationDepositor";
        }

        report.setDepositorName(name.trim());

        try {
            BottleDonationDAO dao = new BottleDonationDAO();
            report.setDonations(
                    dao.selectDonations(report.getDepositorName()));
            try {
                ReportFileUtility.saveReport("DonationsByDepositor", report);
            } catch (IOException e) {
                LOGGER.error("Could not save the depositor report.", e);
                model.addAttribute("fileMessage",
                        "The report loaded, but the text file could not be saved.");
            }
            if (report.getDonations().isEmpty()) {
                model.addAttribute("message", "No donations found.");
            }

        } catch (SQLException e) {
            LOGGER.error("Could not load donations by depositor.", e);
            model.addAttribute("message",
                    "The report could not be loaded. Please try again.");
        }

        return "report/reportDonationDepositor";
    }
}
