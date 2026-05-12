package com.ecommerce.product_service.service.impl;

import com.ecommerce.product_service.clients.DetailServiceClient;
import com.ecommerce.product_service.clients.PriceServiceClient;
import com.ecommerce.product_service.entity.*;
import com.ecommerce.product_service.entity.request.*;
import com.ecommerce.product_service.entity.response.DetailResponse;
import com.ecommerce.product_service.entity.response.PriceResponse;
import com.ecommerce.product_service.entity.response.ProductResponse;
import com.ecommerce.product_service.entity.response.VariantResponse;
import com.ecommerce.product_service.exceptionhandling.ProductException;
import com.ecommerce.product_service.kafka.KafkaProducerService;
import com.ecommerce.product_service.repo.*;
import com.ecommerce.product_service.service.ProductService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductAttributeRepository attributeRepository;
    private final ProductMediaRepository mediaRepository;
    private final ProductTagRepository tagRepository;
    private final PriceServiceClient priceServiceClient;
    private final DetailServiceClient detailServiceClient;
    private final KafkaProducerService kafkaProducerService;

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        log.info("Creating product with name: {}", request.getName());

        String slug = (request.getSlug() != null)
                ? request.getSlug()
                : generateSlug(request.getName());

        if (productRepository.existsBySlug(slug)) {
            throw new ProductException("Product with slug already exists: " + slug);
        }
        String productSku = request.getBrand().toUpperCase() + "-"
                + request.getName().toUpperCase().replaceAll("\\s+", "-");
        Product product = Product.builder()
                .sku(productSku)
                .name(request.getName())
                .brand(request.getBrand())
                .slug(slug)
                .type(request.getType())
                .status(ProductStatus.DRAFT)
                .categoryId(request.getCategoryId())
                .thumbnailURL(request.getThumbnailUrl())
                .build();

        Product savedProduct = productRepository.save(product);

        if (request.getAttributes() != null) {
            List<ProductAttribute> attributes = request.getAttributes().stream()
                    .map(attr -> ProductAttribute.builder()
                            .product(savedProduct)
                            .attributeKey(attr.getAttributeKey())
                            .attributeValue(attr.getAttributeValue())
                            .attributeGroup(attr.getAttributeGroup())
                            .displayOrder(attr.getDisplayOrder())
                            .isFilterable(attr.getIsFilterable())
                            .isSearchable(attr.getIsSearchable())
                            .build())
                    .toList();
            attributeRepository.saveAll(attributes);
        }

        if (request.getMedia() != null) {
            List<ProductMedia> mediaList = request.getMedia().stream()
                    .map(m -> ProductMedia.builder()
                            .product(savedProduct)
                            .mediaType(m.getMediaType())
                            .url(m.getUrl())
                            .altText(m.getAltText())
                            .displayOrder(m.getDisplayOrder())
                            .isPrimary(m.getIsPrimary())
                            .build())
                    .toList();
            mediaRepository.saveAll(mediaList);
        }

        if (request.getTags() != null) {
            List<ProductTag> tags = request.getTags().stream()
                    .map(t -> ProductTag.builder()
                            .product(savedProduct)
                            .tag(t)
                            .build())
                    .toList();
            tagRepository.saveAll(tags);
        }

        if (request.getVariants() != null) {
            request.getVariants().forEach(v -> processAndSaveVariant(savedProduct, v));
        }

        log.info("Product created successfully with id: {}", savedProduct.getId());
        return buildProductResponse(savedProduct);
    }

    @Override
    public ProductResponse getProductById(UUID productId) {
        log.info("Fetching product by id: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductException("Product not found with id: " + productId));
        return buildProductResponse(product);
    }

    @Override
    public ProductResponse getProductBySlug(String slug) {
        log.info("Fetching product by slug: {}", slug);
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ProductException("Product not found with slug: " + slug));
        return buildProductResponse(product);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        log.info("Fetching all products");
        List<Product> products = productRepository.findAll();
        return products.stream()
                .map(this::buildProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(UUID productId, UpdateProductRequest request) {
        log.info("Updating product with id: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductException("Product not found with id: " + productId));

        if (request.getName() != null) product.setName(request.getName());
        if (request.getBrand() != null) product.setBrand(request.getBrand());
        if (request.getSlug() != null && !product.getSlug().equals(request.getSlug())) {
            if (productRepository.existsBySlug(request.getSlug())) {
                throw new ProductException("Product with slug already exists: " + request.getSlug());
            }
            product.setSlug(request.getSlug());
        }
        if (request.getType() != null) product.setType(request.getType());
        if (request.getCategoryId() != null) product.setCategoryId(request.getCategoryId());
        if (request.getThumbnailUrl() != null) product.setThumbnailURL(request.getThumbnailUrl());

        product = productRepository.save(product);

        kafkaProducerService.publishProductUpdated(product.getId(), product.getName());
        log.info("Product updated successfully with id: {}", productId);
        return buildProductResponse(product);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID productId) {
        log.info("Soft deleting product with id: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductException("Product not found with id: " + productId));

        product.setStatus(ProductStatus.DELETED);
        productRepository.save(product);

        kafkaProducerService.publishProductRemoved(productId);
        log.info("Product soft deleted and event published for id: {}", productId);
    }

    @Override
    @Transactional
    public ProductResponse updateProductStatus(UUID productId, ProductStatus status) {
        log.info("Updating product status to {} for id: {}", status, productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductException("Product not found with id: " + productId));

        product.setStatus(status);
        productRepository.save(product);

        kafkaProducerService.publishProductUpdated(productId, product.getName());
        log.info("Product status updated successfully for id: {}", productId);
        return buildProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse addVariant(UUID productId, CreateVariantRequest request) {
        log.info("Adding variant to product id: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductException("Product not found with id: " + productId));

        processAndSaveVariant(product, request);

        kafkaProducerService.publishProductUpdated(productId, product.getName());
        return buildProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse removeVariant(UUID productId, UUID variantId) {
        log.info("Removing variant id: {} from product id: {}", variantId, productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductException("Product not found with id: " + productId));

        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ProductException("Variant not found with id: " + variantId));

        if (!variant.getProduct().getId().equals(productId)) {
            throw new ProductException("Variant does not belong to the specified product");
        }

        // Delete associated price and detail via Feign Clients
        try {
            priceServiceClient.deletePrice(variant.getPriceServiceRef());
        } catch (Exception e) {
            log.warn("Failed to delete price for variant: {}", variantId);
        }

        try {
            detailServiceClient.deleteDetail(variant.getDetailServiceRef());
        } catch (Exception e) {
            log.warn("Failed to delete detail for variant: {}", variantId);
        }

        variantRepository.delete(variant);

        kafkaProducerService.publishProductUpdated(productId, product.getName());
        log.info("Variant removed successfully");
        return buildProductResponse(product);
    }

    private void processAndSaveVariant(Product product, CreateVariantRequest request) {
        String sku = generateSku(product.getBrand(), product.getName(), request.getOptionValues());

        // Call Price Service
        CreatePriceRequest pricePayload = new CreatePriceRequest();
        pricePayload.setOriginalPrice(request.getPrice().getOriginalPrice());
        pricePayload.setDiscountedPrice(request.getPrice().getDiscountedPrice());
        pricePayload.setCurrency(request.getPrice().getCurrency());
        PriceResponse priceResponse = priceServiceClient.createPrice(pricePayload);

        // Call Detail Service
        CreateDetailRequest detailPayload = new CreateDetailRequest();
        detailPayload.setDescription(request.getDetails().getDescription());
        detailPayload.setSpecs(request.getDetails().getSpecs());
        detailPayload.setHighlights(request.getDetails().getHighlights());
        detailPayload.setWhatsInTheBox(request.getDetails().getWhatsInTheBox());
        DetailResponse detailResponse = detailServiceClient.createDetail(detailPayload);

        // Save variant with refs
        ProductVariant variant = ProductVariant.builder()
                .product(product)
                .variantSku(sku)
                .variantName(request.getVariantName())
                .optionValues(request.getOptionValues())
                .priceServiceRef(priceResponse.getPriceId())
                .detailServiceRef(detailResponse.getDetailId())
                .status(VariantStatus.AVAILABLE)
                .build();

        variantRepository.save(variant);
    }

    private ProductResponse buildProductResponse(Product product) {
        List<ProductVariant> variants = variantRepository.findAllByProductId(product.getId());

        List<VariantResponse> variantResponses = variants.stream()
                .map(variant -> {
                    PriceResponse price = null;
                    try {
                        price = priceServiceClient.getPrice(variant.getPriceServiceRef());
                    } catch (Exception e) {
                        log.warn("Could not fetch price for variant {}", variant.getId());
                    }

                    DetailResponse detail = null;
                    try {
                        detail = detailServiceClient.getDetail(variant.getDetailServiceRef());
                    } catch (Exception e) {
                        log.warn("Could not fetch detail for variant {}", variant.getId());
                    }

                    return VariantResponse.builder()
                            .variantId(variant.getId())
                            .variantName(variant.getVariantName())
                            .variantSku(variant.getVariantSku())
                            .status(variant.getStatus())
                            .optionValues(variant.getOptionValues())
                            .price(price)
                            .details(detail)
                            .createdAt(variant.getCreatedAt())
                            .build();
                })
                .toList();

        return ProductResponse.builder()
                .productId(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .slug(product.getSlug())
                .status(product.getStatus())
                .type(product.getType())
                .categoryId(String.valueOf(product.getCategoryId()))
                .thumbnailUrl(product.getThumbnailURL())
                .variants(variantResponses)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .trim();
    }

    private String generateSku(String brand, String productName, Map<String, String> optionValues) {
        String productCode = Arrays.stream(productName.split(" "))
                .map(w -> w.substring(0, Math.min(2, w.length())).toUpperCase())
                .collect(Collectors.joining());

        String options = optionValues.values().stream()
                .map(v -> v.toUpperCase().replace(" ", ""))
                .collect(Collectors.joining("-"));

        return brand.toUpperCase() + "-" + productCode + "-" + options;
    }
}
