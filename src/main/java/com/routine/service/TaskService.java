package com.routine.service;

import com.routine.entity.Task;
import com.routine.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    public List<Task> getAllTasks() {
        return taskRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Task> getTasksByCompleted(Boolean completed) {
        return taskRepository.findByCompletedOrderByCreatedAtDesc(completed);
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public Task updateTask(Long id, Task taskDetails) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task != null) {
            task.setTitle(taskDetails.getTitle());
            task.setDescription(taskDetails.getDescription());
            task.setStartAt(taskDetails.getStartAt());
            task.setEndAt(taskDetails.getEndAt());
            if (taskDetails.getCompleted() != null) {
                task.setCompleted(taskDetails.getCompleted());
            }
            return taskRepository.save(task);
        }
        return null;
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    public Task toggleComplete(Long id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task != null) {
            task.setCompleted(!Boolean.TRUE.equals(task.getCompleted()));
            return taskRepository.save(task);
        }
        return null;
    }
}