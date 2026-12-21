package com.znsk.bastidoor.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface PessoaJpaRepository extends JpaRepository<PessoaJpaEntity, Long> {
    List<PessoaJpaEntity> findByNomeArtisticoContainingIgnoreCaseOrderByNomeArtistico(String trecho);
}
