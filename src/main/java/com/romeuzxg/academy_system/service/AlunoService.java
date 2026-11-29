package com.romeuzxg.academy_system.service;

import com.romeuzxg.academy_system.dto.request.AlunoRequest;
import com.romeuzxg.academy_system.dto.response.AlunoResponse;
import com.romeuzxg.academy_system.entity.Aluno;
import com.romeuzxg.academy_system.exceptions.IdNotFoundException;
import com.romeuzxg.academy_system.mapper.AlunoMapper;
import com.romeuzxg.academy_system.repository.AlunoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final PasswordEncoder passwordEncoder;

    public List<AlunoResponse> findAll() {
        return alunoRepository.findAll().stream()
                .map(AlunoMapper::toDTO)
                .toList();
    }

    public AlunoResponse findById(Long id) {
        Aluno aluno = alunoRepository.findById(id).orElseThrow(() -> new IdNotFoundException("ID Não existe"));
        return AlunoMapper.toDTO(aluno);
    }

    public AlunoResponse updateById(Long id, AlunoRequest req) {
        Aluno aluno = alunoRepository.findById(id).orElseThrow(() -> new IdNotFoundException("ID Não existe"));

        if (!aluno.getEmail().equals(req.email()) && alunoRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        aluno.setNome(req.nome());
        aluno.setSenha(passwordEncoder.encode(req.senha()));
        aluno.setEmail(req.email());
        aluno.setDataNascimento(req.dataNascimento());

        return AlunoMapper.toDTO(alunoRepository.save(aluno));
    }

    public void deleteById(Long id) {
        alunoRepository.deleteById(id);
    }

}
