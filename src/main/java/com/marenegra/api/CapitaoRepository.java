package com.marenegra.api;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CapitaoRepository extends JpaRepository<Capitao, Long> {

    Optional<Capitao> findByNome(String nome);

    List<Capitao> findTop10ByOrderByOuroDesc();
}