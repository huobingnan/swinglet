package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.awt.Container;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JTransferTest {

    @Test
    void distributesInitialTargetKeys() {
        JTransfer<String> transfer = new JTransfer<>();
        transfer.setItems(List.of(
                TransferItem.of("a", "A"),
                TransferItem.of("b", "B"),
                TransferItem.of("c", "C")));
        transfer.setTargetKeys(List.of("b"));

        assertEquals(List.of("a", "c"), transfer.getSourceValues());
        assertEquals(List.of("b"), transfer.getTargetValues());
    }

    @Test
    void movesSelectedItemsAndNotifies() {
        JTransfer<String> transfer = new JTransfer<>();
        transfer.setItems(List.of(
                TransferItem.of("a", "A"),
                TransferItem.of("b", "B")));
        List<List<String>> calls = new ArrayList<>();
        transfer.setOnChange((source, target) -> calls.add(target));

        transfer.selectSourceKeys(List.of("a"));
        transfer.moveSelectedToTarget();

        assertEquals(List.of("a"), transfer.getTargetValues());
        assertEquals(List.of("b"), transfer.getSourceValues());
        assertEquals(1, calls.size());

        transfer.selectTargetKeys(List.of("a"));
        transfer.moveSelectedToSource();
        assertEquals(List.of("a", "b"), transfer.getSourceValues());
        assertEquals(List.of(), transfer.getTargetValues());
    }

    @Test
    void disabledItemCannotBeMoved() {
        JTransfer<String> transfer = new JTransfer<>();
        transfer.setItems(List.of(
                TransferItem.of("a", "A").disabled(true),
                TransferItem.of("b", "B")));
        transfer.selectSourceKeys(List.of("a"));
        transfer.moveSelectedToTarget();

        assertTrue(transfer.getTargetValues().isEmpty());
        assertEquals(List.of("a", "b"), transfer.getSourceValues());
    }

    @Test
    void moveButtonsAreStackedVertically() {
        JTransfer<String> transfer = new JTransfer<>();
        transfer.setItems(List.of(
                TransferItem.of("a", "A"),
                TransferItem.of("b", "B")));
        transfer.setSize(800, 400);
        layoutRecursively(transfer);

        List<JButton> arrows = new ArrayList<>();
        collectArrowButtons(transfer, arrows);

        assertEquals(2, arrows.size());
        assertEquals(arrows.get(0).getX(), arrows.get(1).getX());
        assertTrue(arrows.get(0).getY() < arrows.get(1).getY());
    }

    @Test
    void duplicatesAreIgnored() {
        JTransfer<String> transfer = new JTransfer<>();
        transfer.setItems(List.of(
                TransferItem.of("a", "A"),
                TransferItem.of("a", "A2"),
                TransferItem.of("b", "B")));

        assertEquals(2, transfer.getSourceItems().size());
        assertEquals("A", transfer.getSourceItems().get(0).getTitle());
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }

    private static void collectArrowButtons(Component component, List<JButton> target) {
        if (component instanceof JButton button
                && ("›".equals(button.getText()) || "‹".equals(button.getText()))) {
            target.add(button);
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                collectArrowButtons(child, target);
            }
        }
    }
}
