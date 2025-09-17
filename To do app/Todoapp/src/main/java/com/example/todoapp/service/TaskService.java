package com.example.todoapp.service;

import com.example.todoapp.exception.ResourceNotFoundException;
import com.example.todoapp.model.Task;
import com.example.todoapp.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAllByOrderByPinnedDescTaskOrderAsc();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    public Task createTask(TaskRequest taskRequest) {
        // Ensure that 'completed' and 'pinned' are false by default for new tasks
        Task task = new Task();
        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setCompleted(false);
        task.setPinned(false);
        // Set the order for the new top-level task
        Task lastTask = taskRepository.findTopByOrderByTaskOrderDesc();
        task.setTaskOrder(lastTask == null ? 0 : lastTask.getTaskOrder() + 1);

        return taskRepository.save(task);
    }

    public Task updateTask(Long id, TaskRequest taskRequest) {
        Task existingTask = getTaskById(id); // Reuses the not-found check
        existingTask.setTitle(taskRequest.getTitle());
        existingTask.setDescription(taskRequest.getDescription());
        // Note: We don't update completed/pinned status from this DTO
        return taskRepository.save(existingTask);
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    public Task pinTask(Long id) {
        Task task = getTaskById(id); // Reuses the not-found check
        task.setPinned(!task.isPinned());
        return taskRepository.save(task);
    }

    public Task toggleCompleteTask(Long id) {
        Task task = getTaskById(id); // Reuses the not-found check
        task.setCompleted(!task.isCompleted());
        return taskRepository.save(task);
    }

    @Transactional
    public void reorderTasks(List<Long> taskIds) {
        for (int i = 0; i < taskIds.size(); i++) {
            Long taskId = taskIds.get(i);
            Task task = getTaskById(taskId);
            task.setTaskOrder(i);
            taskRepository.save(task);
        }
    }
}