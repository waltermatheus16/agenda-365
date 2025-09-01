package br.com.agendamento.service;

import br.com.agendamento.model.Usuario;
import br.com.agendamento.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("CustomUserDetailsService: Tentando carregar usuário: " + email);
        
        var usuario = usuarioRepository.findByEmailAndAtivoTrue(email);
        System.out.println("Usuário encontrado: " + (usuario.isPresent() ? "SIM" : "NÃO"));
        
        if (usuario.isPresent()) {
            System.out.println("Usuário carregado: " + usuario.get().getNome() + " - " + usuario.get().getEmail());
            System.out.println("Tipo de usuário: " + usuario.get().getTipoUsuario());
            System.out.println("Empresa ID: " + usuario.get().getEmpresaId());
        }
        
        return usuario.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
    }
}
