package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JForm;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FormBuilderTest {

    @Test
    void buildsFormWithFieldsAndValidationHook() {
        JForm<User> form = SwingNext.form(new User())
                .field("name", "姓名", new JTextField())
                .display("id", "ID", new JLabel())
                .beforeSubmit(user -> null)
                .build();

        assertEquals(2, form.getFieldCount());
        assertNotNull(form.getBeforeSubmit());
    }

    public static class User {
        private String id;
        private String name;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
