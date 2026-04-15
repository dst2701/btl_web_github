package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.repository.CategoryRepository;
import com.btlwebnhom12.btl_web.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public AdminCategoryController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping({"", "/"})
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/category_list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new com.btlwebnhom12.btl_web.entity.Category());
        return "admin/category_form";
    }

    @PostMapping("/new")
    public String processCreateForm(@ModelAttribute com.btlwebnhom12.btl_web.entity.Category category, RedirectAttributes redirectAttributes) {
        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute("successMessage", "Category added successfully.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("category", categoryRepository.findById(id).orElseThrow());
        return "admin/category_form";
    }

    @PostMapping("/{id}/edit")
    public String processEditForm(@PathVariable Integer id, @ModelAttribute com.btlwebnhom12.btl_web.entity.Category category, RedirectAttributes redirectAttributes) {
        category.setId(id);
        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute("successMessage", "Category updated successfully.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/delete")
    public String deleteCategory(@RequestParam Integer id, RedirectAttributes redirectAttributes) {
        try {
            productRepository.setCategoryNullByCategoryId(id);
            categoryRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully.");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete category because it is currently used by one or more products. Please reassign or delete the products first.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An error occurred while deleting the category: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
