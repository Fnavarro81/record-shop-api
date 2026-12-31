package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();
        List<CartItem> cartRows = shoppingCartRepository.findByUserId(userId);

        for (CartItem row : cartRows)
        {
            Product product = productService.getById(row.getProductId());
            if (product != null)
            {
                ShoppingCartItem item = new ShoppingCartItem();
                item.setProduct(product);
                item.setQuantity(row.getQuantity());
                cart.add(item);
            }
        }

        return cart;
    }

    @Transactional
    public ShoppingCart addProduct(int userId, int productId)
    {
        Product product = productService.getById(productId);
        if (product == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");
        }
        CartItem existingRow = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (existingRow != null)
        {
            existingRow.setQuantity(existingRow.getQuantity() + 1);
            shoppingCartRepository.save(existingRow);
        }
        else
        {
            CartItem newRow = new CartItem();
            newRow.setUserId(userId);
            newRow.setProductId(productId);
            newRow.setQuantity(1);
            shoppingCartRepository.save(newRow);
        }

        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart updateProductQuantity(int userId, int productId, int quantity)
    {
        CartItem existingRow = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (existingRow == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not in cart.");
        }

        existingRow.setQuantity(quantity);
        shoppingCartRepository.save(existingRow);

        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
        return getByUserId(userId);
    }
}
