package com.myitzone.Service.ServiceImpl;

import com.myitzone.Repository.*;
import com.myitzone.Service.ServiceImpl.PermissionsService.Action;
import com.myitzone.dto.CreateProductRequest;
import com.myitzone.dto.ProductMasterDTO;
import com.myitzone.dto.UpdateProductRequest;
import com.myitzone.entity.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final SuperAdminTwoRepository superAdminTwoRepository;
    private final PermissionsService permissionsService;
    private final UnitMasterRepository unitMasterRepository;
    private final HSNCodeRepository hsnCodeRepository;
    private final GstTaxMasterRepository gstTaxMasterRepository;
    private final UnitConversionRepository unitConversionRepository;

    private static final String SUBMODULE_NAME = "Product Master";

    @Transactional
    public Product createProduct(String username, CreateProductRequest request) {

        // ✅ Permission check (Category style)
        if (!permissionsService.hasPermission(username, null, SUBMODULE_NAME, Action.CREATE)) {
            throw new RuntimeException("You do not have permission to create products.");
        }

        log.info("User '{}' is attempting to create product '{}'", username, request.productName());

        Object userOrAdmin = getUserOrAdminFromUsername(username);

        AppModule module = moduleRepository.findByName(request.mainModuleName())
                .orElseGet(() -> moduleRepository.save(AppModule.builder().name(request.mainModuleName()).build()));

        Optional<Product> existingProduct = productRepository
                .findFirstByProductNameAndModuleAndSubModuleName(request.productName(), module, request.subModuleName());
        if (existingProduct.isPresent()) {
            log.info("Product '{}' already exists. Returning existing product.", request.productName());
            return existingProduct.get();
        }

        UnitMaster unit = unitMasterRepository.findById(request.unitId())
                .orElseThrow(() -> new RuntimeException("Unit not found with ID: " + request.unitId()));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + request.categoryId()));

        SubCategory subCategory = subCategoryRepository.findById(request.subCategoryId())
                .orElseThrow(() -> new RuntimeException("SubCategory not found with ID: " + request.subCategoryId()));

        ItemType productType = ItemType.valueOf(request.productType());

        HSNCode hsn = hsnCodeRepository.findFirstByItemType(productType)
                .orElseThrow(() -> new RuntimeException("HSN/SAC code not found for product type: " + productType));

        double salesRate = request.salesRate() != null ? request.salesRate() : 0;
        double discount = request.salesDiscount() != null ? request.salesDiscount() : 0;
        double salesValueAfterDiscount = salesRate - (salesRate * discount / 100);

        Company company = null;
        CompanyAdmin admin = null;
        User user = null;
        if (userOrAdmin instanceof CompanyAdmin) {
            admin = (CompanyAdmin) userOrAdmin;
            company = admin.getCompany();
        } else if (userOrAdmin instanceof User) {
            user = (User) userOrAdmin;
            company = user.getCompany();
        }

        GstTaxMaster igstTax = gstTaxMasterRepository
                .findFirstByCompanyIdAndStateCentralTax(company != null ? company.getId() : null, StateCentralTax.IGST)
                .orElseThrow(() -> new RuntimeException("IGST tax not found for company"));

        double afterTaxValue = salesValueAfterDiscount + (salesValueAfterDiscount *
                (igstTax.getTaxPercent() != null ? igstTax.getTaxPercent() : 0) / 100);

        UnitConversion conversion = unitConversionRepository
                .findFirstByUnitNameAndCompanyId(unit.getUnitName(), company != null ? company.getId() : null)
                .orElse(null);
        double conversionFactor = conversion != null ? conversion.getFactor() : 1;

        Product product = Product.builder()
                .productName(request.productName())
                .unit(unit)
                .category(category)
                .subCategory(subCategory)
                .productType(productType)
                .hsnSacCode(hsn)
                .hsnSacDescription(hsn.getDescription())
                .taxPercentage(igstTax.getTaxPercent())
                .printDescription(request.productName())
                .salesRate(salesRate)
                .salesDiscount(discount)
                .salesValueAfterDiscount(salesValueAfterDiscount)
                .afterTaxValue(afterTaxValue)
                .minSaleRate(request.minSaleRate())
                .maxQuantity(request.maxQuantity())
                .module(module)
                .subModuleName(request.subModuleName())
                .company(company)
                .createdBy(user)
                .createdByAdmin(admin)
                .conversionFactor(conversionFactor)
                .quantityInBaseUnit(request.maxQuantity() != null ? request.maxQuantity() * conversionFactor : 0)
                .build();

        Product savedProduct = productRepository.save(product);
        log.info("Product '{}' created successfully with ID {}", savedProduct.getProductName(), savedProduct.getId());

        return savedProduct;
    }

    @Transactional
    public Product updateProduct(String username, UpdateProductRequest request) {

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Long companyId = product.getCompany() != null ? product.getCompany().getId() : null;

        // ✅ Permission check (Category style)
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.UPDATE)) {
            throw new RuntimeException("You do not have permission to update products.");
        }

        product.setProductName(request.productName());

        if (request.unitId() != null) {
            UnitMaster unit = unitMasterRepository.findById(request.unitId())
                    .orElseThrow(() -> new RuntimeException("Unit not found"));
            product.setUnit(unit);

            UnitConversion conversion = unitConversionRepository.findFirstByUnitNameAndCompanyId(unit.getUnitName(), companyId)
                    .orElse(null);
            double conversionFactor = conversion != null ? conversion.getFactor() : 1;
            product.setConversionFactor(conversionFactor);

            if (product.getMaxQuantity() != null) {
                product.setQuantityInBaseUnit(product.getMaxQuantity() * conversionFactor);
            }
        }

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        if (request.subCategoryId() != null) {
            SubCategory subCategory = subCategoryRepository.findById(request.subCategoryId())
                    .orElseThrow(() -> new RuntimeException("SubCategory not found"));
            product.setSubCategory(subCategory);
        }

        if (request.productType() != null) {
            ItemType productType = ItemType.valueOf(request.productType());
            product.setProductType(productType);

            HSNCode hsn = hsnCodeRepository.findFirstByItemType(productType)
                    .orElseThrow(() -> new RuntimeException("HSN/SAC code not found for product type"));
            product.setHsnSacCode(hsn);
            product.setHsnSacDescription(hsn.getDescription());
            product.setTaxPercentage(hsn.getTaxPercent());
        }

        double salesRate = request.salesRate() != null ? request.salesRate() : product.getSalesRate();
        double discount = request.salesDiscount() != null ? request.salesDiscount() : product.getSalesDiscount();
        double salesValueAfterDiscount = salesRate - (salesRate * discount / 100);
        double afterTaxValue = salesValueAfterDiscount + (salesValueAfterDiscount * (product.getTaxPercentage() != null ? product.getTaxPercentage() : 0) / 100);

        product.setSalesRate(salesRate);
        product.setSalesDiscount(discount);
        product.setSalesValueAfterDiscount(salesValueAfterDiscount);
        product.setAfterTaxValue(afterTaxValue);

        if (request.minSaleRate() != null) product.setMinSaleRate(request.minSaleRate());
        if (request.maxQuantity() != null) {
            product.setMaxQuantity(request.maxQuantity());
            product.setQuantityInBaseUnit(product.getConversionFactor() != null ? request.maxQuantity() * product.getConversionFactor() : request.maxQuantity());
        }

        return productRepository.save(product);
    }

    public Page<ProductMasterDTO> getAllProducts(String username, String search, Pageable pageable) {
        Object userOrAdmin = getUserOrAdminFromUsername(username);
        Long companyId = null;

        if (userOrAdmin instanceof CompanyAdmin admin) {
            companyId = admin.getCompany() != null ? admin.getCompany().getId() : null;
        } else if (userOrAdmin instanceof User user) {
            companyId = user.getCompany() != null ? user.getCompany().getId() : null;
        }

        // ✅ Permission check (Category style)
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.VIEW)) {
            throw new RuntimeException("You do not have permission to view products.");
        }

        Page<Product> products;
        boolean hasSearch = search != null && !search.isBlank();

        if (companyId != null) {
            products = hasSearch
                    ? productRepository.findByCompanyIdWithRelationsAndSearch(companyId, search, pageable)
                    : productRepository.findByCompanyIdWithRelations(companyId, pageable);
        } else {
            products = hasSearch
                    ? productRepository.findByProductNameContainingIgnoreCase(search, pageable)
                    : productRepository.findAll(pageable);
        }

        return new PageImpl<>(products.getContent(), pageable, products.getTotalElements())
                .map(this::mapToDTO);
    }

    public void deleteProduct(String username, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Long companyId = product.getCompany() != null ? product.getCompany().getId() : null;

        // ✅ Permission check (Category style)
        if (!permissionsService.hasPermission(username, companyId, SUBMODULE_NAME, Action.DELETE)) {
            throw new RuntimeException("You do not have permission to delete products.");
        }

        productRepository.delete(product);
    }

    // -------------------- Existing helper methods --------------------
    public Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public ProductMasterDTO mapToDTO(Product product) {
        ProductMasterDTO dto = new ProductMasterDTO();
        dto.setId(product.getId());
        dto.setProductName(product.getProductName());

        if (product.getUnit() != null) {
            dto.setUnitId(product.getUnit().getId());
            dto.setUnitName(product.getUnit().getUnitName());
        }

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }

        if (product.getSubCategory() != null) {
            dto.setSubCategoryId(product.getSubCategory().getId());
            dto.setSubCategoryName(product.getSubCategory().getName());
        }

        dto.setProductType(product.getProductType().name());
        dto.setHsnSacCode(product.getHsnSacCode() != null ? String.valueOf(product.getHsnSacCode().getHsnCode()) : null);
        dto.setHsnSacDescription(product.getHsnSacDescription());
        dto.setTaxPercent(product.getTaxPercentage());
        dto.setPrintDescription(product.getPrintDescription());
        dto.setSalesRate(product.getSalesRate());
        dto.setSalesDiscount(product.getSalesDiscount());
        dto.setSalesValueAfterDiscount(product.getSalesValueAfterDiscount());
        dto.setAfterTaxValue(product.getAfterTaxValue());
        dto.setMinSaleRate(product.getMinSaleRate());
        dto.setMaxQuantity(product.getMaxQuantity());
        dto.setCompanyId(product.getCompany() != null ? product.getCompany().getId() : null);
        dto.setConversionFactor(product.getConversionFactor());
        dto.setQuantityInBaseUnit(product.getQuantityInBaseUnit());

        return dto;
    }

    private Object getUserOrAdminFromUsername(String username) {
        return userRepository.findByUsername(username)
                .map(u -> (Object) u)
                .orElseGet(() ->
                        companyAdminRepository.findByUsername(username)
                                .map(a -> (Object) a)
                                .orElseGet(() ->
                                        superAdminTwoRepository.findByUsername(username)
                                                .orElseThrow(() -> new RuntimeException("User/Admin not found: " + username))
                                )
                );
    }
}
