package com.rahma.inventory.service;

import com.rahma.common.exception.BusinessException;
import com.rahma.inventory.dto.request.AssembleBasketRequest;
import com.rahma.inventory.dto.request.CreateBasketTemplateRequest;
import com.rahma.inventory.dto.response.AssembledBasketResponse;
import com.rahma.inventory.dto.response.BasketTemplateResponse;
import com.rahma.inventory.entity.AssembledBasket;
import com.rahma.inventory.entity.BasketTemplate;
import com.rahma.inventory.entity.BasketTemplateItem;
import com.rahma.inventory.entity.StockItem;
import com.rahma.inventory.mapper.BasketTemplateMapper;
import com.rahma.inventory.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class BasketService {

    private final BasketTemplateRepository templateRepository;
    private final BasketTemplateItemRepository itemRepository;
    private final AssembledBasketRepository assembledRepository;
    private final StockItemRepository stockItemRepository;
    private final ProductRepository productRepository;
    private final BasketTemplateMapper templateMapper;

    public BasketService(BasketTemplateRepository templateRepository,
                         BasketTemplateItemRepository itemRepository,
                         AssembledBasketRepository assembledRepository,
                         StockItemRepository stockItemRepository,
                         ProductRepository productRepository,
                         BasketTemplateMapper templateMapper) {
        this.templateRepository = templateRepository;
        this.itemRepository = itemRepository;
        this.assembledRepository = assembledRepository;
        this.stockItemRepository = stockItemRepository;
        this.productRepository = productRepository;
        this.templateMapper = templateMapper;
    }

    @Transactional
    public BasketTemplateResponse createTemplate(CreateBasketTemplateRequest req, UUID organizationId) {
        BasketTemplate template = new BasketTemplate();
        template.setOrganizationId(organizationId);
        template.setName(req.name());
        template.setDescription(req.description());
        template.setTargetHouseholdSize(req.targetHouseholdSize() == null ? 4 : req.targetHouseholdSize());
        template.setActive(true);
        BasketTemplate saved = templateRepository.save(template);

        for (CreateBasketTemplateRequest.Item line : req.items()) {
            if (!productRepository.existsById(line.productId())) {
                throw new BusinessException("PRODUCT_NOT_FOUND", "Product not found: " + line.productId(), 404);
            }
            BasketTemplateItem item = new BasketTemplateItem();
            item.setTemplateId(saved.getId());
            item.setProductId(line.productId());
            item.setQuantity(line.quantity());
            itemRepository.save(item);
        }

        return templateMapper.toResponseWithItems(saved, itemRepository.findByTemplateId(saved.getId()));
    }

    @Transactional(readOnly = true)
    public BasketTemplateResponse getTemplate(UUID id) {
        BasketTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new BusinessException("TEMPLATE_NOT_FOUND", "Basket template not found", 404));
        return templateMapper.toResponseWithItems(template, itemRepository.findByTemplateId(id));
    }

    @Transactional(readOnly = true)
    public List<BasketTemplateResponse> listByOrganization(UUID organizationId) {
        return templateRepository.findByOrganizationId(organizationId).stream()
                .map(t -> templateMapper.toResponseWithItems(t, itemRepository.findByTemplateId(t.getId())))
                .toList();
    }

    @Transactional
    public AssembledBasketResponse assemble(AssembleBasketRequest req, UUID performedBy) {
        BasketTemplate template = templateRepository.findById(req.templateId())
                .orElseThrow(() -> new BusinessException("TEMPLATE_NOT_FOUND", "Basket template not found", 404));

        List<BasketTemplateItem> items = itemRepository.findByTemplateId(req.templateId());
        if (items.isEmpty()) {
            throw new BusinessException("EMPTY_TEMPLATE", "Basket template has no items", 400);
        }

        // Consume stock for each template item, per basket count
        for (BasketTemplateItem line : items) {
            BigDecimal needed = line.getQuantity().multiply(BigDecimal.valueOf(req.count()));

            // Find any stock item in this warehouse for the product
            List<StockItem> candidates = stockItemRepository.findByWarehouseId(req.warehouseId()).stream()
                    .filter(s -> s.getProductId().equals(line.getProductId()))
                    .filter(s -> s.getAvailableQuantity().compareTo(needed) >= 0)
                    .toList();

            if (candidates.isEmpty()) {
                throw new BusinessException("INSUFFICIENT_STOCK",
                        "Not enough stock to assemble " + req.count() + " baskets (product " + line.getProductId() + ")", 409);
            }

            StockItem chosen = candidates.get(0);
            // Re-lock for update (concurrency-safe)
            StockItem locked = stockItemRepository.findByIdForUpdate(chosen.getId())
                    .orElseThrow(() -> new BusinessException("STOCK_ITEM_NOT_FOUND", "Stock item not found", 404));
            if (locked.getAvailableQuantity().compareTo(needed) < 0) {
                throw new BusinessException("INSUFFICIENT_STOCK", "Stock changed during assembly — try again", 409);
            }
            locked.setQuantity(locked.getQuantity().subtract(needed));
            stockItemRepository.save(locked);
        }

        AssembledBasket assembled = new AssembledBasket();
        assembled.setTemplateId(req.templateId());
        assembled.setWarehouseId(req.warehouseId());
        assembled.setQuantity(req.count());
        assembled.setAssembledBy(performedBy);
        AssembledBasket saved = assembledRepository.save(assembled);

        return new AssembledBasketResponse(
                saved.getId(), saved.getTemplateId(), saved.getWarehouseId(),
                saved.getQuantity(), saved.getAssembledBy(), saved.getAssembledAt());
    }
}