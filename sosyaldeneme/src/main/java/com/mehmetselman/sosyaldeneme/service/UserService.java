package com.mehmetselman.sosyaldeneme.service;

import com.mehmetselman.sosyaldeneme.dto.UserDTO;
import com.mehmetselman.sosyaldeneme.entity.User;
import com.mehmetselman.sosyaldeneme.enums.Role;
import com.mehmetselman.sosyaldeneme.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // 🔹 Oturum açmış kullanıcı (token yerine basit session)
    private static User loggedInUser;

    // 🔸 Getter & Setter
    public void setLoggedInUser(User user) {
        loggedInUser = user;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    // 🔸 Çıkış yapma
    public void logout() {
        if (loggedInUser != null) {
            System.out.println("👋 Kullanıcı çıkış yaptı: " + loggedInUser.getUsername());
            loggedInUser = null;
        } else {
            System.out.println("ℹ️ Giriş yapılmış kullanıcı yok.");
        }
    }

    // 🔹 Yeni kullanıcı oluştur
    @Transactional
    public UserDTO createUser(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Bu kullanıcı adı zaten kullanılıyor.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(Role.USER);
        userRepository.save(user);

        return new UserDTO(user.getId(), user.getUsername(), user.getRole());
    }

    // 🔹 Kullanıcı girişi
    @Transactional(readOnly = true)
    public UserDTO login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı."));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Yanlış şifre!");
        }

        return new UserDTO(user.getId(), user.getUsername(), user.getRole());
    }

    // 🔹 Şifre güncelle
    @Transactional
    public void updatePassword(String oldPassword, String newPassword) {
        if (loggedInUser == null)
            throw new RuntimeException("Giriş yapılmamış.");

        // Veritabanından güncel halini çek (detached entity hatası önlenir)
        User user = userRepository.findById(loggedInUser.getId())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı."));

        if (!user.getPassword().equals(oldPassword))
            throw new RuntimeException("Yanlış şifre.");

        user.setPassword(newPassword);
        userRepository.save(user);

        // Session güncelle
        loggedInUser = user;
    }

    // 🔹 Kullanıcı sil (kendi hesabı veya admin)
    @Transactional
    public void deleteUser(Long id, User currentUser) {
        if (currentUser == null)
            throw new RuntimeException("Kullanıcı doğrulanamadı.");

        User userToDelete = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Silinecek kullanıcı bulunamadı."));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole().name());
        boolean isSelf = userToDelete.getId().equals(currentUser.getId());

        if (!isAdmin && !isSelf)
            throw new RuntimeException("Bu işlemi yapma yetkiniz yok.");

        userRepository.deleteById(id);

        // Eğer kendi hesabını siliyorsa session sıfırla
        if (isSelf) logout();
    }

    // 🔹 Tek kullanıcı getir
    @Transactional(readOnly = true)
    public UserDTO getUser(Long id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı."));
        return new UserDTO(u.getId(), u.getUsername(), u.getRole());
    }

    // 🔹 Tüm kullanıcıları getir (sadece admin)
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(u -> new UserDTO(u.getId(), u.getUsername(), u.getRole()))
                .toList();
    }

    // 🔹 Varsayılan admin oluştur (ilk çalıştırmada)
    @PostConstruct
    public void initAdmin() {
        boolean adminExists = userRepository.findAll()
                .stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase("admin"));

        if (!adminExists) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("✅ Varsayılan admin oluşturuldu: admin / admin123");
        } else {
            System.out.println("ℹ️ Admin hesabı zaten mevcut, yeniden oluşturulmadı.");
        }
    }
}
