package com.btlwebnhom12.btl_web.service;

import com.btlwebnhom12.btl_web.entity.Category;
import com.btlwebnhom12.btl_web.entity.Product;
import com.btlwebnhom12.btl_web.entity.ProductImage;
import com.btlwebnhom12.btl_web.entity.ProductVariant;
import com.btlwebnhom12.btl_web.dto.ProductCreationDto;
import com.btlwebnhom12.btl_web.dto.VariantCreationDto;
import com.btlwebnhom12.btl_web.repository.CategoryRepository;
import com.btlwebnhom12.btl_web.repository.ColorRepository;
import com.btlwebnhom12.btl_web.repository.ProductImageRepository;
import com.btlwebnhom12.btl_web.repository.ProductRepository;
import com.btlwebnhom12.btl_web.repository.ProductVariantRepository;
import com.btlwebnhom12.btl_web.repository.SizeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final CategoryRepository categoryRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;

    private static final String UPLOAD_DIR = "uploads/";

    public ProductService(ProductRepository productRepository,
                          ProductVariantRepository productVariantRepository,
                          ProductImageRepository productImageRepository,
                          CategoryRepository categoryRepository,
                          ColorRepository colorRepository,
                          SizeRepository sizeRepository) {
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.productImageRepository = productImageRepository;
        this.categoryRepository = categoryRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
    }

    public List<Product> getTrendingProducts(int limit) {
        return productRepository.findTrending(PageRequest.of(0, limit));
    }

    @Transactional
    public Product createProductWithDetails(ProductCreationDto dto) {
        Product p = new Product();
        p.setName(dto.getName());
        p.setBasePrice(dto.getBasePrice());
        p.setDescription(dto.getDescription());
        p.setStatus(Product.Status.active);

        if (dto.getCategoryId() != null) {
            categoryRepository.findById(dto.getCategoryId()).ifPresent(p::setCategory);
        }

        Product savedP = productRepository.save(p);

        // Sub-entity 1: Handle Images
        try {
            int sortOrder = 0;
            // Handle uploaded files
            if (dto.getImageFiles() != null && !dto.getImageFiles().isEmpty()) {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                for (MultipartFile file : dto.getImageFiles()) {
                    if (file == null || file.isEmpty()) continue;

                    String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                    Path filePath = uploadPath.resolve(fileName);
                    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                    ProductImage pi = new ProductImage();
                    pi.setProduct(savedP);
                    pi.setSourceType(ProductImage.SourceType.UPLOAD);
                    pi.setFilePath("/uploads/" + fileName);
                    pi.setPrimary(sortOrder == 0); // First image is primary
                    pi.setSortOrder(sortOrder++);
                    productImageRepository.save(pi);
                }
            }

            // Handle image urls
            if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
                for (String url : dto.getImageUrls()) {
                    if (url == null || url.trim().isEmpty()) continue;

                    ProductImage pi = new ProductImage();
                    pi.setProduct(savedP);
                    pi.setSourceType(ProductImage.SourceType.URL);
                    pi.setImageUrl(url.trim());
                    pi.setPrimary(sortOrder == 0);
                    pi.setSortOrder(sortOrder++);
                    productImageRepository.save(pi);
                }
            }

            // if we have at least one image, set the first one as primary in product basically
            List<ProductImage> imgs = productImageRepository.findAllByProductIdOrdered(savedP.getId());
            if (imgs != null && !imgs.isEmpty()) {
                ProductImage first = imgs.get(0);
                if (first.getSourceType() == ProductImage.SourceType.URL) {
                    savedP.setImageUrl(first.getImageUrl());
                } else {
                    savedP.setImageUrl(first.getFilePath()); // fallback backward compatibility
                }
                productRepository.save(savedP);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to store images", e);
        }

        // Sub-entity 2: Handle Variants
        if (dto.getVariants() != null && !dto.getVariants().isEmpty()) {
            for (VariantCreationDto vd : dto.getVariants()) {
                if (vd == null || vd.getSku() == null) continue;
                ProductVariant pv = new ProductVariant();
                pv.setProduct(savedP);
                pv.setSku(vd.getSku());
                pv.setStockQuantity(vd.getStockQuantity());
                pv.setStatus(ProductVariant.Status.active);
                
                if (vd.getColorId() != null) {
                    colorRepository.findById(vd.getColorId()).ifPresent(pv::setColor);
                }
                if (vd.getSizeId() != null) {
                    sizeRepository.findById(vd.getSizeId()).ifPresent(pv::setSize);
                }

                productVariantRepository.save(pv);
            }
        }

        return savedP;
    }

    @Transactional
    public void addImagesToProduct(Product p, ProductCreationDto dto) {
        try {
            int sortOrder = productImageRepository.findAllByProductIdOrdered(p.getId()).size();

            // Handle uploaded files
            if (dto.getImageFiles() != null && !dto.getImageFiles().isEmpty()) {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                for (MultipartFile file : dto.getImageFiles()) {
                    if (file == null || file.isEmpty()) continue;

                    String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                    Path filePath = uploadPath.resolve(fileName);
                    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                    ProductImage pi = new ProductImage();
                    pi.setProduct(p);
                    pi.setSourceType(ProductImage.SourceType.UPLOAD);
                    pi.setFilePath("/uploads/" + fileName);
                    pi.setPrimary(sortOrder == 0); // First image is primary
                    pi.setSortOrder(sortOrder++);
                    productImageRepository.save(pi);
                }
            }

            // Handle image urls
            if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
                for (String url : dto.getImageUrls()) {
                    if (url == null || url.trim().isEmpty()) continue;

                    ProductImage pi = new ProductImage();
                    pi.setProduct(p);
                    pi.setSourceType(ProductImage.SourceType.URL);
                    pi.setImageUrl(url.trim());
                    pi.setPrimary(sortOrder == 0);
                    pi.setSortOrder(sortOrder++);
                    productImageRepository.save(pi);
                }
            }

            List<ProductImage> imgs = productImageRepository.findAllByProductIdOrdered(p.getId());
            if (imgs != null && !imgs.isEmpty()) {
                ProductImage first = imgs.get(0);
                if (first.getSourceType() == ProductImage.SourceType.URL) {
                    p.setImageUrl(first.getImageUrl());
                } else {
                    p.setImageUrl(first.getFilePath()); // fallback backward compatibility
                }
                productRepository.save(p);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to update images", e);
        }
    }
}
