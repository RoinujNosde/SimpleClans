package net.sacredlabyrinth.phaed.simpleclans;

import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ChatBlockTest {

    private static final String HEX = "§x§c§2§0§e§a§8";

    @Test
    void formatsLongAndShortRowsUsingTheSameRivalColumnWidth() {
        CommandSender sender = mock(CommandSender.class);
        ChatBlock block = new ChatBlock();
        block.addRow("A", repeat(HEX + "W", 110));
        block.addRow("B", "i");

        block.sendBlock(sender, 2);

        // "A " uses 10 pixels, leaving room for 51 six-pixel letters and the next invisible code.
        verify(sender).sendMessage(new String[]{
                "A " + repeat(HEX + "W", 51) + HEX,
                "B i" + repeat(" ", 76)
        });
    }

    @Test
    @SuppressWarnings("deprecation")
    void cropsFromTheLeftUntilStrictlyBelowTheColumnWidth() {
        CommandSender sender = mock(CommandSender.class);
        ChatBlock block = new ChatBlock();
        block.setAlignment("r");
        block.setColumnSizes(null, 98); // 312 pixels, exactly 52 letters
        block.setCropRight(false);
        block.addRow(repeat("§aW", 60));

        block.sendBlock(sender, 1);

        // The row spacing pass adds three spaces to the remaining 306 pixels.
        verify(sender).sendMessage(new String[]{repeat("§aW", 51) + "   "});
    }

    @Test
    @SuppressWarnings("deprecation")
    void aColumnNarrowerThanOneLetterLeavesOnlyRowSpacing() {
        CommandSender sender = mock(CommandSender.class);
        ChatBlock block = new ChatBlock();
        block.setColumnSizes(null, 1); // 3 pixels
        block.addRow("W");

        block.sendBlock(sender, 1);

        verify(sender).sendMessage(new String[]{"   "});
    }

    @Test
    void roundsPaddingUpAndIgnoresColorCodes() {
        assertEquals("  ", ChatBlock.makeEmpty(HEX + "Wi"));
        assertEquals("   ", ChatBlock.makeEmpty("§aWi."));
        assertEquals("", ChatBlock.makeEmpty(HEX));
    }

    private static String repeat(String value, int count) {
        return String.join("", Collections.nCopies(count, value));
    }
}
