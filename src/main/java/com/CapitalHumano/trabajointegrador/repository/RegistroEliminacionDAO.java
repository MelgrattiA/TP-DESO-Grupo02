package com.CapitalHumano.trabajointegrador.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.CapitalHumano.trabajointegrador.entity.RegistroEliminacion;

@Repository
public interface RegistroEliminacionDAO extends JpaRepository<RegistroEliminacion, Long> {
   
}