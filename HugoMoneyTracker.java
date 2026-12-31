package de.hugosmp.tracker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import java.nio.file.Path;
import java.time.LocalDate;

public final class HugoMoneyTracker implements ClientModInitializer {
    public static final String MOD_ID = "hugosmp_money_tracker";
    private static Ledger ledger;
    private static KeyMapping openKey;

    @Override public void onInitializeClient() {
        Path data = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("hugosmp-money-tracker.log");
        ledger = new Ledger(data);
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.hugosmp_money_tracker.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyMapping.Category.MISC));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (message == null) return;
            TransactionParser.parse(message.getString()).ifPresent(ledger::add);
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) client.setScreen(new TrackerScreen());
        });
    }

    /** Screen deliberately stays client-side; it never sends money-changing commands. */
    private static final class TrackerScreen extends Screen {
        TrackerScreen() { super(Component.literal("HugoSMP Money Tracker")); }

        @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            this.renderBackground(g, mouseX, mouseY, delta);
            int x = this.width / 2 - 150;
            int y = this.height / 2 - 105;
            g.fill(x, y, x + 300, y + 210, 0xEE171522);
            g.fill(x, y, x + 300, y + 2, 0xFF8A43D6);
            g.drawString(this.font, "HUGOSMP MONEY TRACKER", x + 14, y + 12, 0xFFFFFFFF);
            LocalDate today = LocalDate.now();
            long income = ledger.income(today), expenses = ledger.expenses(today), profit = income - expenses;
            g.drawString(this.font, "HEUTE · " + today, x + 14, y + 36, 0xFFB8B4C7);
            g.drawString(this.font, "Einnahmen:  +" + money(income) + " $", x + 14, y + 62, 0xFF55E08A);
            g.drawString(this.font, "Ausgaben:   -" + money(expenses) + " $", x + 14, y + 82, 0xFFFF6666);
            g.drawString(this.font, "Profit:      " + (profit >= 0 ? "+" : "-") + money(Math.abs(profit)) + " $", x + 14, y + 106, profit >= 0 ? 0xFF55E08A : 0xFFFF6666);
            g.drawString(this.font, "Gespeicherte Transaktionen: " + ledger.all().size(), x + 14, y + 140, 0xFFFFFFFF);
            g.drawString(this.font, "Chat-Log wird automatisch mitgelesen.", x + 14, y + 160, 0xFFB8B4C7);
            g.drawString(this.font, "ESC zum Schließen", x + 14, y + 188, 0xFF8A43D6);
            super.render(g, mouseX, mouseY, delta);
        }
        private static String money(long value) { return String.format(java.util.Locale.GERMANY, "%,d", value); }
        @Override public boolean isPauseScreen() { return false; }
    }
}
