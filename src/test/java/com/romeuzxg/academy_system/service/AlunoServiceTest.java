package com.romeuzxg.academy_system.service;

import com.romeuzxg.academy_system.dto.request.AlunoRequest;
import com.romeuzxg.academy_system.entity.Aluno;
import com.romeuzxg.academy_system.exceptions.IdNotFoundException;
import com.romeuzxg.academy_system.repository.AlunoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AlunoServiceTest {

    @Mock
    private AlunoRepository repository;

    private PasswordEncoder encoder;
    private AlunoService service;

    @BeforeEach
    void setup() {
        encoder = new BCryptPasswordEncoder();
        service = new AlunoService(repository, encoder);
    }

    @Test
    void buscarId_valido() {
        Aluno aluno = new Aluno();
        aluno.setId(1L);
        aluno.setNome("João");

        when(repository.findById(1L)).thenReturn(Optional.of(aluno));

        service.findById(1L);

        verify(repository, times(1)).findById(1L);
    }

    @Test
    void buscarId_invalido() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        IdNotFoundException ex = assertThrows(IdNotFoundException.class, () -> service.findById(99L));

        assertEquals("ID Não existe", ex.getMessage());
        verify(repository, times(1)).findById(99L);
    }

    @Test
    void atualizar_id() {
        LocalDate data = LocalDate.of(2005, 5, 21);
        Aluno aluno = new Aluno(1L, "joao", "joao@gmail.com", encoder.encode("12345"), data);

        when(repository.findById(1L)).thenReturn(Optional.of(aluno));
        when(repository.save(any(Aluno.class))).thenAnswer(inv -> inv.getArgument(0));

        AlunoRequest request = new AlunoRequest("Lorenzo", "joao@gmail.com", "12929219", LocalDate.of(2006, 5, 21));

        service.updateById(1L, request);

        ArgumentCaptor<Aluno> captor = ArgumentCaptor.forClass(Aluno.class);

        verify(repository, times(1)).save(captor.capture());

        Aluno value = captor.getValue();

        assertEquals("Lorenzo", value.getNome());
        assertEquals("joao@gmail.com", value.getEmail());
        assertTrue(encoder.matches("12929219", value.getSenha()));
        assertEquals(LocalDate.of(2006, 5, 21), value.getDataNascimento());
    }

    @Test
    void deleteById() {
        service.deleteById(1L);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);

        verify(repository, times(1)).deleteById(captor.capture());

        Long value = captor.getValue();

        assertEquals(1L, value);
    }

}
