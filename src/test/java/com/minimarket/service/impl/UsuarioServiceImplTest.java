package com.minimarket.service.impl;

import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuario;
    private List<Usuario> listaUsuarios;
    private Optional<Usuario> optionalUsuario;
    private Optional<Usuario> optionalVacio;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("testuser");

        listaUsuarios = List.of(usuario);
        optionalUsuario = Optional.of(usuario);
        optionalVacio = Optional.empty();
    }

    @Test
    void findAll_debeRetornarListaDeUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(listaUsuarios);
        
        List<Usuario> result = usuarioService.findAll();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername()); 
        verify(usuarioRepository, times(1)).findAll();
    }

    @Test
    void findAll_debeRetornarListaVaciaCuandoNoHayUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(List.of());
        
        List<Usuario> result = usuarioService.findAll();
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(usuarioRepository, times(1)).findAll();
    }

    @Test
    void findById_debeRetornarUsuarioCuandoIdExiste() {
        when(usuarioRepository.findById(1L)).thenReturn(optionalUsuario);
        
        Optional<Usuario> result = usuarioService.findById(1L);
        
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("testuser", result.get().getUsername()); 
        verify(usuarioRepository, times(1)).findById(1L);
    }

    @Test
    void findById_debeRetornarOptionalVacioCuandoIdNoExiste() {
        when(usuarioRepository.findById(99L)).thenReturn(optionalVacio);
        
        Optional<Usuario> result = usuarioService.findById(99L);
        
        assertFalse(result.isPresent());
        verify(usuarioRepository, times(1)).findById(99L);
    }

    @Test
    void findByUsername_debeRetornarUsuarioCuandoUsernameExiste() {
        when(usuarioRepository.findByUsername("testuser")).thenReturn(optionalUsuario);
        
        Optional<Usuario> result = usuarioService.findByUsername("testuser");
        
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("testuser", result.get().getUsername());
        verify(usuarioRepository, times(1)).findByUsername("testuser");
    }

    @Test
    void findByUsername_debeRetornarOptionalVacioCuandoUsernameNoExiste() {
        when(usuarioRepository.findByUsername("nonexistent")).thenReturn(optionalVacio);
        
        Optional<Usuario> result = usuarioService.findByUsername("nonexistent");
        
        assertFalse(result.isPresent());
        verify(usuarioRepository, times(1)).findByUsername("nonexistent");
    }

    @Test
    void save_debeGuardarYRetornarUsuario() {
        when(usuarioRepository.save(usuario)).thenReturn(usuario);
        
        Usuario result = usuarioService.save(usuario);
        
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUsername()); 
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void deleteById_debeEliminarCuandoIdExiste() {
        doNothing().when(usuarioRepository).deleteById(1L);
        
        usuarioService.deleteById(1L);
        
        verify(usuarioRepository, times(1)).deleteById(1L);
    }
}