package com.softserve.itacademy.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.softserve.itacademy.model.ToDo;
import com.softserve.itacademy.model.User;
import com.softserve.itacademy.service.ToDoService;

@Service
public class ToDoServiceImpl implements ToDoService {

    private final List<ToDo> todos = new ArrayList<>();

    private static String normalizeTitle(String title) {
        if (title == null) {
            return null;
        }
        String normalized = title.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    public ToDo addTodo(User user, ToDo todo) {
        if (user == null || todo == null) return null;
        if (user.getEmail() == null) return null;

        String normalizedTitle = normalizeTitle(todo.getTitle());
        if (normalizedTitle == null) return null;

        for (ToDo existing : todos) {
            String existingTitle = normalizeTitle(existing.getTitle());
            if (user.equals(existing.getOwner()) && normalizedTitle.equals(existingTitle)) {
                return null;
            }
        }

        todo.setOwner(user);
        todo.setTitle(normalizedTitle);
        todos.add(todo);
        return todo;
    }

    public ToDo updateTodo(ToDo todo) {
        if (todo == null) return null;
        if (todo.getOwner() == null || todo.getOwner().getEmail() == null) return null;
        String normalizedTitle = normalizeTitle(todo.getTitle());
        if (normalizedTitle == null) return null;

        for (int i = 0; i < todos.size(); i++) {
            ToDo existing = todos.get(i);
            String existingTitle = normalizeTitle(existing.getTitle());
            if (todo.getOwner().equals(existing.getOwner()) && normalizedTitle.equals(existingTitle)) {
                todo.setTitle(normalizedTitle);
                todos.set(i, todo);
                return todo;
            }
        }
        return null;
    }

    public void deleteTodo(ToDo todo) {
        if (todo == null || todo.getOwner() == null) return;
        String normalizedTitle = normalizeTitle(todo.getTitle());
        if (normalizedTitle == null) return;

        todos.removeIf(existing -> {
            String existingTitle = normalizeTitle(existing.getTitle());
            return todo.getOwner().equals(existing.getOwner())
                    && normalizedTitle.equals(existingTitle);
        });
    }

    public List<ToDo> getAll() {
        return new ArrayList<>(todos);
    }

    public List<ToDo> getByUser(User user) {
        if (user == null) return Collections.emptyList();
        List<ToDo> result = new ArrayList<>();
        for (ToDo todo : todos) {
            if (user.equals(todo.getOwner())) {
                result.add(todo);
            }
        }
        return result;
    }

    public ToDo getByUserTitle(User user, String title) {
        if (user == null) return null;
        String normalizedTitle = normalizeTitle(title);
        if (normalizedTitle == null) return null;
        for (ToDo todo : todos) {
            String existingTitle = normalizeTitle(todo.getTitle());
            if (user.equals(todo.getOwner()) && normalizedTitle.equals(existingTitle)) {
                return todo;
            }
        }
        return null;
    }

}
