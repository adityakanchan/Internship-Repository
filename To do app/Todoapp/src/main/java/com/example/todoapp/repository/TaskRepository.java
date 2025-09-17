package com.example.todoapp.repository;

import com.example.todoapp.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    // Spring Data JPA will automatically create the query based on the method name
    // Fetch tasks, sorted by pin status and their manual order.
    List<Task> findAllByOrderByPinnedDescTaskOrderAsc();

    // Finds the task with the highest order value to help us order a new task.
    Task findTopByOrderByTaskOrderDesc();
}