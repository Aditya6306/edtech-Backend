package com.learnify_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learnify_backend.entity.Profile;

public interface ProfileRepository
        extends JpaRepository<Profile, Long> {

}