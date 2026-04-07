package com.project.authenticationservice.service;

import com.google.gson.Gson;
import com.project.authenticationservice.model.AuthUser;
import com.project.authenticationservice.model.UserDTO;
import com.project.authenticationservice.repository.AuthRepository;
import com.project.authenticationservice.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

@Mock private AuthRepository repository;
@Mock private BCryptPasswordEncoder encoder;
@Mock private JwtUtil jwtUtil;
@Mock private Gson gson;

@InjectMocks
private AuthService authService;

private AuthUser activeUser;
private AuthUser inactiveUser;

@BeforeEach
void setUp() {
    activeUser = new AuthUser("u1", "alice", "alice@test.com", "encoded", "USER");
    activeUser.setActivityStatus(true);
    activeUser.setCurrentToken("existing-token");

    inactiveUser = new AuthUser("u2", "bob", "bob@test.com", "encoded", "MANAGER");
    inactiveUser.setActivityStatus(false);
    inactiveUser.setCurrentToken(null);
}

@Test
@DisplayName("login: success when user inactive and password matches")
void login_success() {

    UserDTO dto = new UserDTO();
    dto.setUsername("bob");
    dto.setPassword("plain");

    when(repository.findByUsername("bob")).thenReturn(Optional.of(inactiveUser));
    when(encoder.matches("plain", "encoded")).thenReturn(true);
    when(jwtUtil.generateToken("bob","MANAGER","u2")).thenReturn("new-token");

    String token = authService.login(dto);

    assertEquals("new-token", token);
    assertTrue(inactiveUser.isActivityStatus());
    assertEquals("new-token", inactiveUser.getCurrentToken());
    verify(repository).save(inactiveUser);
}

@Test
@DisplayName("login: throws when user not found")
void login_userNotFound() {

    UserDTO dto = new UserDTO();
    dto.setUsername("ghost");
    dto.setPassword("x");

    when(repository.findByUsername("ghost")).thenReturn(Optional.empty());

    RuntimeException ex =
            assertThrows(RuntimeException.class, () -> authService.login(dto));

    assertEquals("User not found", ex.getMessage());
}

@Test
@DisplayName("login: throws on wrong password")
void login_wrongPassword() {

    UserDTO dto = new UserDTO();
    dto.setUsername("bob");
    dto.setPassword("wrong");

    when(repository.findByUsername("bob")).thenReturn(Optional.of(inactiveUser));
    when(encoder.matches("wrong","encoded")).thenReturn(false);

    RuntimeException ex =
            assertThrows(RuntimeException.class, () -> authService.login(dto));

    assertEquals("Invalid password", ex.getMessage());
}

@Test
@DisplayName("login: throws when session already active")
void login_sessionAlreadyActive() {

    UserDTO dto = new UserDTO();
    dto.setUsername("alice");
    dto.setPassword("plain");

    when(repository.findByUsername("alice")).thenReturn(Optional.of(activeUser));
    when(encoder.matches("plain","encoded")).thenReturn(true);
    when(jwtUtil.isTokenExpired("existing-token")).thenReturn(false);

    RuntimeException ex =
            assertThrows(RuntimeException.class, () -> authService.login(dto));

    assertEquals("Session already active. Please logout first.", ex.getMessage());
}

@Test
@DisplayName("login: allows re-login when previous token expired")
void login_allowsReloginWhenExpired() {

    UserDTO dto = new UserDTO();
    dto.setUsername("alice");
    dto.setPassword("plain");

    when(repository.findByUsername("alice")).thenReturn(Optional.of(activeUser));
    when(encoder.matches("plain","encoded")).thenReturn(true);
    when(jwtUtil.isTokenExpired("existing-token")).thenReturn(true);
    when(jwtUtil.generateToken("alice","USER","u1")).thenReturn("fresh-token");

    String token = authService.login(dto);

    assertEquals("fresh-token", token);
    verify(repository).save(activeUser);
}


@Test
@DisplayName("logout: clears status and token")
void logout_success() {

    when(repository.findByUsername("alice")).thenReturn(Optional.of(activeUser));

    String result = authService.logout("alice");

    assertTrue(result.contains("alice"));
    assertFalse(activeUser.isActivityStatus());
    assertNull(activeUser.getCurrentToken());

    verify(repository).save(activeUser);
}

@Test
@DisplayName("logout: throws when user not found")
void logout_userNotFound() {

    when(repository.findByUsername("ghost")).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class,
            () -> authService.logout("ghost"));
}


@Test
@DisplayName("validateToken: returns false when token expired")
void validateToken_expired() {

    when(jwtUtil.isTokenExpired("old-token")).thenReturn(true);

    boolean result = authService.validateToken("old-token");

    assertFalse(result);
}

@Test
@DisplayName("validateToken: returns false when token mismatch")
void validateToken_tokenMismatch() {

    when(jwtUtil.isTokenExpired("different-token")).thenReturn(false);

    boolean result = authService.validateToken("different-token");

    assertFalse(result);
}
@Test
@DisplayName("validateToken: returns false when user not found")
void validateToken_userNotFound() {

    when(jwtUtil.isTokenExpired("invalid.jwt.token")).thenReturn(false);

    boolean result = authService.validateToken("invalid.jwt.token");

    assertFalse(result);
}


@Test
@DisplayName("receiveUser CREATE: saves encoded user")
void receiveUser_create() {

    UserDTO dto = new UserDTO();
    dto.setAction("CREATE");
    dto.setUserid("u3");
    dto.setUsername("carol");
    dto.setEmail("carol@test.com");
    dto.setPassword("plain");
    dto.setRole("USER");

    when(gson.fromJson(anyString(), eq(UserDTO.class))).thenReturn(dto);
    when(encoder.encode("plain")).thenReturn("hashed");

    authService.receiveUser("{}");

    verify(encoder).encode("plain");

    verify(repository).save(argThat(u ->
            "carol".equals(u.getUsername())
                    && "hashed".equals(u.getPassword())
    ));
}

@Test
@DisplayName("receiveUser UPDATE: updates email and role")
void receiveUser_update() {

    UserDTO dto = new UserDTO();
    dto.setAction("UPDATE");
    dto.setUsername("alice");
    dto.setEmail("new@test.com");
    dto.setRole("ADMIN");

    when(gson.fromJson(anyString(), eq(UserDTO.class))).thenReturn(dto);
    when(repository.findByUsername("alice")).thenReturn(Optional.of(activeUser));

    authService.receiveUser("{}");

    assertEquals("new@test.com", activeUser.getEmail());
    assertEquals("ADMIN", activeUser.getRole());

    verify(repository).save(activeUser);
}

@Test
@DisplayName("receiveUser DELETE: removes user")
void receiveUser_delete() {

    UserDTO dto = new UserDTO();
    dto.setAction("DELETE");
    dto.setUsername("alice");

    when(gson.fromJson(anyString(), eq(UserDTO.class))).thenReturn(dto);
    when(repository.findByUsername("alice")).thenReturn(Optional.of(activeUser));

    authService.receiveUser("{}");

    verify(repository).delete(activeUser);
}

@Test
@DisplayName("receiveUser DELETE: does nothing when user not found")
void receiveUser_deleteNotFound() {

    UserDTO dto = new UserDTO();
    dto.setAction("DELETE");
    dto.setUsername("nobody");

    when(gson.fromJson(anyString(), eq(UserDTO.class))).thenReturn(dto);
    when(repository.findByUsername("nobody")).thenReturn(Optional.empty());

    authService.receiveUser("{}");

    verify(repository, never()).delete(any());
}

}
