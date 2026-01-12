package org.example.todoapp.service;

import lombok.RequiredArgsConstructor;
import org.example.todoapp.dto.ToDoDTO;
import org.example.todoapp.model.ToDo;
import org.example.todoapp.repository.ToDoRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ToDoService {

    private final ToDoRepo toDoRepo;

    public List<ToDo> getAllToDos() {
        return toDoRepo.findAll();
    }


    public ToDo addToDo(ToDoDTO toAdd) {
        ToDo toDo = new ToDo(UUID.randomUUID().toString(), toAdd.getDescription(), toAdd.getStatus());
        return toDoRepo.save(toDo);
    }

    public ToDo getToDoById(String id) {
        return toDoRepo.findById(id).orElse(null);
    }

    public ToDo updateToDo(String id, ToDoDTO toUpdate) {
        ToDo existing = toDoRepo.findById(id).orElse(null);
        if (existing != null) {
            existing.setDescription(toUpdate.getDescription());
            existing.setStatus(toUpdate.getStatus());

            return toDoRepo.save(existing);
        }
        return null;
    }

    public boolean deleteToDo(String id) {
        if (toDoRepo.existsById(id)) {
            toDoRepo.deleteById(id);
            return true;
        }
        return false;
    }
}
