package com.xwyyds;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.xwyyds.support.PermissionActions;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

public class PermissionActionsTests {

    private final String[] all = new String[]{"*"};
    private final String[] actionNamesWithAll = new String[]{"read", "write", "*"};
    private final String[] actionNames = new String[]{"read", "write"};
    private final String[] actionNames2 = new String[]{"read", "write", "delete"};
    private final String[] actionNamesWithNull = new String[]{"read", "write", null};
    private final String[] actionNamesWithNullString = new String[]{"read", "write", ""};
    private final String[] actionNamesWithWhitespace = new String[]{"read", "write", "   "};
    private final String[] actionNamesWithUntrim = new String[]{" read  ", "  write "};


    @Test
    void ofNullActions() {
        assertThat(of(null).equals(PermissionActions.NONE)).isTrue();
        assertThat(of(new String[]{}).equals(PermissionActions.NONE)).isTrue();
        assertThat(of(new String[]{null}).equals(PermissionActions.NONE)).isTrue();
        assertThat(of(new String[]{null, null}).equals(PermissionActions.NONE)).isTrue();
    }

    @Test
    void ofActions() {
        assertThat(of(actionNames).contains("read")).isTrue();
        assertThat(of(actionNames).contains("delete")).isFalse();

        assertThat(of(actionNames).equals(of(actionNamesWithUntrim))).isTrue();
        assertThat(of(actionNames).equals(of(actionNamesWithNull))).isTrue();

        assertThat(of(actionNames2).containsAll(of(actionNames))).isTrue();

        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> of(actionNamesWithNullString)).withMessage("Action name must not be empty");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> of(actionNamesWithWhitespace)).withMessage("Action name must not be empty");

        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> of(actionNames).getAll().add(new Action("read")));
    }

    @Test
    void toStringTest() {
        assertThat(PermissionActions.NONE.toString()).isEqualTo("PermissionActions.NONE");
        assertThat(of(actionNames).toString()).isEqualTo("PermissionActions[read, write]");
        assertThat(of(actionNamesWithUntrim).toString()).isEqualTo("PermissionActions[read, write]");
        assertThat(of(actionNamesWithNull).toString()).isEqualTo("PermissionActions[read, write]");

    }

    @Test
    void testAll() {
        assertThat(of(all).size()).isEqualTo(Integer.MAX_VALUE);

        assertThat(of(all).contains("666")).isTrue();
        assertThat(of(actionNamesWithAll) == PermissionActions.ALL).isTrue();

        assertThat(of(actionNamesWithAll).contains("666")).isTrue();
        assertThat(of(all).containsAll(of(actionNames))).isTrue();

        assertThat(of(actionNames2).containsAll(actionNames)).isTrue();
        assertThat(of(actionNames).containsAll(actionNames2)).isFalse();

        assertThat(of(actionNames2).containsAll(of(actionNames))).isTrue();
        assertThat(of(actionNames).containsAll(of(actionNames2))).isFalse();


    }

    private Actions of(@Nullable String[] actionNames) {
        return PermissionActions.of(actionNames);
    }
}
