package ba.unze.kosnica.controller;

import ba.unze.kosnica.config.StripeConfig;
import ba.unze.kosnica.model.User;
import ba.unze.kosnica.repository.UserRepository;
import ba.unze.kosnica.service.BillingService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stripe")
public class StripeWebhookController {

    private final StripeConfig stripeConfig;
    private final UserRepository userRepository;
    private final BillingService billingService;

    public StripeWebhookController(StripeConfig stripeConfig,
                                   UserRepository userRepository,
                                   BillingService billingService) {
        this.stripeConfig = stripeConfig;
        this.userRepository = userRepository;
        this.billingService = billingService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload,
                                                @RequestHeader(value = "Stripe-Signature", required = false) String sigHeader) {
        if (sigHeader == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Nedostaje Stripe-Signature zaglavlje");
        }

        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeConfig.getWebhookSecret());
        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Neispravan potpis webhooka");
        }

        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject = dataObjectDeserializer.getObject().orElse(null);

        switch (event.getType()) {
            case "customer.subscription.created":
            case "customer.subscription.updated":
            case "customer.subscription.deleted":
                if (stripeObject instanceof com.stripe.model.Subscription stripeSub) {
                    handleSubscriptionChange(stripeSub);
                }
                break;
            default:
                break;
        }

        return ResponseEntity.ok("Primljeno");
    }

    private void handleSubscriptionChange(com.stripe.model.Subscription stripeSub) {
        User user = userRepository.findByStripeCustomerId(stripeSub.getCustomer()).orElse(null);
        if (user == null) {
            return;
        }
        billingService.saveFromStripe(user, stripeSub);
    }
}