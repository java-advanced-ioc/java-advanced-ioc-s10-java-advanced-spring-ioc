package com.softserve.itacademy.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "tasks")
public class ToDo {

    private String title;
    private LocalDateTime createdAt;
    private User owner;
    private List<Task> tasks = new ArrayList<>();

    private static String normalizeTitle(String title) {
        if (title == null) {
            return null;
        }
        String normalized = title.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    public void setTitle(String title) {
        this.title = normalizeTitle(title);
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = (tasks == null) ? new ArrayList<>() : tasks;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ToDo)) return false;
        ToDo other = (ToDo) o;
        String thisTitle = normalizeTitle(this.title);
        String otherTitle = normalizeTitle(other.title);
        if (this.owner == null || other.owner == null || thisTitle == null || otherTitle == null) {
            return false;
        }
        return this.owner.equals(other.owner) && thisTitle.equals(otherTitle);
    }

    @Override
    public int hashCode() {
        String normalizedTitle = normalizeTitle(this.title);
        if (this.owner == null || normalizedTitle == null) {
            return System.identityHashCode(this);
        }
        return Objects.hash(this.owner, normalizedTitle);
    }
}
