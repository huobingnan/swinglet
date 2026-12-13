package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JStepsTest {

    @Test
    void derivesStatusFromCurrent() {
        JSteps steps = new JSteps();
        steps.setItems(java.util.List.of(
                StepItem.of("One"), StepItem.of("Two"), StepItem.of("Three")));
        steps.setCurrent(1);

        assertEquals(StepStatus.FINISH, steps.getStatus(0));
        assertEquals(StepStatus.PROCESS, steps.getStatus(1));
        assertEquals(StepStatus.WAIT, steps.getStatus(2));
        assertEquals(3, steps.getItems().size());
    }

    @Test
    void explicitStatusHasPriority() {
        JSteps steps = new JSteps();
        steps.setItems(java.util.List.of(
                StepItem.of("One").status(StepStatus.ERROR),
                StepItem.of("Two")));
        steps.setCurrent(0);

        assertEquals(StepStatus.ERROR, steps.getStatus(0));
    }

    @Test
    void currentIsClamped() {
        JSteps steps = new JSteps();
        steps.setItems(java.util.List.of(StepItem.of("One"), StepItem.of("Two")));
        steps.setCurrent(99);
        assertEquals(1, steps.getCurrent());
        steps.setCurrent(-5);
        assertEquals(0, steps.getCurrent());
    }

    @Test
    void configurationAndInvalidIndex() {
        JSteps steps = new JSteps();
        steps.setItems(java.util.List.of(StepItem.of("One")));
        steps.setOrientation(StepsOrientation.VERTICAL);
        steps.setSmall(true);
        steps.setClickable(true);

        assertEquals(StepsOrientation.VERTICAL, steps.getOrientation());
        assertTrue(steps.isSmall());
        assertTrue(steps.isClickable());
        assertThrows(IndexOutOfBoundsException.class, () -> steps.getStatus(1));
        steps.setClickable(false);
        assertFalse(steps.isClickable());
    }
}
