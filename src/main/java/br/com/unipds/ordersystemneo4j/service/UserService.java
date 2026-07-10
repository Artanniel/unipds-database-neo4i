package br.com.unipds.ordersystemneo4j.service;

import br.com.unipds.ordersystemneo4j.dto.UserRequest;
import br.com.unipds.ordersystemneo4j.node.User;
import br.com.unipds.ordersystemneo4j.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(UserRequest request) {
        // Verifica se o email já existe
        userRepository.findByEmail(request.email())
                .ifPresent(user -> {
                    throw new RuntimeException("Email already exists: " + request.email());
                });

        User user = new User(request.name(), request.email());
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    @Transactional(readOnly = true)
    public User getUserWithOrders(Long id) {
        return userRepository.findByIdWithOrders(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Transactional
    public User updateUser(Long id, UserRequest request) {
        User user = getUserById(id);

        // Verifica se o novo email já existe em outro usuário
        if (!user.getEmail().equals(request.email())) {
            userRepository.findByEmail(request.email())
                    .ifPresent(existingUser -> {
                        throw new RuntimeException("Email already exists: " + request.email());
                    });
        }

        user.setName(request.name());
        user.setEmail(request.email());
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<User> getUsersByProductPurchased(Long productId) {
        return userRepository.findUsersByProductPurchased(productId);
    }

    @Transactional(readOnly = true)
    public List<User> getSimilarUsers(Long userId, Integer minCommonProducts) {
        return userRepository.findSimilarUsers(userId, minCommonProducts);
    }
}
