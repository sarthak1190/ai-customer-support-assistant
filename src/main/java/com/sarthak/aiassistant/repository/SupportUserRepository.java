package com.sarthak.aiassistant.repository;

import com.sarthak.aiassistant.entity.SupportUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportUserRepository extends JpaRepository<SupportUser, String> {
}
