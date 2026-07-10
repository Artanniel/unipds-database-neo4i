package br.com.unipds.ordersystemneo4j.controller;

import br.com.unipds.ordersystemneo4j.dto.ProductRequest;
import br.com.unipds.ordersystemneo4j.node.Product;
import br.com.unipds.ordersystemneo4j.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller para operações com produtos.
 *
 * Endpoints incluem CRUD básico e operações avançadas de análise
 * baseadas em queries Cypher do Neo4j.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequest request) {
        Product product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String name) {
        List<Product> products = productService.searchProductsByName(name);
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id,
                                                 @Valid @RequestBody ProductRequest request) {
        Product product = productService.updateProduct(id, request);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoints de análise baseados em Neo4j

    @GetMapping("/top-selling")
    public ResponseEntity<List<Product>> getTopSellingProducts(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.getTopSellingProducts(limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}/frequently-bought-together")
    public ResponseEntity<List<Product>> getFrequentlyBoughtTogether(@PathVariable Long id,
                                                                     @RequestParam(defaultValue = "5") Integer limit) {
        List<Product> products = productService.getFrequentlyBoughtTogether(id, limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<Product>> getRecommendedProducts(@RequestParam Long userId,
                                                                @RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.getRecommendedProducts(userId, limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/top-revenue")
    public ResponseEntity<List<Product>> getTopRevenueProducts(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.getTopRevenueProducts(limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<Product>> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
        List<Product> products = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(products);
    }
}
