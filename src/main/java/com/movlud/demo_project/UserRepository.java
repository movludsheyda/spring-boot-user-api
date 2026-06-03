package com.movlud.demo_project;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository  // bura anbardir demekdir(bunu springe deyirik bele yazmaqla)

public class UserRepository {

    private final List <User> users = new ArrayList<>(); // "User" classi tipinde "users" listi yarat
                                                         // baza evezine muveqqeti olaraq RAM-da listde saxlayiriq

    //1----------------------------------------
    public List<User> findAll(){
        return users; // butun listi qaytar
    }

    //2----------------------------------------++++++
    public Optional<User> findById(Long id) { // id-e uygun olani tap
        return users.stream()
                .filter(u->u.getId().equals(id))
                .findFirst();
    }

    //3----------------------------------------
    public User save (User user){
        users.add(user); // yeni user elave et
        return user; // elave edilmis useri qaytar
    }

    //4----------------------------------------++++++
    public void deleteById(long id){ // id-e uygun olani sil
        users.removeIf(u->u.getId().equals(id)); // removeIf - serte uygundursa sil
    }
    }
