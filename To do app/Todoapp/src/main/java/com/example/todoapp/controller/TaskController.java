package com.example.todoapp.controller;

import com.example.todoapp.model.Task;
import com.example.todoapp.service.TaskRequest;
import com.example.todoapp.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }
    
    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTaskById(@PathVariable Long id) {
        // The service now throws an exception, which Spring handles automatically (404)
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PostMapping
    public Task createTask(@Valid @RequestBody TaskRequest taskRequest) {
        return taskService.createTask(taskRequest);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest taskRequest) {
        return ResponseEntity.ok(taskService.updateTask(id, taskRequest));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Standard practice for a successful DELETE
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    @PatchMapping("/{id}/pin")
    public ResponseEntity<Task> togglePinTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.pinTask(id));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Task> toggleCompleteTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.toggleCompleteTask(id));
    }

    @PatchMapping("/reorder")
    @ResponseStatus(HttpStatus.OK)
    public void reorderTasks(@RequestBody List<Long> taskIds) {
        taskService.reorderTasks(taskIds);
    }
}