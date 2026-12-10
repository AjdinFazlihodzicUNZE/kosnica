package ba.unze.kosnica.controller;

import ba.unze.kosnica.model.User;
import ba.unze.kosnica.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String profilePage(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/name")
    public String updateName(@RequestParam String fullName,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(principal.getName());
        try {
            userService.updateFullName(user, fullName);
            redirectAttributes.addFlashAttribute("message", "Ime i prezime su uspješno ažurirani.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(principal.getName());
        try {
            userService.changePassword(user, currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("message", "Lozinka je uspješno promijenjena.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}