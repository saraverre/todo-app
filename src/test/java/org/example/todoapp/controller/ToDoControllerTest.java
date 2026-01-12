package org.example.todoapp.controller;

import org.example.todoapp.model.Status;
import org.example.todoapp.model.ToDo;
import org.example.todoapp.repository.ToDoRepo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
class ToDoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ToDoRepo repo;

    @AfterEach
    void tearDown() {
        repo.deleteAll();
    }

    @Test
    void getAllToDos_shouldReturnAllToDos () throws Exception {
        ToDo task1 = new ToDo("1", "test1", Status.OPEN);
        ToDo task2 = new ToDo("2", "test2", Status.OPEN);
        ToDo task3 = new ToDo("3", "test3", Status.IN_PROGRESS);

        repo.saveAll(List.of(task1, task2, task3));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/todo"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(
                        """
                        [
                          {
                          "id": "1",
                          "description": "test1",
                          "status": "OPEN"
                          },
                          {
                          "id": "2",
                          "description": "test2",
                          "status": "OPEN"
                          },
                          {
                          "id": "3",
                          "description": "test3",
                          "status": "IN_PROGRESS"
                          }
                          
                        ]
"""
                ));
    }


    @Test
    void getAllToDos_shouldReturnEmpty_whenNoToDos () throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/todo"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(
                        """
                        []
                        """
                ));
    }

    @Test
    void getToDoById_shouldReturnTheToDo () throws Exception {
        ToDo task1 = new ToDo("1", "test1", Status.OPEN);
        ToDo task2 = new ToDo("2", "test2", Status.OPEN);
        ToDo task3 = new ToDo("3", "test3", Status.IN_PROGRESS);

        repo.saveAll(List.of(task1, task2, task3));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/todo/1"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(
                        """
                          {
                          "id": "1",
                          "description": "test1",
                          "status": "OPEN"
                          }
"""
                ));
    }

    @Test
    void getToDoById_shouldReturnNotFound_whenWrongId () throws Exception {
        ToDo task1 = new ToDo("1", "test1", Status.OPEN);
        ToDo task2 = new ToDo("2", "test2", Status.OPEN);
        ToDo task3 = new ToDo("3", "test3", Status.IN_PROGRESS);

        repo.saveAll(List.of(task1, task2, task3));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/todo/4"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void addToDo_shouldReturnTheAddedToDo_whenSuccessful () throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                        {
                                            "description": "test1",
                                            "status": "OPEN"
                                        }
                                        """
                        ))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").isNotEmpty())
                .andExpect(MockMvcResultMatchers.content().json(
                        """
                        {
                        "description": "test1",
                        "status": "OPEN"
                        }
"""
                ))
        ;

    }

    @Test
    void updateToDo_shouldReturnTheUpdatedToDo_whenSuccessful () throws Exception {
        ToDo toDo = new ToDo("1", "test1", Status.OPEN);
        repo.save(toDo);
        mockMvc.perform(MockMvcRequestBuilders.put("/api/todo/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                        {
                                            "description": "testUpdated",
                                            "status": "IN_PROGRESS"
                                        }
                                        """
                        ))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json(
                        """
                        {
                        "id": "1",
                        "description": "testUpdated",
                        "status": "IN_PROGRESS"
                        }
"""
                ));

    }

    @Test
    void updateToDo_shouldReturnNotFound_whenWrongId () throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/api/todo/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                        {
                                            "description": "testUpdated",
                                            "status": "IN_PROGRESS"
                                        }
                                        """
                        ))
                .andExpect(MockMvcResultMatchers.status().isNotFound());

    }

    @Test
    void deleteToDo_shouldReturn204_whenDeleted() throws Exception {
        ToDo toDo = new ToDo("1", "test1", Status.OPEN);
        repo.save(toDo);
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/todo/1"))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    void deleteToDo_shouldReturn404_whenToDoNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/todo/1"))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

}