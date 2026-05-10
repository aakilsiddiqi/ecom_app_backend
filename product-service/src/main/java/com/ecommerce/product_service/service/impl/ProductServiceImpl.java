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
import com.ecommerce.product_service.repo.*;
import com.ecommerce.product_service.service.ProductService;

import lombok.AllArgsConstructor;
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
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductAttributeRepository attributeRepository;
    private final ProductMediaRepository mediaRepository;
    private final ProductTagRepository tagRepository;
    private final PriceServiceClient priceServiceClient;
    private final DetailServiceClient detailServiceClient;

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


        Product product = Product.builder()
                .name(request.getName())
                .brand(request.getBrand())
                .slug(slug)
                .type(request.getType())
                .status(ProductStatus.DRAFT)
                .categoryId(UUID.fromString(request.getCategoryId()))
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

        return getProductById(savedProduct.getId());

    }

    @Override
    public ProductResponse getProductById(UUID productId) {
        return null;
    }

    @Override
    public ProductResponse getProductBySlug(String slug) {
        return null;
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return List.of();
    }

    @Override
    public ProductResponse updateProduct(UUID productId, UpdateProductRequest request) {
        return null;
    }

    @Override
    public void deleteProduct(UUID productId) {

    }

    @Override
    public ProductResponse updateProductStatus(UUID productId, ProductStatus status) {
        return null;
    }

    @Override
    public ProductResponse addVariant(UUID productId, CreateVariantRequest request) {
        return null;
    }

    @Override
    public ProductResponse removeVariant(UUID productId, UUID variantId) {
        return null;
    }


    private void processAndSaveVariant(Product product, CreateVariantRequest request) {

        String sku = generateSku(product.getBrand(), product.getName(),
                request.getOptionValues());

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
        List<ProductVariant> variants = variantRepository
                .findAllByProductId(product.getId());

        List<VariantResponse> variantResponses = variants.stream()
                .map(variant -> {
                    // Enrich with Price and Detail service data
                    PriceResponse price = priceServiceClient
                            .getPrice(String.valueOf(variant.getPriceServiceRef()));
                    DetailResponse detail = detailServiceClient
                            .getDetail(String.valueOf(variant.getDetailServiceRef()));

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
        // "iPhone 17 Pro" → "iphone-17-pro"
    }

    private String generateSku(String brand, String productName,
                               Map<String, String> optionValues) {
        String productCode = Arrays.stream(productName.split(" "))
                .map(w -> w.substring(0, Math.min(2, w.length())).toUpperCase())
                .collect(Collectors.joining());

        String options = optionValues.values().stream()
                .map(v -> v.toUpperCase().replace(" ", ""))
                .collect(Collectors.joining("-"));

        return brand.toUpperCase() + "-" + productCode + "-" + options;
    }

}
