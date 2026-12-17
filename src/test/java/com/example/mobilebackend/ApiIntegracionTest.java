package com.example.mobilebackend;

import com.example.mobilebackend.model.Usuario;
import com.example.mobilebackend.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Recorre la API por HTTP con H2 en memoria. Cada prueba crea sus propios datos
 * (correos y nombres únicos) para no depender de las demás.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegracionTest {

    // 15/03/2027 a medianoche UTC (la misma fecha de las pruebas de la app).
    private static final long FECHA_EVENTO = 1_805_068_800_000L;
    private static final long DIA = 24L * 60 * 60 * 1000;

    @Autowired
    private MockMvc mvc;

    // Solo para desactivar cuentas: la API no tiene un endpoint para eso.
    @Autowired
    private UsuarioRepository usuarioRepository;

    // ---------- Autenticación ----------

    @Test
    void registroCreaVendedorYLoginFunciona() throws Exception {
        String email = unico("ana") + "@ejemplo.cl";
        enviar(post("/api/auth/registro"), registro("Ana Pérez", "  " + email.toUpperCase() + " ", "clave1234"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("VENDEDOR"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        enviar(post("/api/auth/login"), login(email, "clave1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Pérez"));
        enviar(post("/api/auth/login"), login(email, "otraClave"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
        enviar(post("/api/auth/registro"), registro("Otra", email, "clave1234"))
                .andExpect(status().isConflict());
    }

    @Test
    void registroConDatosInvalidosDevuelveErrorPorCampo() throws Exception {
        enviar(post("/api/auth/registro"), registro("", "no-es-correo", "123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("Ingresa tu nombre"))
                .andExpect(jsonPath("$.errores.email").value("Ingresa un correo válido"))
                .andExpect(jsonPath("$.errores.password").value("Usa al menos 8 caracteres"));
    }

    // ---------- Organizaciones, contactos y eventos ----------

    @Test
    void organizacionValidaTipoYSitioWeb() throws Exception {
        enviar(post("/api/organizaciones"), """
                {"nombre":"X","tipo":"Inventado","rubro":"r","comuna":"c","region":"r","sitioWeb":"no valido"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.tipo").value("Selecciona un tipo válido"))
                .andExpect(jsonPath("$.errores.sitioWeb").exists());
    }

    @Test
    void noSeEliminaOrganizacionConContactosNiEventoConOportunidades() throws Exception {
        long org = crearOrganizacion(unico("Org"));
        long contacto = crearContacto(org, "Laura Soto");
        long evento = crearEvento(org, FECHA_EVENTO);
        long oportunidad = crearOportunidad(evento, null, "Stand dental");

        mvc.perform(delete("/api/organizaciones/" + org)).andExpect(status().isConflict());
        mvc.perform(delete("/api/eventos/" + evento))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No se puede eliminar: el evento tiene oportunidades asociadas"));

        // Al eliminar la oportunidad (y su historial) y el contacto, ya se pueden eliminar evento y organización.
        mvc.perform(delete("/api/oportunidades/" + oportunidad)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/eventos/" + evento)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/contactos/" + contacto)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/organizaciones/" + org)).andExpect(status().isNoContent());
        mvc.perform(get("/api/organizaciones/" + org)).andExpect(status().isNotFound());
    }

    @Test
    void contactoValidaTelefonoYOrganizacion() throws Exception {
        enviar(post("/api/contactos"), """
                {"nombre":"Pedro","organizacionId":999999,"cargo":"Jefe","area":"Marketing",
                 "telefono":"123","medioPreferente":"Correo","estado":"Contactado"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.organizacionId").value("La organización seleccionada no existe"))
                .andExpect(jsonPath("$.errores.telefono").value("El teléfono debe tener entre 8 y 12 dígitos"));
    }

    @Test
    void eventoValidaHorarioYSeFiltraPorFecha() throws Exception {
        long org = crearOrganizacion(unico("Org"));
        enviar(post("/api/eventos"), evento(org, FECHA_EVENTO, 600, 540))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.horaTermino").value("Debe ser posterior a la hora de inicio"));

        crearEvento(org, FECHA_EVENTO);
        crearEvento(org, FECHA_EVENTO + 20 * DIA);
        mvc.perform(get("/api/eventos").param("organizacionId", "" + org)
                        .param("desde", "" + FECHA_EVENTO).param("hasta", "" + (FECHA_EVENTO + 7 * DIA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/organizaciones/" + org + "/eventos"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].organizacionNombre").exists());
    }

    // ---------- Oportunidades ----------

    @Test
    void oportunidadSinEventoOConValoresFueraDeLaListaNoSeGuarda() throws Exception {
        enviar(post("/api/oportunidades"), """
                {"nombre":"Sin evento","tipo":"Feria empresarial","descripcion":"d","fuente":"f",
                 "prioridad":"Alta","potencial":"Alto"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.eventoId").value("Selecciona el evento de la oportunidad"));

        long evento = crearEvento(crearOrganizacion(unico("Org")), FECHA_EVENTO);
        enviar(post("/api/oportunidades"), """
                {"nombre":"Mala","tipo":"Otro","descripcion":"d","fuente":"f",
                 "prioridad":"Urgente","potencial":"Alto","eventoId":%d}
                """.formatted(evento))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.tipo").value("Selecciona un tipo válido"))
                .andExpect(jsonPath("$.errores.prioridad").value("Selecciona una prioridad válida"));
    }

    @Test
    void oportunidadSeCreaConDetalleYSeFiltra() throws Exception {
        String nombreOrg = unico("Municipalidad");
        long org = crearOrganizacion(nombreOrg);
        long usuario = registrar(unico("resp"));
        long evento = crearEvento(org, FECHA_EVENTO);
        long eventoLejano = crearEvento(org, FECHA_EVENTO + 40 * DIA);

        mvc.perform(get("/api/oportunidades/" + crearOportunidad(evento, usuario, "Stand dental")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Evento identificado"))
                .andExpect(jsonPath("$.organizacionNombre").value(nombreOrg))
                .andExpect(jsonPath("$.eventoFecha").value(FECHA_EVENTO))
                .andExpect(jsonPath("$.responsableNombre").value("Usuario de prueba"))
                .andExpect(jsonPath("$.fechaDeteccion").isNumber());
        crearOportunidad(eventoLejano, null, "Stand veterinario");

        mvc.perform(get("/api/oportunidades").param("organizacionId", "" + org).param("texto", "  DENTAL "))
                .andExpect(jsonPath("$[*].nombre", contains("Stand dental")));
        mvc.perform(get("/api/oportunidades").param("organizacionId", "" + org)
                        .param("desde", "" + FECHA_EVENTO).param("hasta", "" + (FECHA_EVENTO + 30 * DIA)))
                .andExpect(jsonPath("$[*].nombre", contains("Stand dental")));
        mvc.perform(get("/api/oportunidades").param("organizacionId", "" + org).param("responsableId", "" + usuario))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/oportunidades").param("organizacionId", "" + org))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void cambiarElEstadoDejaRegistroEnElHistorial() throws Exception {
        long usuario = registrar(unico("vend"));
        long evento = crearEvento(crearOrganizacion(unico("Org")), FECHA_EVENTO);
        long id = crearOportunidad(evento, usuario, "Stand dental");

        enviar(put("/api/oportunidades/" + id).header("X-Usuario-Id", usuario),
                oportunidad(evento, usuario, "Stand dental", "Contacto realizado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Contacto realizado"));

        mvc.perform(get("/api/oportunidades/" + id + "/seguimientos"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].tipoAccion").value("Cambio de estado"))
                .andExpect(jsonPath("$[0].resultado").value("Evento identificado → Contacto realizado"))
                .andExpect(jsonPath("$[0].usuarioNombre").value("Usuario de prueba"));

        // Al eliminar la oportunidad, su historial se elimina con ella (ON DELETE CASCADE).
        mvc.perform(delete("/api/oportunidades/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/oportunidades/" + id + "/seguimientos")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/eventos/" + evento)).andExpect(status().isNoContent());
    }

    @Test
    void elEncargadoSePuedeCambiarPorOtroUsuarioActivo() throws Exception {
        long ana = registrar(unico("ana"));
        long luis = crear("/api/auth/registro", registro("Luis Rojas", unico("luis") + "@ejemplo.cl", "clave1234"));
        long evento = crearEvento(crearOrganizacion(unico("Org")), FECHA_EVENTO);
        long id = crearOportunidad(evento, ana, "Stand dental");

        enviar(put("/api/oportunidades/" + id).header("X-Usuario-Id", ana),
                oportunidad(evento, luis, "Stand dental", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responsableId").value(luis))
                .andExpect(jsonPath("$.responsableNombre").value("Luis Rojas"));

        enviar(put("/api/oportunidades/" + id), oportunidad(evento, 999_999L, "Stand dental", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.responsableId").value("El responsable seleccionado no existe"));

        // Una cuenta inactiva no se puede asignar...
        Usuario inactivo = usuarioRepository.findById(ana).orElseThrow();
        inactivo.setActivo(false);
        usuarioRepository.save(inactivo);
        enviar(put("/api/oportunidades/" + id), oportunidad(evento, ana, "Stand dental", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.responsableId").value("El responsable seleccionado tiene la cuenta inactiva"));

        // ...pero si ya era el encargado, la oportunidad se puede seguir editando sin cambiarlo.
        Usuario luisInactivo = usuarioRepository.findById(luis).orElseThrow();
        luisInactivo.setActivo(false);
        usuarioRepository.save(luisInactivo);
        enviar(put("/api/oportunidades/" + id), oportunidad(evento, luis, "Stand dental renovado", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responsableId").value(luis));
    }

    // ---------- Seguimientos ----------

    @Test
    void registrarAccionConCambioDeEstadoYContacto() throws Exception {
        long usuario = registrar(unico("vend"));
        long org = crearOrganizacion(unico("Org"));
        long contacto = crearContacto(org, "Laura Soto");
        long otroContacto = crearContacto(crearOrganizacion(unico("Otra")), "Pedro Rojas");
        long id = crearOportunidad(crearEvento(org, FECHA_EVENTO), usuario, "Stand dental");
        long ahora = FECHA_EVENTO + 630 * 60_000L; // 15/03/2027 10:30

        // Un contacto de otra organización no se acepta.
        enviar(post("/api/oportunidades/" + id + "/seguimientos"), accion(usuario, otroContacto, ahora, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contactoId").value("El contacto no pertenece a la organización del evento"));

        enviar(post("/api/oportunidades/" + id + "/seguimientos"), accion(usuario, contacto, ahora, "Propuesta enviada"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contactoNombre").value("Laura Soto"))
                .andExpect(jsonPath("$.resultado").value("Se envió la propuesta por correo."));

        mvc.perform(get("/api/oportunidades/" + id)).andExpect(jsonPath("$.estado").value("Propuesta enviada"));
        // También aparecen en la lista completa que usa la app para sincronizar.
        mvc.perform(get("/api/seguimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.oportunidadId == " + id + ")]", hasSize(2)));
        // Lo más reciente primero: el cambio de estado (misma hora, id mayor) y luego la acción.
        mvc.perform(get("/api/oportunidades/" + id + "/seguimientos"))
                .andExpect(jsonPath("$[*].tipoAccion", contains("Cambio de estado", "Envío de propuesta")));

        // Si se elimina el contacto, la acción queda sin contacto.
        mvc.perform(delete("/api/contactos/" + contacto)).andExpect(status().isNoContent());
        mvc.perform(get("/api/oportunidades/" + id + "/seguimientos"))
                .andExpect(jsonPath("$[1].contactoId").value(nullValue()));
    }

    @Test
    void proximaAccionNecesitaFechaQueNoSeaAnterior() throws Exception {
        long id = crearOportunidad(crearEvento(crearOrganizacion(unico("Org")), FECHA_EVENTO), null, "Stand");
        long ahora = FECHA_EVENTO + 630 * 60_000L;
        enviar(post("/api/oportunidades/" + id + "/seguimientos"), """
                {"tipoAccion":"Llamada","fechaHora":%d,"resultado":"ok","proximaAccion":"Seguimiento"}
                """.formatted(ahora))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.fechaProximoSeguimiento").value("Indica la fecha del próximo seguimiento"));
        enviar(post("/api/oportunidades/" + id + "/seguimientos"), """
                {"tipoAccion":"Llamada","fechaHora":%d,"resultado":"ok","proximaAccion":"Seguimiento",
                 "fechaProximoSeguimiento":%d}
                """.formatted(ahora, FECHA_EVENTO - DIA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.fechaProximoSeguimiento").value("Debe ser igual o posterior a la fecha de la acción"));
        mvc.perform(get("/api/oportunidades/999999/seguimientos")).andExpect(status().isNotFound());
    }

    // ---------- Ayudantes ----------

    private ResultActions enviar(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
                                 String json) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).characterEncoding(StandardCharsets.UTF_8).content(json));
    }

    private long crear(String url, String json) throws Exception {
        String cuerpo = enviar(post(url), json)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return ((Number) JsonPath.read(cuerpo, "$.id")).longValue();
    }

    private static String unico(String base) {
        return base + System.nanoTime();
    }

    private long registrar(String usuario) throws Exception {
        return crear("/api/auth/registro", registro("Usuario de prueba", usuario + "@ejemplo.cl", "clave1234"));
    }

    private long crearOrganizacion(String nombre) throws Exception {
        return crear("/api/organizaciones", """
                {"nombre":"%s","tipo":"Municipalidad","rubro":"Servicios","comuna":"Puente Alto",
                 "region":"Metropolitana","sitioWeb":"www.ejemplo.cl"}
                """.formatted(nombre));
    }

    private long crearContacto(long organizacionId, String nombre) throws Exception {
        return crear("/api/contactos", """
                {"nombre":"%s","organizacionId":%d,"cargo":"Encargada","area":"Bienestar",
                 "correo":"contacto@ejemplo.cl","telefono":"+56 9 1234 5678",
                 "medioPreferente":"Correo","estado":"Contactado"}
                """.formatted(nombre, organizacionId));
    }

    private long crearEvento(long organizacionId, long fecha) throws Exception {
        return crear("/api/eventos", evento(organizacionId, fecha, 540, 1080));
    }

    private long crearOportunidad(long eventoId, Long responsableId, String nombre) throws Exception {
        return crear("/api/oportunidades", oportunidad(eventoId, responsableId, nombre, null));
    }

    private static String registro(String nombre, String email, String password) {
        return """
                {"nombre":"%s","email":"%s","password":"%s"}
                """.formatted(nombre, email, password);
    }

    private static String login(String email, String password) {
        return """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
    }

    private static String evento(long organizacionId, long fecha, int inicio, int termino) {
        return """
                {"nombre":"Feria de beneficios","tipo":"Feria empresarial","fechaInicio":%d,
                 "horaInicio":%d,"horaTermino":%d,"comuna":"Puente Alto","region":"Metropolitana",
                 "organizacionId":%d,"publicoEsperado":"Trabajadores"}
                """.formatted(fecha, inicio, termino, organizacionId);
    }

    private static String oportunidad(long eventoId, Long responsableId, String nombre, String estado) {
        return """
                {"nombre":"%s","tipo":"Feria empresarial","descripcion":"Stand en la feria",
                 "fuente":"Sitio web municipal","prioridad":"Alta","potencial":"Alto",
                 "estado":%s,"responsableId":%s,"eventoId":%d}
                """.formatted(nombre, estado == null ? "null" : "\"" + estado + "\"", responsableId, eventoId);
    }

    private static String accion(long usuarioId, long contactoId, long fechaHora, String nuevoEstado) {
        return """
                {"usuarioId":%d,"tipoAccion":"Envío de propuesta","fechaHora":%d,
                 "resultado":"  Se envió la propuesta por correo.  ","contactoId":%d,"nuevoEstado":%s}
                """.formatted(usuarioId, fechaHora, contactoId, nuevoEstado == null ? "null" : "\"" + nuevoEstado + "\"");
    }
}
