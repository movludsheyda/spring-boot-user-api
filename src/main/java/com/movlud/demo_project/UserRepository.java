package com.movlud.demo_project;

                   // Anbar

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}

//    // metodlar arxa planda var
//   // BOŞDUR — amma miras yolu ilə bunlar gəlir:

//    // findAll()        → SELECT * FROM products;
//    // findById(id)     → SELECT * FROM products WHERE id = ?;
//    // save(yeni)       → INSERT INTO products (name, price) VALUES (?, ?);
//    // save(mövcud)     → UPDATE products SET name = ?, price = ? WHERE id = ?;
//    // deleteById(id)   → DELETE FROM products WHERE id = ?;
//    // count()          → SELECT COUNT(*) FROM products;