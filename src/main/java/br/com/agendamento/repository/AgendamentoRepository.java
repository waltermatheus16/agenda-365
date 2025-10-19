package br.com.agendamento.repository;

import br.com.agendamento.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    
    @Query("SELECT a FROM Agendamento a WHERE a.cliente.id = :clienteId")
    List<Agendamento> findByClienteId(@Param("clienteId") Long clienteId);
    
    @Query("SELECT a FROM Agendamento a WHERE a.profissional.id = :profissionalId")
    List<Agendamento> findByProfissionalId(@Param("profissionalId") Long profissionalId);
    
    @Query("SELECT a FROM Agendamento a WHERE a.data = :data")
    List<Agendamento> findByData(@Param("data") LocalDate data);
    
    @Query("SELECT a FROM Agendamento a WHERE a.profissional.id = :profissionalId AND a.data = :data")
    List<Agendamento> findByProfissionalIdAndData(@Param("profissionalId") Long profissionalId, 
                                                  @Param("data") LocalDate data);
    
    @Query("SELECT a FROM Agendamento a WHERE a.profissional.id = :profissionalId AND a.data = :data AND a.status = 'AGENDADO'")
    List<Agendamento> findAgendadosByProfissionalIdAndData(@Param("profissionalId") Long profissionalId, 
                                                          @Param("data") LocalDate data);
    
    @Query("SELECT a FROM Agendamento a WHERE a.recurso.id = :recursoId AND a.data = :data AND a.status = 'AGENDADO'")
    List<Agendamento> findAgendadosByRecursoIdAndData(@Param("recursoId") Long recursoId, 
                                                     @Param("data") LocalDate data);
    
    @Query("SELECT a FROM Agendamento a WHERE a.cliente.telefone = :telefone")
    List<Agendamento> findByClienteTelefone(@Param("telefone") String telefone);
    
    @Query("SELECT a FROM Agendamento a WHERE a.status = :status")
    List<Agendamento> findByStatus(@Param("status") Agendamento.StatusAgendamento status);
    
    @Query("SELECT a FROM Agendamento a WHERE a.data >= :dataInicio AND a.data <= :dataFim")
    List<Agendamento> findByDataBetween(@Param("dataInicio") LocalDate dataInicio, 
                                       @Param("dataFim") LocalDate dataFim);
    
    // Método para verificar se um recurso está ocupado em uma data específica
    @Query("SELECT COUNT(a) > 0 FROM Agendamento a WHERE a.recurso.id = :recursoId AND a.data = :data AND a.status = :status")
    boolean existsByRecursoIdAndDataAndStatus(@Param("recursoId") Long recursoId, 
                                            @Param("data") LocalDate data, 
                                            @Param("status") Agendamento.StatusAgendamento status);
    
    // Método para verificar se um profissional está ocupado em uma data específica
    @Query("SELECT COUNT(a) > 0 FROM Agendamento a WHERE a.profissional.id = :profissionalId AND a.data = :data AND a.status = :status")
    boolean existsByProfissionalIdAndDataAndStatus(@Param("profissionalId") Long profissionalId, 
                                                 @Param("data") LocalDate data, 
                                                 @Param("status") Agendamento.StatusAgendamento status);
}
