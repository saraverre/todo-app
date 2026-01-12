package org.example.todoapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.example.todoapp.model.Status;

@Setter
@Getter
@AllArgsConstructor
public class ToDoDTO {
    private String description;
    private Status status;
}
