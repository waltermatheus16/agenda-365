package br.com.agendamento.controller;

import br.com.agendamento.model.Servico;
import br.com.agendamento.repository.ServicoRepository;
import br.com.agendamento.repository.EmpresaRepository;
import br.com.agendamento.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/dashboard/servicos")
public class ServicoController {

    @Autowired
    private ServicoRepository servicoRepository;
    
    @Autowired
    private EmpresaRepository empresaRepository;
    
    @Autowired
    private AuthService authService;

    @GetMapping
    public String listarServicos(Model model) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            if (usuario != null && empresaId != null) {
                // Buscar informações da empresa para nomenclatura
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                
                // Filtrar serviços apenas da empresa do usuário logado
                var servicos = servicoRepository.findAll().stream()
                    .filter(servico -> servico.getEmpresaId() != null && servico.getEmpresaId().equals(empresaId))
                    .toList();
                
                model.addAttribute("servicos", servicos);
                model.addAttribute("usuario", usuario);
                model.addAttribute("empresa", empresa);
                return "dashboard/servicos";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/auth/login";
        }
    }

    @GetMapping("/novo")
    public String novoServico(Model model) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            if (usuario != null && empresaId != null) {
                // Buscar informações da empresa para nomenclatura
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                
                model.addAttribute("servico", new Servico());
                model.addAttribute("usuario", usuario);
                model.addAttribute("empresa", empresa);
                return "dashboard/servico-form";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            return "redirect:/auth/login";
        }
    }

    @PostMapping("/salvar")
    public String salvarServico(@ModelAttribute Servico servico, RedirectAttributes redirectAttributes) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId != null) {
                servico.setEmpresaId(empresaId);
                servicoRepository.save(servico);
                redirectAttributes.addFlashAttribute("sucesso", "Serviço salvo com sucesso!");
                return "redirect:/dashboard/servicos";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao salvar serviço: " + e.getMessage());
            return "redirect:/dashboard/servicos";
        }
    }

    @GetMapping("/editar/{id}")
    public String editarServico(@PathVariable Long id, Model model) {
        try {
            var usuario = authService.getUsuarioAtual();
            var empresaId = authService.getEmpresaIdAtual();
            
            if (usuario != null && empresaId != null) {
                // Buscar informações da empresa para nomenclatura
                var empresa = empresaRepository.findById(empresaId).orElse(null);
                
                var servico = servicoRepository.findById(id);
                if (servico.isPresent() && servico.get().getEmpresaId().equals(empresaId)) {
                    model.addAttribute("servico", servico.get());
                    model.addAttribute("usuario", usuario);
                    model.addAttribute("empresa", empresa);
                    return "dashboard/servico-form";
                } else {
                    return "redirect:/dashboard/servicos";
                }
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            return "redirect:/dashboard/servicos";
        }
    }

    @PostMapping("/excluir/{id}")
    public String excluirServico(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            var empresaId = authService.getEmpresaIdAtual();
            if (empresaId != null) {
                var servico = servicoRepository.findById(id);
                if (servico.isPresent() && servico.get().getEmpresaId().equals(empresaId)) {
                    servicoRepository.deleteById(id);
                    redirectAttributes.addFlashAttribute("sucesso", "Serviço excluído com sucesso!");
                } else {
                    redirectAttributes.addFlashAttribute("erro", "Serviço não encontrado!");
                }
                return "redirect:/dashboard/servicos";
            } else {
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao excluir serviço: " + e.getMessage());
            return "redirect:/dashboard/servicos";
        }
    }
}