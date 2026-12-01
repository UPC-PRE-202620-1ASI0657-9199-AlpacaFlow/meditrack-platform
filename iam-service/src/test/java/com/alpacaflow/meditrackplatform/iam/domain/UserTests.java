package com.alpacaflow.meditrackplatform.iam.domain;

import com.alpacaflow.meditrackplatform.iam.domain.model.aggregates.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests of the User aggregate: domain rules only, without database or Spring context.
 */
class UserTests {

    @Test
    void newUserKeepsEmailPasswordAndRole() {
        var user = new User("lucia.perez@meditrack.com", "hashed-password", "relative");

        assertThat(user.getEmail()).isEqualTo("lucia.perez@meditrack.com");
        assertThat(user.getPassword()).isEqualTo("hashed-password");
        assertThat(user.getRole()).isEqualTo("relative");
    }

    @Test
    void roleIsOptional() {
        var user = new User("lucia.perez@meditrack.com", "hashed-password");

        assertThat(user.getRole()).isNull();
    }

    @Test
    void rejectsBlankEmailOrPassword() {
        assertThatThrownBy(() -> new User(" ", "hashed-password")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new User(null, "hashed-password")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new User("lucia.perez@meditrack.com", "")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updatesEmailPasswordAndRole() {
        var user = new User("lucia.perez@meditrack.com", "hashed-password", "relative");

        user.updateEmail("lucia@meditrack.com").updatePassword("new-hash").updateRole("doctor");

        assertThat(user.getEmail()).isEqualTo("lucia@meditrack.com");
        assertThat(user.getPassword()).isEqualTo("new-hash");
        assertThat(user.getRole()).isEqualTo("doctor");
    }

    @Test
    void updatesRejectBlankEmailOrPassword() {
        var user = new User("lucia.perez@meditrack.com", "hashed-password", "relative");

        assertThatThrownBy(() -> user.updateEmail("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> user.updatePassword(null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(user.getEmail()).isEqualTo("lucia.perez@meditrack.com");
    }
}
