package org.example.todoapp.controller;

import lombok.RequiredArgsConstructor;
import org.example.todoapp.dto.ToDoDTO;
import org.example.todoapp.model.ToDo;
import org.example.todoapp.service.ToDoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/todo")
@RestController
@RequiredArgsConstructor
public class ToDoController {
    private final ToDoService toDoService;

    @GetMapping
    public List<ToDo> getAllToDos() {
        return toDoService.getAllToDos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ToDo> getToDoById(@PathVariable String id) {
        ToDo todo = toDoService.getToDoById(id);

        if (todo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(todo);
    }

    @PostMapping
    public ResponseEntity<ToDo> addToDo(@RequestBody ToDoDTO toAdd) {
        ToDo created = toDoService.addToDo(toAdd);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ToDo> updateToDo(@PathVariable String id, @RequestBody ToDoDTO toUpdate) {
        ToDo updated = toDoService.updateToDo(id, toUpdate);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteToDo(@PathVariable String id) {
        boolean deleted = toDoService.deleteToDo(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
