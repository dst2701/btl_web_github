package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.dto.SignupForm;
import com.btlwebnhom12.btl_web.entity.User;
import com.btlwebnhom12.btl_web.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/signup")
public class SignupController {

    private final UserRepository userRepository;

    public SignupController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("form")
    public SignupForm form() {
        return new SignupForm();
    }

    @GetMapping
    public String page(Model model) {
        // Ensure model has the form attribute for Thymeleaf
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new SignupForm());
        }
        return "auth/signup";
    }

    @PostMapping
    public String submit(@Valid @ModelAttribute("form") SignupForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (userRepository.findByUsername(form.getUsername()).isPresent()) {
            bindingResult.rejectValue("username", "duplicate", "Username already exists");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "auth/signup";
        }

        User u = new User();
        u.setUsername(form.getUsername());
        u.setPassword(form.getPassword()); // NoOp encoder currently
        u.setFullName(form.getFullName());
        u.setPhone(form.getPhone());
        u.setRole(User.Role.customer);

        userRepository.save(u);

        redirectAttributes.addFlashAttribute("successMessage", "Account created. Please login.");
        return "redirect:/login";
    }
}
