package com.example.tasks;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    public record Task(Long id, @NotBlank String title) {}
    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @GetMapping
    public Collection<Task> all() { return tasks.values(); }

    @GetMapping("/{id}")
    public Task one(@PathVariable Long id) {
        Task t = tasks.get(id);
        if (t == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return t;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody Task body) {
        Task t = new Task(ids.incrementAndGet(), body.title());
        tasks.put(t.id(), t);
        return t;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (tasks.remove(id) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}