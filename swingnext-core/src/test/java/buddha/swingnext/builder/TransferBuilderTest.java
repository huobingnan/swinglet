package buddha.swingnext.builder;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.JTransfer;
import buddha.swingnext.component.TransferItem;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferBuilderTest {

    @Test
    void buildsConfiguredTransfer() {
        JTransfer<String> transfer = SwingNext.transfer(List.of(
                        TransferItem.of("a", "Alice"),
                        TransferItem.of("b", "Bob")))
                .targetKeys(List.of("b"))
                .titles("Source", "Target")
                .showSearch(false)
                .showSelectAll(false)
                .onChange((source, target) -> {
                })
                .build();

        assertEquals(List.of("a"), transfer.getSourceValues());
        assertEquals(List.of("b"), transfer.getTargetValues());
        assertEquals(2, transfer.getSourceItems().size() + transfer.getTargetItems().size());
        assertTrue(transfer.getSourceItems().get(0).getTitle().equals("Alice"));
    }
}
