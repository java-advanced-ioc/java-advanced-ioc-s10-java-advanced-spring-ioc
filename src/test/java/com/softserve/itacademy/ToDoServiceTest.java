package com.softserve.itacademy;

import com.softserve.itacademy.model.ToDo;
import com.softserve.itacademy.model.User;
import com.softserve.itacademy.service.ToDoService;
import com.softserve.itacademy.service.UserService;
import com.softserve.itacademy.service.impl.ToDoServiceImpl;
import com.softserve.itacademy.service.impl.UserServiceImpl;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ToDoServiceTest {

    private AnnotationConfigApplicationContext context;
    private ToDoService toDoService;
    private UserService userService;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.register(UserServiceImpl.class);
        context.register(ToDoServiceImpl.class);
        context.refresh();
        userService = context.getBean(UserService.class);
        toDoService = context.getBean(ToDoService.class);
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    void addTodo_shouldAttachToOwner_andBeReturnedByGetByUser() {
        User user = user("john@example.com");
        userService.addUser(user);
        ToDo todo = todo("  Shopping  ");

        ToDo added = toDoService.addTodo(user, todo);

        assertNotNull(added);
        assertEquals(user, added.getOwner());
        assertEquals("Shopping", added.getTitle());
        assertTrue(toDoService.getByUser(user).contains(added));
    }

    @Test

    void addTodo_shouldReturnNull_whenInvalid() {
        User validUser = user("valid@example.com");
        userService.addUser(validUser);

        assertNull(toDoService.addTodo(null, todo("A")));
        assertNull(toDoService.addTodo(validUser, null));
        assertNull(toDoService.addTodo(user(null), todo("A")));
        assertNull(toDoService.addTodo(validUser, todo(null)));
        assertNull(toDoService.addTodo(validUser, todo("   ")));
    }

    @Test

    void addTodo_shouldEnforceUniqueTitle_perOwner() {
        User owner = user("owner@example.com");
        userService.addUser(owner);
        User another = user("another@example.com");
        userService.addUser(another);

        ToDo first = toDoService.addTodo(owner, todo("Plan"));
        ToDo duplicateSameOwner = toDoService.addTodo(owner, todo("  Plan  "));
        ToDo sameTitleOtherOwner = toDoService.addTodo(another, todo("Plan"));

        assertNotNull(first);
        assertNull(duplicateSameOwner);
        assertNotNull(sameTitleOtherOwner);
        assertEquals(2, toDoService.getAll().size());
    }

    @Test

    void updateTodo_shouldReplaceExistingByTitleWithinOwner() {
        User owner = user("owner@example.com");
        userService.addUser(owner);
        ToDo original = todo("Roadmap");
        original.setCreatedAt(java.time.LocalDateTime.of(2026, 1, 1, 10, 0));
        toDoService.addTodo(owner, original);

        ToDo updated = todo("Roadmap");
        updated.setOwner(owner);
        updated.setCreatedAt(java.time.LocalDateTime.of(2026, 1, 2, 12, 30));

        ToDo result = toDoService.updateTodo(updated);

        assertNotNull(result);
        assertEquals(updated.getCreatedAt(), result.getCreatedAt());
        ToDo stored = toDoService.getByUserTitle(owner, "Roadmap");
        assertNotNull(stored);
        assertEquals(updated.getCreatedAt(), stored.getCreatedAt());
    }

    @Test
    void updateTodo_shouldReturnNull_whenNotFound_orInvalid() {
        User owner = user("owner@example.com");
        userService.addUser(owner);
        toDoService.addTodo(owner, todo("Existing"));

        assertNull(toDoService.updateTodo(null));
        assertNull(toDoService.updateTodo(todo("No owner")));

        ToDo noEmailOwner = todo("Existing");
        noEmailOwner.setOwner(user(null));
        assertNull(toDoService.updateTodo(noEmailOwner));

        ToDo emptyTitle = todo("   ");
        emptyTitle.setOwner(owner);
        assertNull(toDoService.updateTodo(emptyTitle));

        ToDo absent = todo("Absent");
        absent.setOwner(owner);
        assertNull(toDoService.updateTodo(absent));
    }

    @Test
    void deleteTodo_shouldRemoveFromOwnerList() {
        User owner = user("owner@example.com");
        userService.addUser(owner);
        ToDo first = toDoService.addTodo(owner, todo("First"));
        ToDo second = toDoService.addTodo(owner, todo("Second"));
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(2, toDoService.getByUser(owner).size());

        toDoService.deleteTodo(todoWithOwner(owner, " First "));

        assertNull(toDoService.getByUserTitle(owner, "First"));
        assertNotNull(toDoService.getByUserTitle(owner, "Second"));
        assertEquals(1, toDoService.getByUser(owner).size());
    }

    @Test
    void getAll_shouldReturnCopy() {
        User owner = user("owner@example.com");
        userService.addUser(owner);
        toDoService.addTodo(owner, todo("A"));
        toDoService.addTodo(owner, todo("B"));

        List<ToDo> all = toDoService.getAll();
        int sizeBefore = all.size();
        all.clear();

        assertEquals(sizeBefore, toDoService.getAll().size());
    }

    @Test
    void getByUser_shouldReturnCopy_orEmptyWhenNone() {
        User owner = user("owner@example.com");
        User another = user("another@example.com");
        userService.addUser(owner);
        userService.addUser(another);
        toDoService.addTodo(owner, todo("A"));
        toDoService.addTodo(owner, todo("B"));

        List<ToDo> ownerTodos = toDoService.getByUser(owner);
        assertEquals(2, ownerTodos.size());
        ownerTodos.clear();
        assertEquals(2, toDoService.getByUser(owner).size());

        assertTrue(toDoService.getByUser(another).isEmpty());
        assertTrue(toDoService.getByUser(null).isEmpty());
    }

    @Test
    void getByUserTitle_shouldReturnToDo_orNull() {
        User owner = user("owner@example.com");
        User another = user("another@example.com");
        userService.addUser(owner);
        userService.addUser(another);
        ToDo added = toDoService.addTodo(owner, todo("Backlog"));

        assertEquals(added, toDoService.getByUserTitle(owner, " Backlog "));
        assertNull(toDoService.getByUserTitle(another, "Backlog"));
        assertNull(toDoService.getByUserTitle(null, "Backlog"));
        assertNull(toDoService.getByUserTitle(owner, null));
        assertNull(toDoService.getByUserTitle(owner, " "));
        assertNull(toDoService.getByUserTitle(owner, "Missing"));
    }

    private static User user(String email) {
        User u = new User();
        u.setEmail(email);
        return u;
    }

    private static ToDo todo(String title) {
        ToDo t = new ToDo();
        t.setTitle(title);
        return t;
    }

    private static ToDo todoWithOwner(User owner, String title) {
        ToDo t = todo(title);
        t.setOwner(owner);
        return t;
    }
}
