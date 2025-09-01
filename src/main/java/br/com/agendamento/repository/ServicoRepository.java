package br.com.agendamento.repository;

import br.com.agendamento.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServicoRepository extends JpaRepository<Servico, Long> {
    
    @Query("SELECT s FROM Servico s WHERE s.nome LIKE %:nome%")
    List<Servico> findByNomeContaining(@Param("nome") String nome);
}
