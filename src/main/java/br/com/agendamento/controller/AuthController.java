package br.com.agendamento.controller;

import br.com.agendamento.dto.CadastroDTO;
import br.com.agendamento.dto.LoginDTO;
import br.com.agendamento.service.AuthService;
import br.com.agendamento.repository.UsuarioRepository;
import br.com.agendamento.repository.EmpresaRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("loginDTO", new LoginDTO());
        return "auth/login";
    }
    

    
    @GetMapping("/cadastro")
    public String cadastroPage(Model model) {
        model.addAttribute("cadastroDTO", new CadastroDTO());
        return "auth/cadastro";
    }
    
    @PostMapping("/cadastro")
    public String cadastro(@Valid @ModelAttribute CadastroDTO cadastroDTO, 
                          BindingResult result, 
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/cadastro";
        }
        
        try {
            authService.cadastrarUsuario(cadastroDTO);
            redirectAttributes.addFlashAttribute("success", "Cadastro realizado com sucesso! Faça login para continuar.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/cadastro";
        }
    }
    
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/";
    }
    
    @GetMapping("/test")
    @ResponseBody
    public String test() {
        try {
            System.out.println("=== TESTE DO BANCO ===");
            
            var usuarios = usuarioRepository.findAll();
            System.out.println("Total de usuários: " + usuarios.size());
            
            var empresas = empresaRepository.findAll();
            System.out.println("Total de empresas: " + empresas.size());
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== TESTE DO BANCO ===\n");
            sb.append("Total de usuários: ").append(usuarios.size()).append("\n");
            sb.append("Total de empresas: ").append(empresas.size()).append("\n\n");
            
            sb.append("=== USUÁRIOS ===\n");
            for (var usuario : usuarios) {
                sb.append("- ").append(usuario.getNome())
                  .append(" (").append(usuario.getEmail()).append(")")
                  .append(" - Empresa ID: ").append(usuario.getEmpresaId())
                  .append(" - Tipo: ").append(usuario.getEmail())
                  .append("\n");
            }
            
            sb.append("\n=== EMPRESAS ===\n");
            for (var empresa : empresas) {
                sb.append("- ").append(empresa.getNome())
                  .append(" (").append(empresa.getCnpj()).append(")")
                  .append("\n");
            }
            
            System.out.println("Teste concluído com sucesso");
            return sb.toString();
        } catch (Exception e) {
            System.out.println("ERRO NO TESTE: " + e.getMessage());
            e.printStackTrace();
            return "ERRO: " + e.getMessage() + "\n" + e.getStackTrace()[0];
        }
    }
}
