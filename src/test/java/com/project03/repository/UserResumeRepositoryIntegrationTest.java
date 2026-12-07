package com.project03.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.project03.model.User;
import com.project03.model.UserResume;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

@ActiveProfiles("test")
@DataJpaTest
class UserResumeRepositoryIntegrationTest {

    @Autowired
    private UserResumeRepository resumeRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Upsert by user, load, replace filename, and delete")
    void upsertLoadReplaceDelete() {
        User user = new User();
        user.setEmail("resume-tester@example.com");
        user.setName("Resume Tester");
        user.setOauthProvider("dev");
        user.setOauthProviderId("resume-tester");
        user = userRepository.save(user);

        UserResume row = new UserResume();
        row.setUser(user);
        row.setFilename("first.pdf");
        row.setSource(UserResume.Source.file);
        row.setMediaType("application/pdf");
        UserResume saved = resumeRepository.save(row);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUploadedAt()).isNotNull();

        Optional<UserResume> found = resumeRepository.findByUser(user);
        assertThat(found).isPresent();
        assertThat(found.get().getFilename()).isEqualTo("first.pdf");

        UserResume existing = found.get();
        existing.setFilename("second.pdf");
        existing.setSource(UserResume.Source.paste);
        existing.setMediaType("text/plain");
        resumeRepository.save(existing);

        Optional<UserResume> updated = resumeRepository.findByUser(user);
        assertThat(updated).isPresent();
        assertThat(updated.get().getFilename()).isEqualTo("second.pdf");
        assertThat(updated.get().getSource()).isEqualTo(UserResume.Source.paste);
        assertThat(resumeRepository.count()).isEqualTo(1);

        resumeRepository.deleteByUser(user);
        assertThat(resumeRepository.findByUser(user)).isEmpty();
        assertThat(resumeRepository.count()).isEqualTo(0);
    }
}
