package br.com.agendamento.service;

import br.com.agendamento.dto.CadastroDTO;
import br.com.agendamento.dto.LoginDTO;
import br.com.agendamento.model.Empresa;
import br.com.agendamento.model.Usuario;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Transactional
    public Usuario cadastrarUsuario(CadastroDTO cadastroDTO) {
        // Verificar se email já existe
        if (usuarioRepository.existsByEmail(cadastroDTO.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }
        
        // Verificar se CNPJ já existe
        if (empresaRepository.existsByCnpj(cadastroDTO.getCnpj())) {
            throw new RuntimeException("CNPJ já cadastrado");
        }
        
        // Verificar se as senhas coincidem
        if (!cadastroDTO.getSenha().equals(cadastroDTO.getConfirmarSenha())) {
            throw new RuntimeException("As senhas não coincidem");
        }
        
        // Criar empresa
        Empresa empresa = new Empresa();
        empresa.setNome(cadastroDTO.getNomeEmpresa());
        empresa.setCnpj(cadastroDTO.getCnpj());
        empresa.setTelefone(cadastroDTO.getTelefone());
        empresa.setEndereco(cadastroDTO.getEndereco());
        empresa.setCidade(cadastroDTO.getCidade());
        empresa.setEstado(cadastroDTO.getEstado());
        empresa.setCep(cadastroDTO.getCep());
        empresa.setTipoNegocio(cadastroDTO.getTipoNegocio());
        
        empresa = empresaRepository.save(empresa);
        
        // Criar usuário
        Usuario usuario = new Usuario();
        usuario.setNome(cadastroDTO.getNome());
        usuario.setEmail(cadastroDTO.getEmail());
        usuario.setSenha(passwordEncoder.encode(cadastroDTO.getSenha()));
        usuario.setTipoUsuario(Usuario.TipoUsuario.ADMIN);
        usuario.setEmpresaId(empresa.getId());
        
        return usuarioRepository.save(usuario);
    }
    
    public Authentication autenticar(LoginDTO loginDTO) {
        System.out.println("Tentando autenticar usuário: " + loginDTO.getEmail());
        
        // Verificar se o usuário existe no banco
        var usuario = usuarioRepository.findByEmail(loginDTO.getEmail());
        System.out.println("Usuário encontrado no banco: " + (usuario.isPresent() ? "SIM" : "NÃO"));
        
        if (usuario.isPresent()) {
            System.out.println("Senha do banco: " + usuario.get().getSenha());
            System.out.println("Senha fornecida: " + loginDTO.getSenha());
            System.out.println("Senha codificada fornecida: " + passwordEncoder.encode(loginDTO.getSenha()));
            System.out.println("Senhas coincidem: " + passwordEncoder.matches(loginDTO.getSenha(), usuario.get().getSenha()));
        }
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getSenha())
            );
            
            System.out.println("Autenticação bem-sucedida para: " + loginDTO.getEmail());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            return authentication;
        } catch (Exception e) {
            System.out.println("Erro na autenticação: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    public Usuario getUsuarioAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        }
        return null;
    }
    
    public Long getEmpresaIdAtual() {
        Usuario usuario = getUsuarioAtual();
        return usuario != null ? usuario.getEmpresaId() : null;
    }
}
