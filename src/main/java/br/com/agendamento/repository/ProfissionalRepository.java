package br.com.agendamento.repository;

import br.com.agendamento.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    
    @Query("SELECT p FROM Profissional p WHERE p.nome LIKE %:nome%")
    List<Profissional> findByNomeContaining(@Param("nome") String nome);
    
    List<Profissional> findByEmpresaId(Long empresaId);
    
    java.util.Optional<Profissional> findByIdAndEmpresaId(Long id, Long empresaId);
}
