package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.entity.Category;
import com.btlwebnhom12.btl_web.entity.Color;
import com.btlwebnhom12.btl_web.entity.Product;
import com.btlwebnhom12.btl_web.entity.Size;
import com.btlwebnhom12.btl_web.dto.ProductCreationDto;
import com.btlwebnhom12.btl_web.repository.CategoryRepository;
import com.btlwebnhom12.btl_web.repository.ColorRepository;
import com.btlwebnhom12.btl_web.repository.ProductRepository;
import com.btlwebnhom12.btl_web.repository.SizeRepository;
import com.btlwebnhom12.btl_web.service.ProductService;
import com.btlwebnhom12.btl_web.service.UserService;
import com.btlwebnhom12.btl_web.repository.ProductVariantRepository;
import com.btlwebnhom12.btl_web.repository.ProductImageRepository;
import com.btlwebnhom12.btl_web.entity.ProductImage;
import com.btlwebnhom12.btl_web.entity.ProductVariant;
import com.btlwebnhom12.btl_web.dto.VariantCreationDto;
import java.util.ArrayList;
import java.util.List;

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
@RequestMapping("/admin/products")
public class AdminProductController {

    private final UserService userService;
    private final CategoryRepository categoryRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;

    public AdminProductController(UserService userService,
                                  CategoryRepository categoryRepository,
                                  ColorRepository colorRepository,
                                  SizeRepository sizeRepository,
                                  ProductRepository productRepository,
                                  ProductVariantRepository productVariantRepository,
                                  ProductImageRepository productImageRepository,
                                  ProductService productService) {
        this.userService = userService;
        this.categoryRepository = categoryRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.productImageRepository = productImageRepository;
        this.productService = productService;
    }

    @GetMapping({"", "/"})
    public String listProducts(Model model) {
        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("products", productRepository.findAll()); // basic listing
        return "admin/product_list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);

        List<Category> categories = categoryRepository.findAll();
        List<Color> colors = colorRepository.findAll();
        List<Size> sizes = sizeRepository.findAll();

        model.addAttribute("categories", categories);
        model.addAttribute("colors", colors);
        model.addAttribute("sizes", sizes);

        model.addAttribute("productDto", new ProductCreationDto());
        model.addAttribute("isEdit", false);

        return "admin/product_form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        var currentUser = userService.getCurrentUser();
        model.addAttribute("currentUser", currentUser);

        Product p = productRepository.findById(id).orElseThrow();
        ProductCreationDto dto = new ProductCreationDto();
        dto.setName(p.getName());
        dto.setBasePrice(p.getBasePrice());
        dto.setDescription(p.getDescription());
        if (p.getCategory() != null) {
            dto.setCategoryId(p.getCategory().getId());
        }

        // populate images
        List<ProductImage> existingImages = productImageRepository.findAllByProductIdOrdered(id);
        List<String> imageUrls = new ArrayList<>();
        for (ProductImage img : existingImages) {
            if (img.getSourceType() == ProductImage.SourceType.URL && img.getImageUrl() != null) {
                imageUrls.add(img.getImageUrl());
            }
        }
        dto.setImageUrls(imageUrls);

        // populate variants
        List<ProductVariant> variants = productVariantRepository.findActiveByProductIdWithColorSize(id);
        List<VariantCreationDto> variantDtos = new ArrayList<>();
        for (ProductVariant v : variants) {
            VariantCreationDto vdto = new VariantCreationDto();
            vdto.setSku(v.getSku());
            vdto.setStockQuantity(v.getStockQuantity());
            if (v.getColor() != null) vdto.setColorId(v.getColor().getId());
            if (v.getSize() != null) vdto.setSizeId(v.getSize().getId());
            variantDtos.add(vdto);
        }
        dto.setVariants(variantDtos);

        List<Category> categories = categoryRepository.findAll();
        List<Color> colors = colorRepository.findAll();
        List<Size> sizes = sizeRepository.findAll();

        model.addAttribute("categories", categories);
        model.addAttribute("colors", colors);
        model.addAttribute("sizes", sizes);

        model.addAttribute("productDto", dto);
        model.addAttribute("isEdit", true);
        model.addAttribute("productId", id);
        model.addAttribute("existingImages", existingImages);

        return "admin/product_form";
    }

    @PostMapping("/{id}/edit")
    public String processEditForm(@PathVariable Integer id, @ModelAttribute("productDto") ProductCreationDto dto,
                                  org.springframework.validation.BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            System.err.println("BINDING ERRORS in /edit: " + result.getAllErrors());
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid format in edit data.");
            return "redirect:/admin/products/" + id + "/edit";
        }
        try {
            // Minimal update: name, price, description, category
            Product p = productRepository.findById(id).orElseThrow();
            p.setName(dto.getName());
            p.setBasePrice(dto.getBasePrice());
            p.setDescription(dto.getDescription());
            if (dto.getCategoryId() != null) {
                categoryRepository.findById(dto.getCategoryId()).ifPresent(p::setCategory);
            }
            productRepository.save(p);

            // Also add new images if they have
            productService.addImagesToProduct(p, dto);

            redirectAttributes.addFlashAttribute("successMessage", "Product updated successfully (Basic info).");
            return "redirect:/admin/products";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update product: " + e.getMessage());
            return "redirect:/admin/products/" + id + "/edit";
        }
    }

    @PostMapping("/new")
    public String processCreateForm(@ModelAttribute("productDto") ProductCreationDto dto,
                                    org.springframework.validation.BindingResult result,
                                    RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            System.err.println("BINDING ERRORS in /new: " + result.getAllErrors());
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid product data submitted. Please check your inputs.");
            return "redirect:/admin/products/new";
        }

        // Validate DTO here if needed...
        if (dto.getVariants() == null || dto.getVariants().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "A product must have at least one variant (color and size) attached.");
            return "redirect:/admin/products/new";
        }

        try {
            // Let the ProductService handle the actual persistence.
            productService.createProductWithDetails(dto);

            redirectAttributes.addFlashAttribute("successMessage", "Product created successfully.");
            return "redirect:/admin/products"; // Redirecting to list view which hasn't been shown yet, but it's safe
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create product: " + e.getMessage());
            return "redirect:/admin/products/new";
        }
    }

    @PostMapping("/delete")
    public String deleteProduct(@RequestParam Integer id, RedirectAttributes redirectAttributes) {
        Product p = productRepository.findById(id).orElse(null);
        if (p != null) {
            p.setStatus(Product.Status.deleted);
            productRepository.save(p);
            redirectAttributes.addFlashAttribute("successMessage", "Product hidden successfully.");
        }
        return "redirect:/admin/products";
    }
}
