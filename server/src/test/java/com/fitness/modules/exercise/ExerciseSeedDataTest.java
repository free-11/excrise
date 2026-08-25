package com.fitness.modules.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExerciseSeedDataTest {

    @Test
    void built_in_exercise_seed_is_complete_typed_and_idempotent() throws Exception {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:h2:mem:exercise-seed;MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "")) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/schema.sql"));
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO exercises (name, category, tracking_type, is_custom) " +
                                "VALUES ('我的自定义有氧', '有氧', 'strength', 1)");
            }
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/data.sql"));
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/data.sql"));

            assertEquals(300, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE is_custom = 0"));
            assertEquals(300, scalar(connection,
                    "SELECT COUNT(DISTINCT name) FROM exercises WHERE is_custom = 0"));
            assertEquals(0, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE is_custom = 0 " +
                            "AND (name_en IS NULL OR name_en = '' OR category IS NULL OR muscle_group IS NULL " +
                            "OR equipment IS NULL OR tracking_type IS NULL)"));
            assertEquals(0, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE is_custom = 0 " +
                            "AND category NOT IN ('热身', '训练', '拉伸')"));
            assertEquals(30, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE is_custom = 0 AND category = '热身'"));
            assertEquals(240, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE is_custom = 0 AND category = '训练'"));
            assertEquals(30, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE is_custom = 0 AND category = '拉伸'"));
            assertEquals(0, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE is_custom = 0 " +
                            "AND tracking_type NOT IN ('strength', 'reps', 'duration', 'cardio', 'stretch')"));
            assertEquals("duration", text(connection,
                    "SELECT tracking_type FROM exercises WHERE name = '跑步机爬坡' AND is_custom = 0"));
            assertEquals("reps", text(connection,
                    "SELECT tracking_type FROM exercises WHERE name = '健腹轮' AND is_custom = 0"));
            assertEquals(1, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE name = '史密斯平板卧推' AND is_custom = 0"));
            assertEquals(1, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE name = '宽握高位下拉' AND is_custom = 0"));
            assertEquals(1, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE name = '俯卧腿弯举' AND is_custom = 0"));
            assertEquals(1, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE name = '绳索锤式弯举' AND is_custom = 0"));
            assertEquals(1, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE name = '弹力带肩部绕环' AND category = '热身'"));
            assertEquals(1, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE name = '世界最佳拉伸' AND category = '热身'"));
            assertEquals(1, scalar(connection,
                    "SELECT COUNT(*) FROM exercises WHERE name = '泡沫轴背阔肌放松' AND category = '拉伸'"));
            assertEquals("strength", text(connection,
                    "SELECT tracking_type FROM exercises WHERE name = '我的自定义有氧' AND is_custom = 1"));
        }
    }

    private long scalar(Connection connection, String sql) throws Exception {
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getLong(1);
        }
    }

    private String text(Connection connection, String sql) throws Exception {
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getString(1);
        }
    }
}
