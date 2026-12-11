package com.colegio.practicas.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sinSesionRedirigeAlLogin() throws Exception {
        mockMvc.perform(get("/practicas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void elLoginConCredencialesDemoIniciaSesion() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "profesor@colegio.cl")
                        .param("password", "Profe1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername("profesor@colegio.cl"));
    }

    @Test
    @WithUserDetails("estudiante@colegio.cl")
    void elEstudianteNoPuedeEntrarAlModuloDeEmpresas() throws Exception {
        mockMvc.perform(get("/empresas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("profesor@colegio.cl")
    void elProfesorPuedeEntrarAlModuloDeEmpresas() throws Exception {
        mockMvc.perform(get("/empresas"))
                .andExpect(status().isOk());
    }
}
