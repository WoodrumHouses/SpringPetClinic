package org.springframework.samples.petclinic.vet;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Test class for {@link SpecialtyController}
 *
 * @author Vitaliy Fedoriv
 */
@RunWith(SpringRunner.class)
@WebMvcTest(SpecialtyController.class)
public class SpecialtyControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SpecialtyRepository specialties;

    private List<Specialty> specialtyList;

    @Before
    public void setup() {
        specialtyList = new ArrayList<>();

        Specialty specialty1 = new Specialty();
        specialty1.setId(1);
        specialty1.setName("radiology");
        specialtyList.add(specialty1);

        Specialty specialty2 = new Specialty();
        specialty2.setId(2);
        specialty2.setName("surgery");
        specialtyList.add(specialty2);

        Specialty specialty3 = new Specialty();
        specialty3.setId(3);
        specialty3.setName("dentistry");
        specialtyList.add(specialty3);
    }

    @Test
    public void testGetAllSpecialtiesSuccess() throws Exception {
        given(this.specialties.findAll()).willReturn(specialtyList);
        this.mockMvc.perform(get("/api/specialties")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("radiology"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("surgery"))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].name").value("dentistry"));
    }

    @Test
    public void testGetAllSpecialtiesNotFound() throws Exception {
        specialtyList.clear();
        given(this.specialties.findAll()).willReturn(specialtyList);
        this.mockMvc.perform(get("/api/specialties")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetSpecialtySuccess() throws Exception {
        given(this.specialties.findById(1)).willReturn(Optional.of(specialtyList.get(0)));
        this.mockMvc.perform(get("/api/specialties/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("radiology"));
    }

    @Test
    public void testGetSpecialtyNotFound() throws Exception {
        given(this.specialties.findById(999)).willReturn(Optional.empty());
        this.mockMvc.perform(get("/api/specialties/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreateSpecialtySuccess() throws Exception {
        Specialty newSpecialty = new Specialty();
        newSpecialty.setName("cardiology");
        String specialtyJson = "{\"name\":\"cardiology\"}";
        this.mockMvc.perform(post("/api/specialties")
                .content(specialtyJson)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    public void testCreateSpecialtyError() throws Exception {
        Specialty newSpecialty = new Specialty();
        newSpecialty.setName("");
        String specialtyJson = "{\"name\":\"\"}";
        this.mockMvc.perform(post("/api/specialties")
                .content(specialtyJson)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testUpdateSpecialtySuccess() throws Exception {
        given(this.specialties.findById(1)).willReturn(Optional.of(specialtyList.get(0)));
        String specialtyJson = "{\"name\":\"radiology II\"}";
        this.mockMvc.perform(put("/api/specialties/1")
                .content(specialtyJson)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testUpdateSpecialtyNotFound() throws Exception {
        given(this.specialties.findById(999)).willReturn(Optional.empty());
        String specialtyJson = "{\"name\":\"radiology II\"}";
        this.mockMvc.perform(put("/api/specialties/999")
                .content(specialtyJson)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdateSpecialtyError() throws Exception {
        given(this.specialties.findById(1)).willReturn(Optional.of(specialtyList.get(0)));
        String specialtyJson = "{\"name\":\"\"}";
        this.mockMvc.perform(put("/api/specialties/1")
                .content(specialtyJson)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testDeleteSpecialtySuccess() throws Exception {
        given(this.specialties.findById(1)).willReturn(Optional.of(specialtyList.get(0)));
        this.mockMvc.perform(delete("/api/specialties/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteSpecialtyNotFound() throws Exception {
        given(this.specialties.findById(999)).willReturn(Optional.empty());
        this.mockMvc.perform(delete("/api/specialties/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

}
