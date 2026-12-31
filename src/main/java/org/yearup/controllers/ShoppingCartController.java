package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    private int getCurrentUserId(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        }
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found.");
        }
        return user.getId();
    }

    @GetMapping("")
    public ShoppingCart getCart(Principal principal) {
        int userId = getCurrentUserId(principal);
        return shoppingCartService.getByUserId(userId);
    }

    @PostMapping("/products/{productId}")
    public ResponseEntity<ShoppingCart> addProductToCart(Principal principal, @PathVariable int productId) {
        int userId = getCurrentUserId(principal);
        ShoppingCart updatedCart = shoppingCartService.addProduct(userId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedCart);
    }

    @PutMapping("/products/{productId}")
    public ShoppingCart updateCartItem(Principal principal, @PathVariable int productId, @RequestBody ShoppingCartItem cartItem) {
        int userId = getCurrentUserId(principal);
        if (cartItem == null || cartItem.getQuantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be 0 or greater.");
        }
        return shoppingCartService.updateProductQuantity(userId, productId, cartItem.getQuantity());
    }

    @DeleteMapping("")
    public ShoppingCart clearCart(Principal principal) {
        int userId = getCurrentUserId(principal);
        return shoppingCartService.clearCart(userId);
    }
}
