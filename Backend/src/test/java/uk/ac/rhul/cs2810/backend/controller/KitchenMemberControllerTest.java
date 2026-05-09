package uk.ac.rhul.cs2810.backend.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import uk.ac.rhul.cs2810.backend.model.KitchenMember;
import uk.ac.rhul.cs2810.backend.repository.KitchenMemberRepository;

@ExtendWith(MockitoExtension.class)
public class KitchenMemberControllerTest {

  private MockMvc mockMvc;

  @Mock
  private KitchenMemberRepository repository;

  @InjectMocks
  private KitchenMemberController controller;

  private ObjectMapper objectMapper;

  private KitchenMember member;

  @BeforeEach
  void setup() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    objectMapper = new ObjectMapper();

    member = new KitchenMember();
    member.setId(1L);
    member.setFirstName("John");
    member.setLastName("Doe");
    member.setEmail("john.doe@example.com");
  }

  @Test
  void testCreateMember() throws Exception {
    when(repository.save(any(KitchenMember.class))).thenReturn(member);

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .post("/kitchen-members").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(member)))
        .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(member.getId()))
        .andExpect(jsonPath("$.firstName").value("John"))
        .andExpect(jsonPath("$.lastName").value("Doe"))
        .andExpect(jsonPath("$.email").value("john.doe@example.com"));

    verify(repository, times(1)).save(any(KitchenMember.class));
  }

  @Test
  void testGetMemberById() throws Exception {
    when(repository.findById(member.getId())).thenReturn(Optional.of(member));

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .get("/kitchen-members/{id}", member.getId()).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(member.getId()))
        .andExpect(jsonPath("$.firstName").value("John"));

    verify(repository, times(1)).findById(member.getId());
  }

  @Test
  void testGetAllMembers() throws Exception {
    when(repository.findAll()).thenReturn(List.of(member));

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .get("/kitchen-members").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(member.getId()))
        .andExpect(jsonPath("$[0].firstName").value("John"));

    verify(repository, times(1)).findAll();
  }

  @Test
  void testUpdateMember() throws Exception {
    KitchenMember updatedMember = new KitchenMember();
    updatedMember.setFirstName("Jane");
    updatedMember.setLastName("Smith");
    updatedMember.setEmail("jane.smith@example.com");

    when(repository.findById(member.getId())).thenReturn(Optional.of(member));
    when(repository.save(any(KitchenMember.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    mockMvc
        .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .put("/kitchen-members/{id}", member.getId()).contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updatedMember)))
        .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Jane"))
        .andExpect(jsonPath("$.lastName").value("Smith"))
        .andExpect(jsonPath("$.email").value("jane.smith@example.com"));

    verify(repository, times(1)).findById(member.getId());
    verify(repository, times(1)).save(any(KitchenMember.class));
  }

  @Test
  void testDeleteMember() throws Exception {
    doNothing().when(repository).deleteById(member.getId());

    mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
        .delete("/kitchen-members/{id}", member.getId())).andExpect(status().isOk());

    verify(repository, times(1)).deleteById(member.getId());
  }
}