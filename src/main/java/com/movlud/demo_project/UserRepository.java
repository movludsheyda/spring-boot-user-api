package com.movlud.demo_project;

import org.springframework.data.jpa.repository.JpaRepository;

// Anbar: daxili boşdur, findAll/findById/save/deleteById miras yolu ilə gəlir (bax NOTES.md → 3)
public interface UserRepository extends JpaRepository<User, Long> {
}
