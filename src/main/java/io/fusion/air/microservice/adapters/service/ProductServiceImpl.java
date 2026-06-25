/**
 * (C) Copyright 2021 Araf Karsh Hamid
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.fusion.air.microservice.adapters.service;

import io.fusion.air.microservice.adapters.repository.ProductRepository;
import io.fusion.air.microservice.adapters.repository.ProductSpecification;

import io.fusion.air.microservice.domain.entities.order.ProductEntity;
import io.fusion.air.microservice.domain.exceptions.DataNotFoundException;

import io.fusion.air.microservice.domain.models.order.Product;
import io.fusion.air.microservice.domain.ports.services.ProductService;

import io.fusion.air.microservice.utils.CPU;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.lang.invoke.MethodHandles.lookup;
import static org.slf4j.LoggerFactory.getLogger;

/**
 * An Example of Standard CRUD Operations in a Jpa Repository
 *
 * @author: Araf Karsh Hamid
 * @version:
 * @date:
 */
@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    // Set Logger -> Lookup will automatically determine the class name.
    private static final Logger log = getLogger(lookup().lookupClass());

    @Autowired
    private ProductRepository productRepository;

    // For Testing JVisualVM ONLY To Understand GC (Eden, S0, S1, Tenured, MetaSpace)
    private static ArrayList<ProductEntity> memoryLeakList = new ArrayList<ProductEntity>();

    // Leak Counter = server.leak.test
    @Value("${server.leak.test:13}")
    private int leakNumber;

    /**
     * Create a Memory leak for to Demo the JVisualVM
     * And Garbage Collection (Eden, S0, S1, Tenured and MetaSpace)
     *
     * @param productList
     */
    public void leakMemory(List<ProductEntity> productList) {
        for(int x=0; x<leakNumber; x++) {
            for (ProductEntity product : productList) {
                memoryLeakList.add(product);
            }
        }
        log.info("LEAK NUMBER = "+leakNumber+" IN = "+productList.size()+" TT = "+memoryLeakList.size()+ CPU.printCpuStats());
    }


    /**
     * WARNING:
     * This Method is ONLY For Demo Purpose. In Real World Scenario there should NOT be any
     * method which will return the whole data without any Conditions. Unless it's a very
     * small data set.
     *
     * Get All the Products
     * @return
     */
    @Override
    public List<ProductEntity> getAllProduct() {
        log.info("[ENTER] getAllProduct() - Fetching all products from database");
        List<ProductEntity> products = this.productRepository.findAll();
        log.info("[EXIT] getAllProduct() - Retrieved {} products", products.size());
        return products;
    }

    /**
     * Search for the Product By the Product Names Like 'name'
     * @param _name
     * @return
     */
    public List<ProductEntity> fetchProductsByName(String _name) {
        log.info("[ENTER] fetchProductsByName() - Searching products by name: {}", _name);
        String name = _name != null ? _name.trim() : "%";
        List<ProductEntity> products = productRepository.findByProductNameContains(name);
        log.info("[EXIT] fetchProductsByName() - Found {} products for name: {}", products.size(), _name);
        return checkProducts(products, name);
    }

    /**
     * Find Products Based on Product Name, Price
     * @param _productName
     * @param _price
     * @return
     */
    public List<ProductEntity> findProducts(String _productName, BigDecimal _price) {
        log.info("[ENTER] findProducts() - Searching products by name: {} and price: {}", _productName, _price);
        Specification<ProductEntity> spec = Specification
                .where(ProductSpecification.hasProductNameLike(_productName))
                .and(ProductSpecification.hasProductPriceGreaterThanEqualTo(_price));
        Sort sort = Sort.by(Sort.Direction.ASC, "productName");

        List<ProductEntity> products = productRepository.findAll(spec, sort);
        log.info("[EXIT] findProducts() - Found {} products", products.size());
        return products;
    }

    /**
     * Find Products Based on Product Name, Price and Location
     * @param _productName
     * @param _price
     * @param _zipCode
     * @return
     */
    public List<ProductEntity> findProducts(String _productName, BigDecimal _price, String _zipCode) {
        log.info("[ENTER] findProducts() - Searching products by name: {}, price: {}, location: {}", _productName, _price, _zipCode);
        Specification<ProductEntity> spec = Specification
                .where(ProductSpecification.hasProductName(_productName))
                .and(ProductSpecification.hasProductPrice(_price))
                .and(ProductSpecification.hasZipCode(_zipCode));
        Sort sort = Sort.by(Sort.Direction.ASC, "productName");

        List<ProductEntity> products = productRepository.findAll(spec, sort);
        log.info("[EXIT] findProducts() - Found {} products", products.size());
        return products;
    }

    /**
     * Select Product
     *
     * 1. By Product Name and
     * 2. By Location and
     * 3. By Price Greater than the Input Price
     *
     * Order By Price (Ascending order)
     *
     * @param _productName
     * @param _zipCode
     * @param _price
     * @return
     */
    public List<ProductEntity> findProductsAndPriceGreaterThan(String _productName,  String _zipCode, BigDecimal _price) {
        log.info("[ENTER] findProductsAndPriceGreaterThan() - Searching products by name: {}, location: {}, price > {}", _productName, _zipCode, _price);
        Specification<ProductEntity> spec = Specification
                .where(ProductSpecification.hasProductAndLocationAndPriceGreaterThan(_productName, _zipCode, _price));

        List<ProductEntity> products = productRepository.findAll(spec);
        log.info("[EXIT] findProductsAndPriceGreaterThan() - Found {} products", products.size());
        return products;
    }

    /**
     * Search for the Product By Price Greater Than or Equal To
     * @param price
     * @return
     */
    public List<ProductEntity> fetchProductsByPriceGreaterThan(BigDecimal price) {
        log.info("[ENTER] fetchProductsByPriceGreaterThan() - Searching products by price >= {}", price);
        List<ProductEntity> products = productRepository.fetchProductsByPriceGreaterThan(price);
        log.info("[EXIT] fetchProductsByPriceGreaterThan() - Found {} products", products.size());
        return checkProducts(products, price);
    }

    /**
     * Returns Active Products Only
     * @return
     */
    public List<ProductEntity> fetchActiveProducts() {
        log.info("[ENTER] fetchActiveProducts() - Fetching active products");
        List<ProductEntity> products = productRepository.fetchActiveProducts();
        log.info("[EXIT] fetchActiveProducts() - Found {} active products", products.size());
        return checkProducts(products, "isActive");
    }

    /**
     * Checks if the Products List Contains Data
     * @param products
     * @return
     */
    private List<ProductEntity> checkProducts(List<ProductEntity> products, Object search) {
        if(products == null || products.size() == 0) {
            throw new DataNotFoundException("No Data Found for the Search Query = ["+search+"]");
        }
        return products;
    }

    /**
     * Get Product By Product ID
     * @param productId
     * @return
     */
    @Override
    public ProductEntity getProductById(UUID productId) {
        log.info("[ENTER] getProductById() - Fetching product by ID: {}", productId);
        Optional<ProductEntity> productDb = productRepository.findById(productId);
        if(productDb.isPresent()) {
            log.info("[EXIT] getProductById() - Product found for ID: {}", productId);
            return productDb.get();
        }
        log.warn("[EXIT] getProductById() - Product not found for ID: {}", productId);
        throw new DataNotFoundException("Data not found with id : " + productId);
    }

    /**
     * Create Product (from the DTO)
     * @param product
     * @return
     */
    public ProductEntity createProduct(Product product) {
        log.info("[ENTER] createProduct() - Creating product: {}", product.getProductName());
        ProductEntity created = createProduct(new ProductEntity(product));
        log.info("[EXIT] createProduct() - Product created with ID: {}", created.getUuid());
        return created;
    }

    /**
     * Create Product
     *
     * @param product
     * @return
     */
    @Override
    @Transactional(rollbackFor = { SQLException.class })
    public ProductEntity createProduct(ProductEntity product) {
        log.info("[ENTER] createProduct(Entity) - Saving product entity to database");
        ProductEntity saved = productRepository.save(product);
        log.info("[EXIT] createProduct(Entity) - Product saved with ID: {}", saved.getUuid());
        return saved;
    }

    /**
     * Create Products (from List of DTOs)
     * @param products
     * @return
     */
    public List<ProductEntity> createProducts(List<Product> products) {
        log.info("[ENTER] createProducts() - Creating {} products", products.size());
        List<ProductEntity> productList = new ArrayList<ProductEntity>();
        for(Product p : products) {
            productList.add(new ProductEntity(p));
        }
        List<ProductEntity> created = createProductsEntity(productList);
        log.info("[EXIT] createProducts() - Created {} products", created.size());
        return created;
    }

    /**
     * Create Products (from List of ProductEntity)
     * @param products
     * @return
     */
    @Transactional(rollbackFor = { SQLException.class })
    public List<ProductEntity> createProductsEntity(List<ProductEntity> products) {
        log.info("[ENTER] createProductsEntity() - Saving {} product entities to database", products.size());
        List<ProductEntity> saved = productRepository.saveAll(products);
        log.info("[EXIT] createProductsEntity() - Saved {} products", saved.size());
        return saved;
    }

    /**
     * Update Product
     *
     * @param product
     * @return
     */
    @Override
    @Transactional(rollbackFor = { SQLException.class })
    public ProductEntity updateProduct(ProductEntity product) {
        log.info("[ENTER] updateProduct() - Updating product ID: {}", product.getUuid());
        product.activateProduct();
        productRepository.saveAndFlush(product);
        log.info("[EXIT] updateProduct() - Product updated successfully: {}", product.getUuid());
        return product;
    }

    /**
     * Update the Product Price
     * @param product
     * @return
     */
    @Transactional(rollbackFor = { SQLException.class })
    public ProductEntity updatePrice(ProductEntity product) {
        log.info("[ENTER] updatePrice() - Updating price for product ID: {}", product.getUuid());
        ProductEntity productUpdate = getProductById(product.getUuid()) ;
        productUpdate.setProductPrice(product.getProductPrice());
        product.activateProduct();
        productRepository.saveAndFlush(productUpdate);
        log.info("[EXIT] updatePrice() - Product price updated successfully: {}", product.getUuid());
        return productUpdate;
    }

    /**
     * Update Product (Name & Details)
     *
     * @param product
     * @return
     */
    @Override
    @Transactional(rollbackFor = { SQLException.class })
    public ProductEntity updateProductDetails(ProductEntity product) {
        log.info("[ENTER] updateProductDetails() - Updating details for product ID: {}", product.getUuid());
        ProductEntity productUpdate = getProductById(product.getUuid()) ;
        productUpdate.setProductName(product.getProductName());
        productUpdate.setProductDetails(product.getProductDetails());
        product.activateProduct();
        productRepository.saveAndFlush(productUpdate);
        log.info("[EXIT] updateProductDetails() - Product details updated successfully: {}", product.getUuid());
        return productUpdate;
    }

    /**
     * De Activate Product
     *
     * @param _productId
     * @return
     */
    @Override
    @Transactional(rollbackFor = { SQLException.class })
    public ProductEntity deActivateProduct(UUID _productId) {
        log.info("[ENTER] deActivateProduct() - De-activating product ID: {}", _productId);
        ProductEntity product = getProductById(_productId);
        product.deActivateProduct();
        productRepository.saveAndFlush(product);
        log.info("[EXIT] deActivateProduct() - Product de-activated successfully: {}", _productId);
        return product;
    }

    /**
     * Activate Product
     *
     * @param _productId
     * @return
     */
    @Override
    @Transactional(rollbackFor = { SQLException.class })
    public ProductEntity activateProduct(UUID _productId) {
        log.info("[ENTER] activateProduct() - Activating product ID: {}", _productId);
        ProductEntity product = getProductById(_productId);
        product.activateProduct();
        productRepository.saveAndFlush(product);
        log.info("[EXIT] activateProduct() - Product activated successfully: {}", _productId);
        return product;
    }

    /**
     * Delete the product
     * @param _productId
     */
    @Override
    @Transactional(rollbackFor = { SQLException.class })
    public void deleteProduct(UUID _productId) {
        log.info("[ENTER] deleteProduct() - Deleting product ID: {}", _productId);
        ProductEntity product = getProductById(_productId);
        productRepository.delete(product);
        log.info("[EXIT] deleteProduct() - Product deleted successfully: {}", _productId);
    }
}
