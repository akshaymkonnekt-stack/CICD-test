package com.example.taskmanager.task;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void createShouldTrimTitleAndSaveTask() {
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task result = service.create("  Learn Jenkins  ");

        assertEquals("Learn Jenkins", result.getTitle());
        verify(repository).save(any(Task.class));
    }

    @Test
    void findByIdShouldReturnTaskWhenItExists() {
        Task task = new Task("Write tests");
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        assertEquals("Write tests", service.findById(1L).getTitle());
    }

    @Test
    void findByIdShouldThrowWhenTaskDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> service.findById(99L));
    }
}
