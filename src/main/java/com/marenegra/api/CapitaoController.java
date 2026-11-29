package com.marenegra.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = {"http://localhost:3000", "https://mapamarenegra.vercel.app"})
public class CapitaoController {
    private final CapitaoRepository repositorio;

    public CapitaoController(CapitaoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @PostMapping("/saves")
    public Capitao salvar(@RequestBody Capitao dados) {
        Optional<Capitao> existente = repositorio.findByNome(dados.getNome());

        Capitao capitao;
        if (existente.isPresent()) {
            capitao = existente.get();
        } else {
            capitao = new Capitao();
            capitao.setNome(dados.getNome());
        }
        capitao.setVida(dados.getVida());
        capitao.setOuro(dados.getOuro());
        capitao.setBau(dados.getBau());

        return repositorio.save(capitao);
    }

    @GetMapping("/saves/{nome}")
    public ResponseEntity<Capitao> buscar(@PathVariable String nome) {
        Optional<Capitao> capitao = repositorio.findByNome(nome);

        if (capitao.isPresent()) {
            return ResponseEntity.ok(capitao.get());

        } else {
            return ResponseEntity.notFound().build();

        }
    }
    @GetMapping("/ranking")
    public List<Capitao> ranking() {
        return repositorio.findTop10ByOrderByOuroDesc();
    }
}
