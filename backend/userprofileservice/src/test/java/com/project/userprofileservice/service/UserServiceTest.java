package com.project.userprofileservice.service;

import com.google.gson.Gson;
import com.project.userprofileservice.model.User;
import com.project.userprofileservice.model.UserDTO;
import com.project.userprofileservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository repository;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;
    @Mock private Gson gson;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setUserid("u1");
        sampleUser.setUsername("alice");
        sampleUser.setEmail("alice@test.com");
        sampleUser.setPassword("secret");
        sampleUser.setRole("USER");
        sampleUser.setAddress("123 Main St");
        sampleUser.setPhone("9999999999");
        sampleUser.setCountry("India");
        sampleUser.setAge(25);
    }


    @Test
    @DisplayName("addUser: saves user and publishes CREATE to Kafka")
    void addUser_success() {
        when(repository.existsByUsername("alice")).thenReturn(false);
        when(repository.save(any(User.class))).thenReturn(sampleUser);
        when(gson.toJson(any(UserDTO.class))).thenReturn("{\"action\":\"CREATE\"}");

        User result = userService.addUser(sampleUser);

        assertNotNull(result);
        assertEquals("alice", result.getUsername());
        verify(repository).save(sampleUser);
        verify(kafkaTemplate).send(eq("user-auth-topic"), anyString());
    }

    @Test
    @DisplayName("addUser: throws when username already exists")
    void addUser_duplicateUsername() {
        when(repository.existsByUsername("alice")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.addUser(sampleUser));
        assertEquals("Username already exists", ex.getMessage());
        verify(repository, never()).save(any());
        verify(kafkaTemplate, never()).send(any(), any());
    }

    @Test
    @DisplayName("addUser: Kafka message contains action CREATE")
    void addUser_kafkaMessageHasCreateAction() {
        when(repository.existsByUsername("alice")).thenReturn(false);
        when(repository.save(any(User.class))).thenReturn(sampleUser);

        ArgumentCaptor<UserDTO> dtoCaptor = ArgumentCaptor.forClass(UserDTO.class);
        when(gson.toJson(dtoCaptor.capture())).thenReturn("{}");

        userService.addUser(sampleUser);

        UserDTO published = dtoCaptor.getValue();
        assertEquals("CREATE", published.getAction());
        assertEquals("alice", published.getUsername());
        assertEquals("secret", published.getPassword());
    }


    @Test
    @DisplayName("viewProfile: returns user when found")
    void viewProfile_found() {
        when(repository.findByUsername("alice")).thenReturn(sampleUser);

        User result = userService.viewProfile("alice");

        assertNotNull(result);
        assertEquals("alice", result.getUsername());
    }

    @Test
    @DisplayName("viewProfile: throws when user not found")
    void viewProfile_notFound() {
        when(repository.findByUsername("ghost")).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.viewProfile("ghost"));
        assertEquals("User not found", ex.getMessage());
    }


    @Test
    @DisplayName("updateProfile: updates only non-null fields")
    void updateProfile_partialUpdate() {
        User updates = new User();
        updates.setAddress("456 New St");
        updates.setPhone("8888888888");

        when(repository.findByUsername("alice")).thenReturn(sampleUser);
        when(repository.save(any(User.class))).thenReturn(sampleUser);
        when(gson.toJson(any(UserDTO.class))).thenReturn("{}");

        User result = userService.updateProfile("alice", updates);

        assertEquals("456 New St", sampleUser.getAddress());
        assertEquals("8888888888", sampleUser.getPhone());
        assertEquals("India", sampleUser.getCountry());  
        assertEquals(25, sampleUser.getAge());            
        verify(repository).save(sampleUser);
        verify(kafkaTemplate).send(eq("user-auth-topic"), anyString());
    }

    @Test
    @DisplayName("updateProfile: updates role when provided")
    void updateProfile_roleChange() {
        User updates = new User();
        updates.setRole("ADMIN");

        when(repository.findByUsername("alice")).thenReturn(sampleUser);
        when(repository.save(any(User.class))).thenReturn(sampleUser);
        when(gson.toJson(any(UserDTO.class))).thenReturn("{}");

        userService.updateProfile("alice", updates);

        assertEquals("ADMIN", sampleUser.getRole());
    }

    @Test
    @DisplayName("updateProfile: throws when user not found")
    void updateProfile_notFound() {
        when(repository.findByUsername("ghost")).thenReturn(null);

        assertThrows(RuntimeException.class,
                () -> userService.updateProfile("ghost", new User()));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("updateProfile: Kafka message contains action UPDATE")
    void updateProfile_kafkaMessageHasUpdateAction() {
        User updates = new User();
        updates.setAddress("new addr");

        when(repository.findByUsername("alice")).thenReturn(sampleUser);
        when(repository.save(any(User.class))).thenReturn(sampleUser);

        ArgumentCaptor<UserDTO> dtoCaptor = ArgumentCaptor.forClass(UserDTO.class);
        when(gson.toJson(dtoCaptor.capture())).thenReturn("{}");

        userService.updateProfile("alice", updates);

        assertEquals("UPDATE", dtoCaptor.getValue().getAction());
    }

    @Test
    @DisplayName("deleteProfile: deletes and publishes DELETE to Kafka")
    void deleteProfile_success() {
        when(repository.findByUsername("alice")).thenReturn(sampleUser);
        when(gson.toJson(any(UserDTO.class))).thenReturn("{}");

        userService.deleteProfile("alice");

        verify(repository).delete(sampleUser);
        verify(kafkaTemplate).send(eq("user-auth-topic"), anyString());
    }

    @Test
    @DisplayName("deleteProfile: Kafka message contains action DELETE")
    void deleteProfile_kafkaMessageHasDeleteAction() {
        when(repository.findByUsername("alice")).thenReturn(sampleUser);

        ArgumentCaptor<UserDTO> dtoCaptor = ArgumentCaptor.forClass(UserDTO.class);
        when(gson.toJson(dtoCaptor.capture())).thenReturn("{}");

        userService.deleteProfile("alice");

        assertEquals("DELETE", dtoCaptor.getValue().getAction());
        assertEquals("alice", dtoCaptor.getValue().getUsername());
    }

    @Test
    @DisplayName("deleteProfile: throws when user not found")
    void deleteProfile_notFound() {
        when(repository.findByUsername("ghost")).thenReturn(null);

        assertThrows(RuntimeException.class, () -> userService.deleteProfile("ghost"));
        verify(repository, never()).delete(any());
        verify(kafkaTemplate, never()).send(any(), any());
    }


    @Test
    @DisplayName("getAllUsers: returns list when users exist")
    void getAllUsers_success() {
        User u2 = new User();
        u2.setUsername("bob");
        when(repository.findAll()).thenReturn(Arrays.asList(sampleUser, u2));

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAllUsers: throws when no users exist")
    void getAllUsers_empty() {
        when(repository.findAll()).thenReturn(List.of());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userService.getAllUsers());
        assertEquals("No users found", ex.getMessage());
    }
}