package com.lauracercas.moviecards.unittest.controller;

import com.lauracercas.moviecards.controller.ActorController;
import com.lauracercas.moviecards.controller.ActorForm;
import com.lauracercas.moviecards.model.Actor;
import com.lauracercas.moviecards.model.Movie;
import com.lauracercas.moviecards.service.actor.ActorService;
import com.lauracercas.moviecards.util.Messages;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Autor: Laura Cercas Ramos
 * Proyecto: TFM Integración Continua con GitHub Actions
 * Fecha: 04/06/2024
 */
class ActorControllerTest {

    private ActorController controller;

    @Mock
    private ActorService actorServiceMock;

    private AutoCloseable closeable;
    @Mock
    private Model model;

    @BeforeEach
    void setUp() {
        closeable = openMocks(this);
        controller = new ActorController(actorServiceMock);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }


    @Test
    public void shouldGoListActorAndGetAllActors() {
        List<Actor> actors = new ArrayList<>();

        when(actorServiceMock.getAllActors()).thenReturn(actors);

        String viewName = controller.getActorsList(model);

        assertEquals("actors/list", viewName);
    }

    @Test
    public void shouldInitializeActor() {
        String viewName = controller.newActor(model);

        assertEquals("actors/form", viewName);

        verify(model).addAttribute("actor", new Actor());
        verify(model).addAttribute("title", Messages.NEW_ACTOR_TITLE);
    }

    @Test
    public void shouldSaveActorWithNoErrors() {
        Actor actor = new Actor();
        BindingResult result = mock(BindingResult.class);
        when(result.hasErrors()).thenReturn(false);

        when(actorServiceMock.save(any(Actor.class))).thenReturn(actor);

        String viewName = controller.saveActor(new ActorForm(), result, model);

        assertEquals("actors/form", viewName);

        verify(model).addAttribute("actor", actor);
        verify(model).addAttribute("title", Messages.EDIT_ACTOR_TITLE);
        verify(model).addAttribute("message", Messages.SAVED_ACTOR_SUCCESS);
    }

    @Test
    public void shouldUpdateActorWithNoErrors() {
        Actor actor = new Actor();
        actor.setId(1);
        BindingResult result = mock(BindingResult.class);
        when(result.hasErrors()).thenReturn(false);

        when(actorServiceMock.save(any(Actor.class))).thenReturn(actor);

        ActorForm form = new ActorForm();
        form.setId(1);
        String viewName = controller.saveActor(form, result, model);

        assertEquals("actors/form", viewName);

        verify(model).addAttribute("actor", actor);
        verify(model).addAttribute("title", Messages.EDIT_ACTOR_TITLE);
        verify(model).addAttribute("message", Messages.UPDATED_ACTOR_SUCCESS);
    }

    @Test
    public void shouldTrySaveActorWithErrors() {
        BindingResult result = mock(BindingResult.class);
        when(result.hasErrors()).thenReturn(true);

        String viewName = controller.saveActor(new ActorForm(), result, model);

        assertEquals("actors/form", viewName);

        verifyNoInteractions(model);
    }

    @Test
    void shouldBindOnlyActorFormFields() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        when(actorServiceMock.save(any(Actor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(post("/saveActor")
                        .param("id", "3")
                        .param("name", "Actor")
                        .param("birthDate", "1980-04-15")
                        .param("country", "España")
                        .param("movies[0].id", "42"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().attributeHasNoErrors("actor"))
                .andExpect(result -> {
                    var renderedModel = Objects.requireNonNull(result.getModelAndView()).getModel();
                    BindingResult binding = (BindingResult) Objects.requireNonNull(
                            renderedModel.get(BindingResult.MODEL_KEY_PREFIX + "actor"));
                    assertSame(renderedModel.get("actor"), binding.getTarget());
                });

        ArgumentCaptor<Actor> actor = ArgumentCaptor.forClass(Actor.class);
        verify(actorServiceMock).save(actor.capture());
        assertEquals(3, actor.getValue().getId());
        assertEquals("Actor", actor.getValue().getName());
        assertEquals("España", actor.getValue().getCountry());
        assertEquals(java.time.LocalDate.of(1980, 4, 15),
                actor.getValue().getBirthDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
        assertNull(actor.getValue().getMovies());
    }

    @Test
    void shouldRejectInvalidBirthDate() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(post("/saveActor").param("birthDate", "invalid"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().attributeHasFieldErrors("actor", "birthDate"));

        verifyNoInteractions(actorServiceMock);
    }

    @Test
    void shouldSaveActorWithoutDeathDate() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        when(actorServiceMock.save(any(Actor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(post("/saveActor").param("birthDate", "1980-01-02").param("deathDate", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().hasNoErrors());

        verify(actorServiceMock).save(argThat(actor -> actor.getDeathDate() == null));
    }

    @Test
    void shouldUpdateActorWithDeathDate() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();
        when(actorServiceMock.save(any(Actor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(post("/saveActor").param("id", "1")
                        .param("birthDate", "1980-01-02").param("deathDate", "2000-02-03"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().hasNoErrors());

        verify(actorServiceMock).save(argThat(actor -> actor.getId().equals(1)
                && actor.getDeathDate() != null
                && actor.getDeathDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                        .equals(LocalDate.of(2000, 2, 3))));
    }

    @Test
    void shouldRejectDeathDateBeforeBirthWithoutSaving() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(post("/saveActor").param("birthDate", "1980-01-02").param("deathDate", "1979-01-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().attributeHasFieldErrors("actor", "deathDate"));

        verifyNoInteractions(actorServiceMock);
    }

    @Test
    void shouldRejectFutureDeathDateWithoutSaving() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(post("/saveActor").param("birthDate", "1980-01-02")
                        .param("deathDate", LocalDate.now().plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().attributeHasFieldErrors("actor", "deathDate"));

        verifyNoInteractions(actorServiceMock);
    }

    @Test
    void shouldRejectInvalidDeathDateWithoutSaving() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(post("/saveActor").param("birthDate", "1980-01-02").param("deathDate", "not-a-date"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().attributeHasFieldErrors("actor", "deathDate"));
        verifyNoInteractions(actorServiceMock);
    }

    @Test
    public void shouldGoToEditActor() {
        Actor actor = new Actor();
        actor.setId(1);
        List<Movie> movies = List.of(new Movie());
        actor.setMovies(movies);
        when(actorServiceMock.getActorById(actor.getId())).thenReturn(actor);

        String viewName = controller.editActor(actor.getId(), model);

        assertEquals("actors/form", viewName);

        verify(model).addAttribute("actor", actor);
        verify(model).addAttribute("movies", movies);
        verify(model).addAttribute("title", Messages.EDIT_ACTOR_TITLE);
    }


}