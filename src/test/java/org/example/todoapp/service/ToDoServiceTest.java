package org.example.todoapp.service;

import org.example.todoapp.dto.ToDoDTO;
import org.example.todoapp.model.Status;
import org.example.todoapp.model.ToDo;
import org.example.todoapp.repository.ToDoRepo;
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
class ToDoServiceTest {
    @Mock
    private ToDoRepo repo;

    @InjectMocks
    private ToDoService service;

    private final ToDo task = new ToDo("1", "FirstTask", Status.OPEN);

    @Test
    void getAllToDos_shouldReturnAllTodos() {
        List<ToDo> todos = List.of(task, new ToDo("2", "Second", Status.IN_PROGRESS));

        when(repo.findAll()).thenReturn(todos);

        List<ToDo> result = service.getAllToDos();

        verify(repo).findAll();
        assertEquals(todos, result);
    }

    @Test
    void getAllToDos_shouldReturnEmptyList_whenNoToDos() {
         when(repo.findAll()).thenReturn(List.of());

        List<ToDo> result = service.getAllToDos();

        verify(repo).findAll();
        assertEquals(List.of(), result);
    }

    @Test
    void getToDoById_shouldReturnToDo_whenItExists() {
        Optional<ToDo> repoResponse = Optional.of(task);
        when(repo.findById("1")).thenReturn(repoResponse);

        ToDo actual = service.getToDoById("1");

        verify(repo, times(1)).findById("1");
        assertEquals(task, actual);
    }

    @Test
    void getToDoById_shouldReturnNull_whenToDoNotFound() {
        Optional<ToDo> repoResponse = Optional.empty();
        when(repo.findById("1")).thenReturn(repoResponse);

        ToDo actual = service.getToDoById("1");

        verify(repo, times(1)).findById("1");
        assertNull(actual);
    }

    @Test
    void addToDo_shouldSaveToDo_whenSuccessful() {
        when(repo.save(any(ToDo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ToDoDTO dto = new ToDoDTO(task.getDescription(), task.getStatus());

        ToDo result = service.addToDo(dto);

        verify(repo).save(result);
        assertEquals(task.getDescription(), result.getDescription());
        assertEquals(task.getStatus(), result.getStatus());
        assertNotNull(result.getId());
    }

    @Test
    void updateToDo_shouldReturnUpdatedToDo_whenSuccessful() {
        ToDoDTO toUpdate = new ToDoDTO("Updated", Status.IN_PROGRESS);

        when(repo.findById("1")).thenReturn(Optional.of(task));
        when(repo.save(task)).thenReturn(task);

        ToDo actual = service.updateToDo("1", toUpdate);

        verify(repo, times(1)).findById("1");
        verify(repo, times(1)).save(task);
        assertEquals("1", actual.getId());
        assertEquals(toUpdate.getDescription(), actual.getDescription());
        assertEquals(toUpdate.getStatus(), actual.getStatus());
    }

    @Test
    void updateToDo_shouldReturnNull_whenToDoNotFound() {
        when(repo.findById("1")).thenReturn(Optional.empty());

        ToDo actual = service.updateToDo("1", new ToDoDTO("Updated", Status.IN_PROGRESS));

        assertNull(actual);
        verify(repo).findById("1");
        verifyNoMoreInteractions(repo);
    }

    @Test
    void deleteToDo_shouldDeleteToDo_whenSuccessful() {
        when(repo.existsById("1")).thenReturn(true);

        boolean successful = service.deleteToDo("1");
        verify(repo).existsById("1");
        verify(repo).deleteById("1");
        assertTrue(successful);
    }

    @Test
    void deleteToDo_shouldReturnFalse_whenToDoNotFound() {
        when(repo.existsById("1")).thenReturn(false);

        boolean successful = service.deleteToDo("1");
        verify(repo).existsById("1");
        verifyNoMoreInteractions(repo);
        assertFalse(successful);
    }



}