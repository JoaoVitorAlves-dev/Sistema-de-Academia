package com.romeuzxg.academy_system.service;

import com.romeuzxg.academy_system.dto.request.AlunoRequest;
import com.romeuzxg.academy_system.dto.response.AlunoResponse;
import com.romeuzxg.academy_system.entity.Aluno;
import com.romeuzxg.academy_system.exceptions.IdNotFoundException;
import com.romeuzxg.academy_system.repository.AlunoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AlunoServiceTest {

    @Mock
    private AlunoRepository repository;

    @InjectMocks
    private AlunoService service;

    @Test
    @DisplayName("Buscando por id valido")
    void findById_valido() {
        Aluno aluno = new Aluno();
        aluno.setId(1L);
        aluno.setNome("joao");

        when(repository.findById(1L)).thenReturn(Optional.of(aluno));

        AlunoResponse achado = service.findById(1L);

        assertNotNull(aluno);
        assertNotNull(achado);
        assertEquals("joao", aluno.getNome());
        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("Buscando por id valido")
    void findById_invalido() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IdNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void updateById_valido() {
        Aluno aluno = new Aluno();
        aluno.setId(1L);
        aluno.setNome("joao");

        LocalDate nascimento = LocalDate.of(2000, 5, 12);
        AlunoRequest req = new AlunoRequest("JOAO", "ytmar43@gmail.com", "1234", nascimento);

        when(repository.findById(1L)).thenReturn(Optional.of(aluno));
        when(repository.save(any(Aluno.class))).thenAnswer(inv -> inv.getArgument(0));

        AlunoResponse a = service.updateById(1L, req);

        assertEquals("JOAO", a.nome());
        assertEquals("ytmar43@gmail.com", a.email());
        assertEquals(LocalDate.now(), a.dataNascimento());

        ArgumentCaptor<Aluno> captor = ArgumentCaptor.forClass(Aluno.class);
        verify(repository).save(captor.capture());
        assertEquals("JOAO", captor.getValue().getNome());
        assertEquals("ytmar43@gmail.com", captor.getValue().getEmail());
    }

}
