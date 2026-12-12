package com.jinloes.cryptography.password;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {
    // Low iteration count keeps the test fast; production uses RECOMMENDED_ITERATIONS.
    private final PasswordHasher hasher = new PasswordHasher(1_000);

    @Test
    void verifiesCorrectPasswordOnly() throws Exception {
        String stored = hasher.hash("correct horse".toCharArray());

        assertThat(stored).startsWith("pbkdf2-sha256$1000$");
        assertThat(hasher.verify("correct horse".toCharArray(), stored)).isTrue();
        assertThat(hasher.verify("correct horsf".toCharArray(), stored)).isFalse();
    }

    @Test
    void saltMakesEqualPasswordsHashDifferently() throws Exception {
        assertThat(hasher.hash("same".toCharArray())).isNotEqualTo(hasher.hash("same".toCharArray()));
    }

    @Test
    void flagsWeakParametersForRehash() throws Exception {
        String weak = new PasswordHasher(10).hash("pw".toCharArray());

        assertThat(hasher.needsRehash(weak)).isTrue();
        assertThat(hasher.needsRehash(hasher.hash("pw".toCharArray()))).isFalse();
        assertThat(hasher.needsRehash("md5$deadbeef")).isTrue();
        assertThat(hasher.needsRehash("argon2id$1000$aa$bb")).isTrue();
        assertThat(hasher.verify("pw".toCharArray(), "md5$deadbeef")).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), "argon2id$1000$aa$bb")).isFalse();
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new PasswordHasher(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void handlesMalformedHashesWithoutThrowingUncheckedExceptions() throws Exception {
        String valid = hasher.hash("pw".toCharArray());
        assertThat(hasher.verify("pw".toCharArray(), null)).isFalse();
        assertThat(hasher.verify(null, valid)).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), valid + "$")).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), "pbkdf2-sha256$notanint$AAAA$BBBB")).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), "pbkdf2-sha256$0$AAAA$BBBB")).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), "pbkdf2-sha256$-5$AAAA$BBBB")).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), "pbkdf2-sha256$1000$***invalid***$BBBB")).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), "pbkdf2-sha256$1000$$BBBB")).isFalse();
        assertThat(hasher.verify("pw".toCharArray(), "pbkdf2-sha256$1000$AAAA$")).isFalse();

        assertThat(hasher.needsRehash(null)).isTrue();
        assertThat(hasher.needsRehash(valid + "$")).isTrue();
        assertThat(hasher.needsRehash("pbkdf2-sha256$notanint$AAAA$BBBB")).isTrue();
        assertThat(hasher.needsRehash("pbkdf2-sha256$0$AAAA$BBBB")).isTrue();
        assertThat(hasher.needsRehash("pbkdf2-sha256$-1$AAAA$BBBB")).isTrue();
        assertThat(hasher.needsRehash("pbkdf2-sha256$1000$***invalid***$BBBB")).isTrue();
        assertThat(hasher.needsRehash("pbkdf2-sha256$1000$$BBBB")).isTrue();
        assertThat(hasher.needsRehash("pbkdf2-sha256$1000$AAAA$")).isTrue();
    }
}
