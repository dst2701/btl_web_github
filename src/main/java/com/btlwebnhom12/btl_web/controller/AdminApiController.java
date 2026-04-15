package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.entity.Category;
import com.btlwebnhom12.btl_web.entity.Color;
import com.btlwebnhom12.btl_web.entity.Size;
import com.btlwebnhom12.btl_web.repository.CategoryRepository;
import com.btlwebnhom12.btl_web.repository.ColorRepository;
import com.btlwebnhom12.btl_web.repository.SizeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final CategoryRepository categoryRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;

    public AdminApiController(CategoryRepository categoryRepository, ColorRepository colorRepository, SizeRepository sizeRepository) {
        this.categoryRepository = categoryRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
    }

    @PostMapping("/categories/quick-add")
    public ResponseEntity<?> quickAddCategory(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        String desc = payload.get("description");
        if (name == null || name.isBlank()) return ResponseEntity.badRequest().body("Name is required");

        Category c = new Category();
        c.setName(name.trim());
        if (desc != null && !desc.isBlank()) {
            c.setDescription(desc.trim());
        }
        c = categoryRepository.save(c);

        return ResponseEntity.ok(Map.of("id", c.getId(), "name", c.getName()));
    }

    @PostMapping("/colors/quick-add")
    public ResponseEntity<?> quickAddColor(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        if (name == null || name.isBlank()) return ResponseEntity.badRequest().body("Name is required");

        Color c = new Color();
        c.setColorName(name.trim());
        c.setHexCode(payload.getOrDefault("hexCode", ""));
        c = colorRepository.save(c);

        return ResponseEntity.ok(Map.of("id", c.getId(), "name", c.getColorName()));
    }

    @PostMapping("/sizes/quick-add")
    public ResponseEntity<?> quickAddSize(@RequestBody Map<String, String> payload) {
        String sizeNumber = payload.get("sizeNumber");
        if (sizeNumber == null || sizeNumber.isBlank()) return ResponseEntity.badRequest().body("Size is required");

        Size s = new Size();
        s.setSizeNumber(sizeNumber.trim());
        s = sizeRepository.save(s);

        return ResponseEntity.ok(Map.of("id", s.getId(), "name", s.getSizeNumber()));
    }
}
