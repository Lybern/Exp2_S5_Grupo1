package com.minimarket.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class RolTest {


    @Test
    void testConstructorConParametros() {
        // 1. Arrange: Preparamos los datos que le enviaremos al constructor
        Long idEsperado = 1L;
        String nombreEsperado = "ADMIN";
        Set<Usuario> usuariosEsperados = new HashSet<>(); 
        
        // 2. Act: Instanciamos el objeto usando el constructor a probar
        Rol rol = new Rol(idEsperado, nombreEsperado, usuariosEsperados);

        // 3. Assert: Verificamos mediante los getters que los datos se hayan asignado bien
        assertNotNull(rol, "El objeto Rol no debería ser nulo");
        assertEquals(idEsperado, rol.getId(), "El ID no se asignó correctamente en el constructor");
        assertEquals(nombreEsperado, rol.getNombre(), "El nombre no se asignó correctamente en el constructor");
        assertEquals(usuariosEsperados, rol.getUsuarios(), "El Set de usuarios no se asignó correctamente");
    }
}
