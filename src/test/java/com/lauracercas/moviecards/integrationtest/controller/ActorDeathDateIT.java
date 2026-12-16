package com.lauracercas.moviecards.integrationtest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class ActorDeathDateIT {

    private static final String ACTORS_URL =
            "https://moviecards-service-mora-c6d5f6c8enhhdqa6.spaincentral-01.azurewebsites.net/actors";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private RestTemplate restTemplate;

    private MockRestServiceServer service;

    @BeforeEach
    void setUp() {
        service = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void shouldDisplayNewActorForm() throws Exception {
        mvc.perform(get("/actors/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(content().string(containsString("id=\"deathDate\"")));

        service.verify();
    }

    @Test
    void shouldCreateActorAndDisplayDeathDateInList() throws Exception {
        long deathDate = timestamp(2000, 2, 3);
        service.expect(requestTo(ACTORS_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.deathDate").value(deathDate))
                .andRespond(withSuccess());
        service.expect(requestTo(ACTORS_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[{\"id\":1,\"name\":\"Actor\",\"deathDate\":" + deathDate + "}]",
                        MediaType.APPLICATION_JSON));

        mvc.perform(post("/saveActor").param("name", "Actor")
                        .param("birthDate", "1980-01-02").param("deathDate", "2000-02-03"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().hasNoErrors());
        mvc.perform(get("/actors"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/list"))
                .andExpect(content().string(containsString("03-02-2000")));

        service.verify();
    }

    @Test
    void shouldEditActorAndSendUpdatedDeathDate() throws Exception {
        long originalDate = timestamp(2000, 2, 3);
        long updatedDate = timestamp(2001, 3, 4);
        service.expect(requestTo(ACTORS_URL + "/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":1,\"name\":\"Actor\",\"deathDate\":" + originalDate
                        + ",\"movies\":[]}", MediaType.APPLICATION_JSON));
        service.expect(requestTo(ACTORS_URL))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.deathDate").value(updatedDate))
                .andRespond(withSuccess());

        mvc.perform(get("/editActor/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(content().string(containsString("2000-02-03")));
        mvc.perform(post("/saveActor").param("id", "1").param("name", "Actor")
                        .param("birthDate", "1980-01-02").param("deathDate", "2001-03-04"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().hasNoErrors());

        service.verify();
    }

    @Test
    void shouldSaveActorWithoutDeathDate() throws Exception {
        service.expect(requestTo(ACTORS_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.deathDate").doesNotExist())
                .andRespond(withSuccess());

        mvc.perform(post("/saveActor").param("name", "Actor")
                        .param("birthDate", "1980-01-02").param("deathDate", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().hasNoErrors());

        service.verify();
    }

    @Test
    void shouldRejectInvalidDeathDatesWithoutCallingService() throws Exception {
        mvc.perform(post("/saveActor").param("birthDate", "1980-01-02")
                        .param("deathDate", "1979-01-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().attributeHasFieldErrors("actor", "deathDate"))
                .andExpect(content().string(containsString("anterior a la fecha de nacimiento")));
        mvc.perform(post("/saveActor").param("birthDate", "1980-01-02")
                        .param("deathDate", LocalDate.now().plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("actors/form"))
                .andExpect(model().attributeHasFieldErrors("actor", "deathDate"))
                .andExpect(content().string(containsString("posterior a hoy")));

        service.verify();
    }

    private long timestamp(int year, int month, int day) {
        return LocalDate.of(year, month, day).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
}
