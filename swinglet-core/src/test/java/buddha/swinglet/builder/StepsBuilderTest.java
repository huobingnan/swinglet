package buddha.swinglet.builder;

import buddha.swinglet.component.JSteps;
import buddha.swinglet.component.StepStatus;
import buddha.swinglet.component.StepsOrientation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StepsBuilderTest {

    @Test
    void buildsConfiguredSteps() {
        JSteps steps = new StepsBuilder()
                .current(1)
                .vertical()
                .small()
                .clickable(true)
                .item("One", "First")
                .item("Two", "Second")
                .item("Three")
                .build();

        assertEquals(1, steps.getCurrent());
        assertEquals(StepsOrientation.VERTICAL, steps.getOrientation());
        assertTrue(steps.isSmall());
        assertTrue(steps.isClickable());
        assertEquals(3, steps.getItems().size());
        assertEquals("First", steps.getItems().get(0).getDescription());
        assertEquals(StepStatus.FINISH, steps.getStatus(0));
        assertEquals(StepStatus.PROCESS, steps.getStatus(1));
    }
}
