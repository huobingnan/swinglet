package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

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
    void duplicatesAreIgnored() {
        JTransfer<String> transfer = new JTransfer<>();
        transfer.setItems(List.of(
                TransferItem.of("a", "A"),
                TransferItem.of("a", "A2"),
                TransferItem.of("b", "B")));

        assertEquals(2, transfer.getSourceItems().size());
        assertEquals("A", transfer.getSourceItems().get(0).getTitle());
    }
}
