package br.com.unipds.ordersystemneo4j.service;

import br.com.unipds.ordersystemneo4j.dto.ProductRequest;
import br.com.unipds.ordersystemneo4j.node.Product;
import br.com.unipds.ordersystemneo4j.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        Product product = new Product(
                request.name(),
                request.price(),
                request.stock()
        );
        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional
    public Product updateProduct(Long id, ProductRequest request) {
        Product product = getProductById(id);
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Product> getTopSellingProducts(Integer limit) {
        return productRepository.findTopSellingProducts(limit);
    }

    @Transactional(readOnly = true)
    public List<Product> getFrequentlyBoughtTogether(Long productId, Integer limit) {
        return productRepository.findFrequentlyBoughtTogether(productId, limit);
    }

    @Transactional(readOnly = true)
    public List<Product> getRecommendedProducts(Long userId, Integer limit) {
        return productRepository.findRecommendedProducts(userId, limit);
    }

    @Transactional(readOnly = true)
    public List<Product> getTopRevenueProducts(Integer limit) {
        return productRepository.findTopRevenueProducts(limit);
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(Integer threshold) {
        return productRepository.findLowStockProducts(threshold);
    }
}
