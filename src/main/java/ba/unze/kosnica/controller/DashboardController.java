package ba.unze.kosnica.controller;

import ba.unze.kosnica.model.Subscription;
import ba.unze.kosnica.model.User;
import ba.unze.kosnica.service.BillingService;
import ba.unze.kosnica.service.FileService;
import ba.unze.kosnica.service.UsageService;
import ba.unze.kosnica.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@Controller
public class DashboardController {

    private final UserService userService;
    private final FileService fileService;
    private final BillingService billingService;
    private final UsageService usageService;

    public DashboardController(UserService userService,FileService fileService,
                               BillingService billingService,
                               UsageService usageService)
    {
        this.userService = userService;
        this.fileService = fileService;
        this.billingService = billingService;
        this.usageService = usageService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        Subscription subscription = billingService.getFor(user);

        long totalMb = usageService.totalMegabytes(user);

        model.addAttribute("user", user);
        model.addAttribute("fileCount", fileService.listFor(user).size());
        model.addAttribute("subscription", subscription);
        model.addAttribute("daysLeft", billingService.trialDaysLeft(subscription));
        model.addAttribute("totalMb", totalMb);
        model.addAttribute("estimatedPrice", totalMb * 0.02);
        return "dashboard";
    }
}