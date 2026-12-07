package com.project03.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.project03.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

@ActiveProfiles("test")
@DataJpaTest
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Save and fetch a User by id")
    void saveAndFetchUser() {
        User u = new User();
        u.setEmail("test@example.com");
        u.setName("Test User");
        u.setOauthProvider("dev");
        u.setOauthProviderId("dev-test");

        User saved = userRepository.save(u);
        assertThat(saved.getId()).isNotNull();

        Optional<User> found = userRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("test@example.com");
        assertThat(found.get().getName()).isEqualTo("Test User");
        assertThat(found.get().isTutorialSeen()).isFalse();

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("tutorialSeen persists when set true")
    void tutorialSeenRoundTrip() {
        User u = new User();
        u.setEmail("seen@example.com");
        u.setName("Seen User");
        u.setOauthProvider("dev");
        u.setOauthProviderId("dev-seen");
        u.setTutorialSeen(true);

        User saved = userRepository.saveAndFlush(u);
        userRepository.findById(saved.getId()).ifPresent(loaded ->
                assertThat(loaded.isTutorialSeen()).isTrue());
    }
}
