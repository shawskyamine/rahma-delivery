package com.rahma.inventory.service;

import com.rahma.common.enums.ItemCategory;
import com.rahma.common.exception.BusinessException;
import com.rahma.inventory.dto.request.CreateProductRequest;
import com.rahma.inventory.dto.response.ProductResponse;
import com.rahma.inventory.entity.Product;
import com.rahma.inventory.mapper.ProductMapper;
import com.rahma.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest req) {
        if (req.barcode() != null && productRepository.findByBarcode(req.barcode()).isPresent()) {
            throw new BusinessException("BARCODE_TAKEN", "A product with this barcode already exists", 409);
        }
        Product p = new Product();
        p.setName(req.name());
        p.setNameAr(req.nameAr());
        p.setNameFr(req.nameFr());
        p.setCategory(req.category());
        p.setUnit(req.unit());
        p.setPerishable(req.perishable());
        p.setDefaultShelfLifeDays(req.defaultShelfLifeDays());
        p.setBarcode(req.barcode());
        p.setEssential(req.essential());
        return productMapper.toResponse(productRepository.save(p));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(UUID id) {
        return productMapper.toResponse(productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "Product not found", 404)));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listAll() {
        return productRepository.findAll().stream().map(productMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listByCategory(ItemCategory category) {
        return productRepository.findByCategory(category).stream().map(productMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listEssentials() {
        return productRepository.findByEssential(true).stream().map(productMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> search(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(productMapper::toResponse).toList();
    }
}