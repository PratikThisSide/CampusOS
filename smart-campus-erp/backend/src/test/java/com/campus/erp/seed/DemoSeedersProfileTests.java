package com.campus.erp.seed;

import com.campus.erp.knowledge.KnowledgeSeeder;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;

import static org.assertj.core.api.Assertions.assertThat;

class DemoSeedersProfileTests {

    @Test
    void attendanceSeederRequiresExplicitDevelopmentProfileAndDemoFlag() {
        assertDevelopmentDemoOnly(DemoAttendanceSeeder.class, "dev", "demo");
    }

    @Test
    void knowledgeSeederRequiresExplicitDevelopmentProfileAndDemoFlag() {
        assertDevelopmentDemoOnly(KnowledgeSeeder.class, "dev");
    }

    private void assertDevelopmentDemoOnly(Class<?> seederType, String... expectedProfiles) {
        Profile profile = seederType.getAnnotation(Profile.class);
        ConditionalOnProperty flag = seederType.getAnnotation(ConditionalOnProperty.class);

        assertThat(profile).isNotNull();
        assertThat(profile.value()).containsExactly(expectedProfiles);
        assertThat(flag).isNotNull();
        assertThat(flag.name()).containsExactly("campus.demo-seed-enabled");
        assertThat(flag.havingValue()).isEqualTo("true");
        assertThat(flag.matchIfMissing()).isFalse();
    }
}

