package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.swing.JTextField;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormFieldTest {

    @Test
    void createsEditableField() {
        JTextField component = new JTextField();
        FormField field = FormField.of("name", null, component);

        assertEquals("name", field.getProperty());
        assertEquals("name", field.getLabel());
        assertSame(component, field.getComponent());
        assertFalse(field.isReadOnly());
    }

    @Test
    void customReaderWriterAndReadOnly() {
        JTextField component = new JTextField();
        AtomicReference<String> written = new AtomicReference<>();
        FormField field = FormField.of("name", "姓名", component)
                .readOnly()
                .reader(c -> "read")
                .writer((c, value) -> written.set(String.valueOf(value)));

        assertTrue(field.isReadOnly());
        assertEquals("read", field.getReader().apply(component));
        field.getWriter().accept(component, "value");
        assertEquals("value", written.get());
    }
}
