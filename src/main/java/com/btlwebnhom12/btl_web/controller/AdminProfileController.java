package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.dto.ProfileUpdateForm;
import com.btlwebnhom12.btl_web.entity.User;
import com.btlwebnhom12.btl_web.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminProfileController {

    private final UserService userService;

    public AdminProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        User currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);

        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setFullName(currentUser != null ? currentUser.getFullName() : "");
        form.setPhone(currentUser != null ? currentUser.getPhone() : "");
        model.addAttribute("form", form);
        return "admin/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid ProfileUpdateForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        User currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);

        if (bindingResult.hasErrors()) {
            model.addAttribute("form", form);
            return "admin/profile";
        }

        userService.updateProfile(currentUser.getUsername(), form.getFullName(), form.getPhone(), form.getPassword());
        redirectAttributes.addFlashAttribute("successMessage", "Saved changes successfully.");
        return "redirect:/admin/profile";
    }
}

