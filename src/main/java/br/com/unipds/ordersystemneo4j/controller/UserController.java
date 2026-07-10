package br.com.unipds.ordersystemneo4j.controller;

import br.com.unipds.ordersystemneo4j.dto.UserRequest;
import br.com.unipds.ordersystemneo4j.node.User;
import br.com.unipds.ordersystemneo4j.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller para operações com usuários.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody UserRequest request) {
        User user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}/with-orders")
    public ResponseEntity<User> getUserWithOrders(@PathVariable Long id) {
        User user = userService.getUserWithOrders(id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id,
                                          @Valid @RequestBody UserRequest request) {
        User user = userService.updateUser(id, request);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoints de análise baseados em Neo4j

    @GetMapping("/by-product/{productId}")
    public ResponseEntity<List<User>> getUsersByProductPurchased(@PathVariable Long productId) {
        List<User> users = userService.getUsersByProductPurchased(productId);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}/similar")
    public ResponseEntity<List<User>> getSimilarUsers(@PathVariable Long id,
                                                      @RequestParam(defaultValue = "3") Integer minCommonProducts) {
        List<User> users = userService.getSimilarUsers(id, minCommonProducts);
        return ResponseEntity.ok(users);
    }
}
