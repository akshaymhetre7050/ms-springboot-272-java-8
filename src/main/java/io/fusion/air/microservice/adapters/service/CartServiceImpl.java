/**
 * (C) Copyright 2023 Araf Karsh Hamid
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

import io.fusion.air.microservice.adapters.repository.CartRepository;
import io.fusion.air.microservice.domain.entities.order.CartEntity;
import io.fusion.air.microservice.domain.models.order.Cart;
import io.fusion.air.microservice.domain.ports.services.CartService;
import io.fusion.air.microservice.utils.Utils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.lang.invoke.MethodHandles.lookup;
import static org.slf4j.LoggerFactory.getLogger;

/**
 * The @Transactional annotation is used in Spring to define the scope of a single logical transaction.
 * The database transactions happen within the boundaries of the method marked with this annotation.
 *
 * The annotation offers several options for customization:
 *
 * readOnly: This attribute is a hint for the persistence provider that the transaction will be read-only.
 * In our order, we use @Transactional(readOnly = true) because the method is just reading data from the
 * database and not modifying anything. This can allow the persistence provider and the database to apply
 * some optimizations.
 *
 * rollbackFor and noRollbackFor: These attributes allow you to define for which exceptions a rollback
 * should be performed or not.
 *
 * propagation: This attribute allows you to define how the transaction of the annotated method is related
 * to the surrounding transaction.
 *
 * isolation: This attribute allows you to define the isolation level for the transaction.
 *
 * timeout: This attribute allows you to define a timeout for the transaction.
 *
 * The @Transactional annotation in Spring is quite powerful and flexible. It's the basis for handling
 * transactions in a Spring application
 *
 * @author: Araf Karsh Hamid
 * @version:
 * @date:
 */
@Service
public class CartServiceImpl implements CartService {

    // Set Logger -> Lookup will automatically determine the class name.
    private static final Logger log = getLogger(lookup().lookupClass());

    @Autowired
    private CartRepository cartRepository;

    /**
     * ONLY FOR TESTING PURPOSE
     *
     * @return
     */
    @Override
    public List<CartEntity> findAll() {
        log.info("[ENTER] findAll() - Fetching all cart items");
        List<CartEntity> cartItems = cartRepository.findAll();
        log.info("[EXIT] findAll() - Retrieved {} cart items", cartItems.size());
        return cartItems;
    }

    /**
     * Find Cart by Customer ID
     * @param customerId
     * @return
     */
    @Transactional(readOnly = true)
    public List<CartEntity> findByCustomerId(String customerId) {
        log.info("[ENTER] findByCustomerId() - Fetching cart items for customer: {}", customerId);
        List<CartEntity> cartItems = cartRepository.findByCustomerId(customerId);
        log.info("[EXIT] findByCustomerId() - Retrieved {} cart items for customer: {}", cartItems.size(), customerId);
        return cartItems;
    }

    /**
     * Find by Item by ID
     *
     * @param itemId
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<CartEntity> findById(String itemId, String customerId) {
        log.info("[ENTER] findById() - Fetching cart item for itemId: {}, customer: {}", itemId, customerId);
        Optional<CartEntity> result = cartRepository.findByuuidAndCustomerId(Utils.getUUID(itemId), customerId);
        log.info("[EXIT] findById() - Cart item {} for itemId: {}", result.isPresent() ? "found" : "not found", itemId);
        return result;
    }

    /**
     * Find By Item ID
     *
     * @param itemId
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<CartEntity> findById(UUID itemId, String customerId) {
        log.info("[ENTER] findById() - Fetching cart item for itemId: {}, customer: {}", itemId, customerId);
        Optional<CartEntity> result = cartRepository.findByuuidAndCustomerId(itemId, customerId);
        log.info("[EXIT] findById() - Cart item {} for itemId: {}", result.isPresent() ? "found" : "not found", itemId);
        return result;
    }

    /**
     * Search for the Item By Price Greater Than or Equal To
     *
     * @param price
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<CartEntity> fetchProductsByPriceGreaterThan(String customerId, BigDecimal price) {
        log.info("[ENTER] fetchProductsByPriceGreaterThan() - Fetching cart items for customer: {}, price >= {}", customerId, price);
        List<CartEntity> cartItems = cartRepository.fetchProductsByPriceGreaterThan(customerId, price);
        log.info("[EXIT] fetchProductsByPriceGreaterThan() - Retrieved {} cart items", cartItems.size());
        return cartItems;
    }

    /**
     * Returns Active Products Only
     *
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<CartEntity> fetchActiveItems(String customerId) {
        log.info("[ENTER] fetchActiveItems() - Fetching active cart items for customer: {}", customerId);
        List<CartEntity> cartItems = cartRepository.fetchActiveItems(customerId);
        log.info("[EXIT] fetchActiveItems() - Retrieved {} active cart items", cartItems.size());
        return cartItems;
    }

    /**
     * Search for the Item By the Item Names Like 'name'
     *
     * @param name
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<CartEntity> findByItemNameContains(String customerId, String name) {
        log.info("[ENTER] findByItemNameContains() - Searching cart items for customer: {}, name contains: {}", customerId, name);
        List<CartEntity> cartItems = cartRepository.findByCustomerIdAndProductNameContains(customerId, name);
        log.info("[EXIT] findByItemNameContains() - Found {} cart items", cartItems.size());
        return cartItems;
    }

    /**
     * Save the Cart
     *
     * @param cart
     * @return
     */
    @Override
    @Transactional
    public CartEntity save(Cart cart) {
        log.info("[ENTER] save() - Saving cart item for customer: {}", cart.getCustomerId());
        CartEntity savedCart = cartRepository.save(new CartEntity(cart));
        log.info("[EXIT] save() - Cart item saved successfully with ID: {}", savedCart.getUuid());
        return savedCart;
    }
}
