package br.com.agendamento.config;

import br.com.agendamento.model.*;
import br.com.agendamento.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ProfissionalRepository profissionalRepository;
    
    @Autowired
    private ServicoRepository servicoRepository;
    
    @Autowired
    private RecursoRepository recursoRepository;
    
    @Autowired
    private AgendamentoRepository agendamentoRepository;
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== INICIALIZANDO DADOS ===");
        
        // Verificar se já existem dados
        if (usuarioRepository.count() > 0) {
            System.out.println("Dados já existem no banco. Total de usuários: " + usuarioRepository.count());
            return;
        }
        
        System.out.println("Criando dados iniciais...");
        
        // Criar empresas
        Empresa empresa1 = new Empresa();
        empresa1.setNome("Barbearia Silva");
        empresa1.setCnpj("12.345.678/0001-90");
        empresa1.setTelefone("11999998888");
        empresa1.setEndereco("Rua das Flores, 123");
        empresa1.setCidade("São Paulo");
        empresa1.setEstado("SP");
        empresa1.setCep("01234-567");
        empresa1 = empresaRepository.save(empresa1);
        
        Empresa empresa2 = new Empresa();
        empresa2.setNome("Quadra Esportiva Central");
        empresa2.setCnpj("98.765.432/0001-10");
        empresa2.setTelefone("11988887777");
        empresa2.setEndereco("Av. dos Esportes, 456");
        empresa2.setCidade("São Paulo");
        empresa2.setEstado("SP");
        empresa2.setCep("04567-890");
        empresa2 = empresaRepository.save(empresa2);
        
        Empresa empresa3 = new Empresa();
        empresa3.setNome("Oficina Mecânica Santos");
        empresa3.setCnpj("11.222.333/0001-44");
        empresa3.setTelefone("11977776666");
        empresa3.setEndereco("Rua das Máquinas, 789");
        empresa3.setCidade("São Paulo");
        empresa3.setEstado("SP");
        empresa3.setCep("07890-123");
        empresa3 = empresaRepository.save(empresa3);
        
        // Criar usuários
        String senhaEncoded = passwordEncoder.encode("123456");
        
        Usuario usuario1 = new Usuario();
        usuario1.setNome("Admin Silva");
        usuario1.setEmail("admin@barbearia.com");
        usuario1.setSenha(senhaEncoded);
        usuario1.setTipoUsuario(Usuario.TipoUsuario.ADMIN);
        usuario1.setEmpresaId(empresa1.getId());
        usuarioRepository.save(usuario1);
        
        Usuario usuario2 = new Usuario();
        usuario2.setNome("Admin Central");
        usuario2.setEmail("admin@quadra.com");
        usuario2.setSenha(senhaEncoded);
        usuario2.setTipoUsuario(Usuario.TipoUsuario.ADMIN);
        usuario2.setEmpresaId(empresa2.getId());
        usuarioRepository.save(usuario2);
        
        Usuario usuario3 = new Usuario();
        usuario3.setNome("Admin Santos");
        usuario3.setEmail("admin@oficina.com");
        usuario3.setSenha(senhaEncoded);
        usuario3.setTipoUsuario(Usuario.TipoUsuario.ADMIN);
        usuario3.setEmpresaId(empresa3.getId());
        usuarioRepository.save(usuario3);
        
        // Criar clientes para Barbearia Silva
        var cliente1 = new Cliente();
        cliente1.setNome("João da Silva");
        cliente1.setTelefone("11999998888");
        cliente1.setEmail("joao@gmail.com");
        cliente1.setEmpresaId(empresa1.getId());
        
        var cliente2 = new Cliente();
        cliente2.setNome("Maria Oliveira");
        cliente2.setTelefone("11988887777");
        cliente2.setEmail("maria@gmail.com");
        cliente2.setEmpresaId(empresa1.getId());
        
        // Criar clientes para Quadra Esportiva
        var cliente3 = new Cliente();
        cliente3.setNome("Pedro Santos");
        cliente3.setTelefone("11977776666");
        cliente3.setEmail("pedro@gmail.com");
        cliente3.setEmpresaId(empresa2.getId());
        
        var cliente4 = new Cliente();
        cliente4.setNome("Ana Costa");
        cliente4.setTelefone("11966665555");
        cliente4.setEmail("ana@gmail.com");
        cliente4.setEmpresaId(empresa2.getId());
        
        // Criar clientes para Oficina Mecânica
        var cliente5 = new Cliente();
        cliente5.setNome("Carlos Ferreira");
        cliente5.setTelefone("11955443322");
        cliente5.setEmail("carlos@gmail.com");
        cliente5.setEmpresaId(empresa3.getId());
        
        var cliente6 = new Cliente();
        cliente6.setNome("Lucia Mendes");
        cliente6.setTelefone("11944332211");
        cliente6.setEmail("lucia@gmail.com");
        cliente6.setEmpresaId(empresa3.getId());
        
        // Salvar clientes
        clienteRepository.save(cliente1);
        clienteRepository.save(cliente2);
        clienteRepository.save(cliente3);
        clienteRepository.save(cliente4);
        clienteRepository.save(cliente5);
        clienteRepository.save(cliente6);
        
        // Criar profissionais para Barbearia Silva
        var prof1 = new Profissional();
        prof1.setNome("Carlos Souza");
        prof1.setEmpresaId(empresa1.getId());
        prof1.setDescricao("Barbeiro experiente com 10 anos de experiência");
        prof1.setAtivo(true);
        prof1.setEspecialidade("BARBEIRO");
        
        var prof2 = new Profissional();
        prof2.setNome("Fernanda Lima");
        prof2.setEmpresaId(empresa1.getId());
        prof2.setDescricao("Cabeleireira especializada em cortes modernos");
        prof2.setAtivo(true);
        prof2.setEspecialidade("CABELEIREIRO");
        
        // Não precisamos de profissionais para quadras esportivas
        // Elas usam recursos (quadras) em vez de profissionais
        
        // Criar profissionais para Oficina Mecânica
        var prof4 = new Profissional();
        prof4.setNome("Juliana Pereira");
        prof4.setEmpresaId(empresa3.getId());
        prof4.setDescricao("Manicure e pedicure profissional");
        prof4.setAtivo(true);
        prof4.setEspecialidade("MANICURE");
        
        // Salvar profissionais
        profissionalRepository.save(prof1);
        profissionalRepository.save(prof2);
        profissionalRepository.save(prof4);
        
        // Criar recursos para Barbearia Silva
        var recursoBarbearia1 = new Recurso("Cadeira 1", "CADEIRA", "Cadeira profissional para corte de cabelo", 1, empresa1.getId());
        var recursoBarbearia2 = new Recurso("Cadeira 2", "CADEIRA", "Cadeira profissional para barba", 1, empresa1.getId());
        
        // Criar recursos para Quadra Esportiva (Sistema Profissional)
        var recursoQuadra1 = new Recurso("Quadra 1 - Futebol Society", "FUTEBOL_SOCIETY", "Quadra oficial de futebol society com grama sintética profissional", 14, empresa2.getId());
        var recursoQuadra2 = new Recurso("Quadra 2 - Futebol Society", "FUTEBOL_SOCIETY", "Quadra oficial de futebol society com grama sintética profissional", 14, empresa2.getId());
        var recursoQuadra3 = new Recurso("Quadra 3 - Futebol Society", "FUTEBOL_SOCIETY", "Quadra oficial de futebol society com grama sintética profissional", 14, empresa2.getId());
        var recursoQuadra4 = new Recurso("Quadra 4 - Futebol Society", "FUTEBOL_SOCIETY", "Quadra oficial de futebol society com grama sintética profissional", 14, empresa2.getId());
        
        // Criar recursos para Oficina Mecânica
        var recursoOficina1 = new Recurso("Bancada 1", "BANCADA", "Bancada de trabalho para manutenção", 2, empresa3.getId());
        var recursoOficina2 = new Recurso("Bancada 2", "BANCADA", "Bancada de trabalho para troca de óleo", 2, empresa3.getId());
        
        // Salvar recursos
        recursoRepository.save(recursoBarbearia1);
        recursoRepository.save(recursoBarbearia2);
        recursoRepository.save(recursoQuadra1);
        recursoRepository.save(recursoQuadra2);
        recursoRepository.save(recursoQuadra3);
        recursoRepository.save(recursoQuadra4);
        recursoRepository.save(recursoOficina1);
        recursoRepository.save(recursoOficina2);
        
        // Criar serviços para Barbearia Silva
        var servBarbearia1 = new Servico();
        servBarbearia1.setNome("Corte de Cabelo");
        servBarbearia1.setDuracaoEmMinutos(30);
        servBarbearia1.setPreco(new BigDecimal("40.00"));
        servBarbearia1.setEmpresaId(empresa1.getId());
        servBarbearia1.setRecursoId(recursoBarbearia1.getId());
        
        var servBarbearia2 = new Servico();
        servBarbearia2.setNome("Barba");
        servBarbearia2.setDuracaoEmMinutos(20);
        servBarbearia2.setPreco(new BigDecimal("25.00"));
        servBarbearia2.setEmpresaId(empresa1.getId());
        servBarbearia2.setRecursoId(recursoBarbearia2.getId());
        
        var servBarbearia3 = new Servico();
        servBarbearia3.setNome("Corte + Barba");
        servBarbearia3.setDuracaoEmMinutos(45);
        servBarbearia3.setPreco(new BigDecimal("60.00"));
        servBarbearia3.setEmpresaId(empresa1.getId());
        servBarbearia3.setRecursoId(recursoBarbearia1.getId());
        
        // Criar serviços para Quadra Esportiva (Sistema Profissional)
        var servQuadra1 = new Servico();
        servQuadra1.setNome("Aluguel Quadra 1 - Futebol Society");
        servQuadra1.setDuracaoEmMinutos(60);
        servQuadra1.setPreco(new BigDecimal("80.00"));
        servQuadra1.setEmpresaId(empresa2.getId());
        servQuadra1.setRecursoId(recursoQuadra1.getId());
        
        var servQuadra2 = new Servico();
        servQuadra2.setNome("Aluguel Quadra 2 - Futebol Society");
        servQuadra2.setDuracaoEmMinutos(60);
        servQuadra2.setPreco(new BigDecimal("80.00"));
        servQuadra2.setEmpresaId(empresa2.getId());
        servQuadra2.setRecursoId(recursoQuadra2.getId());
        
        var servQuadra3 = new Servico();
        servQuadra3.setNome("Aluguel Quadra 3 - Futebol Society");
        servQuadra3.setDuracaoEmMinutos(60);
        servQuadra3.setPreco(new BigDecimal("80.00"));
        servQuadra3.setEmpresaId(empresa2.getId());
        servQuadra3.setRecursoId(recursoQuadra3.getId());
        
        var servQuadra4 = new Servico();
        servQuadra4.setNome("Aluguel Quadra 4 - Futebol Society");
        servQuadra4.setDuracaoEmMinutos(60);
        servQuadra4.setPreco(new BigDecimal("80.00"));
        servQuadra4.setEmpresaId(empresa2.getId());
        servQuadra4.setRecursoId(recursoQuadra4.getId());
        
        // Criar serviços para Oficina Mecânica
        var servOficina1 = new Servico();
        servOficina1.setNome("Manutenção de Motor");
        servOficina1.setDuracaoEmMinutos(120);
        servOficina1.setPreco(new BigDecimal("200.00"));
        servOficina1.setEmpresaId(empresa3.getId());
        servOficina1.setRecursoId(recursoOficina1.getId());
        
        var servOficina2 = new Servico();
        servOficina2.setNome("Troca de Óleo");
        servOficina2.setDuracaoEmMinutos(30);
        servOficina2.setPreco(new BigDecimal("80.00"));
        servOficina2.setEmpresaId(empresa3.getId());
        servOficina2.setRecursoId(recursoOficina2.getId());
        
        var servOficina3 = new Servico();
        servOficina3.setNome("Alinhamento e Balanceamento");
        servOficina3.setDuracaoEmMinutos(60);
        servOficina3.setPreco(new BigDecimal("120.00"));
        servOficina3.setEmpresaId(empresa3.getId());
        servOficina3.setRecursoId(recursoOficina1.getId());
        
        // Salvar serviços
        servicoRepository.save(servBarbearia1);
        servicoRepository.save(servBarbearia2);
        servicoRepository.save(servBarbearia3);
        servicoRepository.save(servQuadra1);
        servicoRepository.save(servQuadra2);
        servicoRepository.save(servQuadra3);
        servicoRepository.save(servQuadra4);
        servicoRepository.save(servOficina1);
        servicoRepository.save(servOficina2);
        servicoRepository.save(servOficina3);
        
        // Criar agendamentos para hoje
        var hoje = LocalDate.now();
        
        // Agendamentos para Barbearia Silva
        var agend1 = new Agendamento();
        agend1.setCliente(cliente1);
        agend1.setProfissional(prof1);
        agend1.setServico(servBarbearia1); // Corte de Cabelo
        agend1.setData(hoje);
        agend1.setHora(LocalTime.of(9, 0));
        agend1.setStatus(Agendamento.StatusAgendamento.AGENDADO);
        agend1.setEmpresaId(empresa1.getId());
        agendamentoRepository.save(agend1);
        
        var agend2 = new Agendamento();
        agend2.setCliente(cliente2);
        agend2.setProfissional(prof1);
        agend2.setServico(servBarbearia3); // Corte + Barba
        agend2.setData(hoje);
        agend2.setHora(LocalTime.of(10, 30));
        agend2.setStatus(Agendamento.StatusAgendamento.CONCLUIDO);
        agend2.setEmpresaId(empresa1.getId());
        agendamentoRepository.save(agend2);
        
        // Agendamentos para Quadra Esportiva (usando recursos)
        var agend3 = new Agendamento();
        agend3.setCliente(cliente3);
        agend3.setRecurso(recursoQuadra1);
        agend3.setServico(servQuadra1); // Quadra 1 - Futebol Society
        agend3.setData(hoje);
        agend3.setHora(LocalTime.of(14, 0));
        agend3.setStatus(Agendamento.StatusAgendamento.AGENDADO);
        agend3.setEmpresaId(empresa2.getId());
        agendamentoRepository.save(agend3);
        
        var agend4 = new Agendamento();
        agend4.setCliente(cliente4);
        agend4.setRecurso(recursoQuadra2);
        agend4.setServico(servQuadra2); // Quadra 2 - Futebol Society
        agend4.setData(hoje);
        agend4.setHora(LocalTime.of(16, 0));
        agend4.setStatus(Agendamento.StatusAgendamento.AGENDADO);
        agend4.setEmpresaId(empresa2.getId());
        agendamentoRepository.save(agend4);
        
        var agend7 = new Agendamento();
        agend7.setCliente(cliente3);
        agend7.setRecurso(recursoQuadra3);
        agend7.setServico(servQuadra3); // Quadra 3 - Futebol Society
        agend7.setData(hoje);
        agend7.setHora(LocalTime.of(18, 0));
        agend7.setStatus(Agendamento.StatusAgendamento.AGENDADO);
        agend7.setEmpresaId(empresa2.getId());
        agendamentoRepository.save(agend7);
        
        // Agendamentos para Oficina Mecânica
        var agend5 = new Agendamento();
        agend5.setCliente(cliente5);
        agend5.setProfissional(prof4);
        agend5.setServico(servOficina1); // Manutenção de Motor
        agend5.setData(hoje);
        agend5.setHora(LocalTime.of(8, 0));
        agend5.setStatus(Agendamento.StatusAgendamento.CONCLUIDO);
        agend5.setEmpresaId(empresa3.getId());
        agendamentoRepository.save(agend5);
        
        var agend6 = new Agendamento();
        agend6.setCliente(cliente6);
        agend6.setProfissional(prof4);
        agend6.setServico(servOficina2); // Troca de Óleo
        agend6.setData(hoje);
        agend6.setHora(LocalTime.of(11, 0));
        agend6.setStatus(Agendamento.StatusAgendamento.AGENDADO);
        agend6.setEmpresaId(empresa3.getId());
        agendamentoRepository.save(agend6);
        
        System.out.println("=== DADOS INICIALIZADOS ===");
        System.out.println("Total de empresas: " + empresaRepository.count());
        System.out.println("Total de usuários: " + usuarioRepository.count());
        System.out.println("Total de clientes: " + clienteRepository.count());
        System.out.println("Total de profissionais: " + profissionalRepository.count());
        System.out.println("Total de recursos: " + recursoRepository.count());
        System.out.println("Total de serviços: " + servicoRepository.count());
        System.out.println("Total de agendamentos: " + agendamentoRepository.count());
        
        // Verificar se os usuários foram criados corretamente
        var usuarios = usuarioRepository.findAll();
        for (var usuario : usuarios) {
            System.out.println("Usuário: " + usuario.getEmail() + " - " + usuario.getNome());
        }
    }
}
