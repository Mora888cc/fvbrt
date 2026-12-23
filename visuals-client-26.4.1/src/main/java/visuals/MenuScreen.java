package visuals;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Component.literal("Visuals")); }

    @Override
    protected void init() {
        int i = 0;
        for (Config.Module m : Config.Module.values()) {
            int x = width / 2 - 155 + (i % 2) * 160;
            int y = height / 2 - 60 + (i / 2) * 24;
            addRenderableWidget(Button.builder(label(m), button -> {
                m.on = !m.on;
                button.setMessage(label(m));
                Config.save();
            }).bounds(x, y, 150, 20).build());
            i++;
        }
    }

    private static Component label(Config.Module m) {
        return Component.literal(m.title + ": " + (m.on ? "§aВКЛ" : "§cВЫКЛ"));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
