package ba.unze.kosnica.controller;

import ba.unze.kosnica.model.Subscription;
import ba.unze.kosnica.model.User;
import ba.unze.kosnica.service.BillingService;
import ba.unze.kosnica.service.StripeService;
import ba.unze.kosnica.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import java.security.Principal;

@Controller
@RequestMapping("/billing")
public class BillingController {

    @Value("${kosnica.base-url}")
    private String baseUrl;

    private final UserService userService;
    private final StripeService stripeService;
    private final BillingService billingService;


    public BillingController(UserService userService, StripeService stripeService, BillingService billingService) {
        this.userService = userService;
        this.stripeService = stripeService;
        this.billingService = billingService;
    }

    @GetMapping
    public String billingPage(@RequestParam(value = "session_id", required = false) String sessionId,
                              Principal principal,
                              Model model) {
        User user = userService.getByEmail(principal.getName());
        Subscription subscription = billingService.getFor(user);

        if (subscription == null && sessionId != null && !sessionId.isBlank()) {
            try {
                com.stripe.model.Subscription stripeSub = stripeService.getSubscriptionFromCheckoutSession(sessionId);
                if (stripeSub != null && !user.getStripeCustomerId().isBlank()
                        && user.getStripeCustomerId().equals(stripeSub.getCustomer())) {
                    subscription = billingService.saveFromStripe(user, stripeSub);
                }
            } catch (IllegalStateException ignored) {
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("subscription", subscription);
        model.addAttribute("hasAccess", billingService.hasActiveAccess(user));
        model.addAttribute("daysLeft", billingService.trialDaysLeft(subscription));
        return "billing";
    }

    @PostMapping("/start-trial")
    public RedirectView startTrial(Principal principal) {
        User user = userService.getByEmail(principal.getName());
        try {
            user = userService.ensureStripeCustomer(user);
            String checkoutUrl = stripeService.createCheckoutSession(user.getStripeCustomerId(), baseUrl);
            return new RedirectView(checkoutUrl);
        } catch (IllegalStateException e) {
            return new RedirectView("/billing?stripeError=true");
        }
    }
}