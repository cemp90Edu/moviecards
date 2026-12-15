package com.lauracercas.moviecards.unittest.service;

import com.lauracercas.moviecards.model.Actor;
import com.lauracercas.moviecards.service.actor.ActorService;
import com.lauracercas.moviecards.service.actor.ActorServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.openMocks;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Autor: Laura Cercas Ramos
 * Proyecto: TFM Integración Continua con GitHub Actions
 * Fecha: 04/06/2024
 */
class ActorServiceImplTest {

    @Mock
    private RestTemplate template;
    @InjectMocks
    private ActorService sut = new ActorServiceImpl();
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    public void shouldGetAllActors() {
        Actor[] actors = new Actor[2];
        actors[0] = new Actor();
        actors[1] = new Actor();

        when(template.getForObject(anyString(), any())).thenReturn(actors);

        List<Actor> result = sut.getAllActors();

        assertEquals(2, result.size());
    }

    @Test
    public void shouldGetActorById() {
        Actor actor = new Actor();
        actor.setId(1);
        actor.setName("Sample Actor");

        when(template.getForObject(anyString(), any())).thenReturn(actor);

        Actor result = sut.getActorById(1);

        assertEquals(1, result.getId());
        assertEquals("Sample Actor", result.getName());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldCreateActorWithoutPositiveId(Integer id) {
        Actor actor = new Actor();
        actor.setId(id);

        assertSame(actor, sut.save(actor));

        assertEquals(0, actor.getId());
        verify(template).postForObject(anyString(), same(actor), eq(String.class));
        verify(template, never()).put(anyString(), any());
    }

    @Test
    void shouldUpdateActorWithPositiveId() {
        Actor actor = new Actor();
        actor.setId(1);

        assertSame(actor, sut.save(actor));

        assertEquals(1, actor.getId());
        verify(template).put(anyString(), same(actor));
        verify(template, never()).postForObject(anyString(), any(), eq(String.class));
    }

    @Test
    void shouldSendDeathDateWhenCreatingActor() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        ActorServiceImpl service = new ActorServiceImpl();
        ReflectionTestUtils.setField(service, "template", restTemplate);
        Actor actor = new Actor();
        actor.setDeathDate(new Date(946684800000L));
        server.expect(requestTo("https://moviecards-service-mora-c6d5f6c8enhhdqa6.spaincentral-01.azurewebsites.net/actors"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.deathDate").value(actor.getDeathDate().getTime()))
                .andRespond(withSuccess());

        service.save(actor);

        server.verify();
    }

    @Test
    void shouldReadDeathDateFromService() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        ActorServiceImpl service = new ActorServiceImpl();
        ReflectionTestUtils.setField(service, "template", restTemplate);
        server.expect(requestTo("https://moviecards-service-mora-c6d5f6c8enhhdqa6.spaincentral-01.azurewebsites.net/actors/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":1,\"deathDate\":946684800000}", MediaType.APPLICATION_JSON));

        Actor actor = service.getActorById(1);

        assertEquals(new Date(946684800000L), actor.getDeathDate());
        server.verify();
    }

    @Test
    void shouldSendDeathDateWhenUpdatingActor() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        ActorServiceImpl service = new ActorServiceImpl();
        ReflectionTestUtils.setField(service, "template", restTemplate);
        Actor actor = new Actor();
        actor.setId(1);
        actor.setDeathDate(new Date(946684800000L));
        server.expect(requestTo("https://moviecards-service-mora-c6d5f6c8enhhdqa6.spaincentral-01.azurewebsites.net/actors"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.deathDate").value(actor.getDeathDate().getTime()))
                .andRespond(withSuccess());

        service.save(actor);

        server.verify();
    }

}