package br.com.agendamento.repository;

import br.com.agendamento.model.Recurso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecursoRepository extends JpaRepository<Recurso, Long> {
    
    List<Recurso> findByEmpresaIdAndAtivoTrue(Long empresaId);
    
    List<Recurso> findByEmpresaId(Long empresaId);
    
    List<Recurso> findByTipoQuadraAndEmpresaIdAndAtivoTrue(String tipoQuadra, Long empresaId);
    
    boolean existsByNomeAndEmpresaId(String nome, Long empresaId);
    
    java.util.Optional<Recurso> findByIdAndEmpresaId(Long id, Long empresaId);
}
