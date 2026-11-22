package com.example.mobilebackend.repository;

import com.example.mobilebackend.model.Credencial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CredencialRepository extends JpaRepository<Credencial, Long> {

    Optional<Credencial> findByUsuarioId(Long usuarioId);
}
