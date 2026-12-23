package visuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import static visuals.Config.Module.*;

public class Visuals implements ClientModInitializer {
    private static LivingEntity target;
    private static long targetUntil;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.visuals.menu", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.gui.setScreen(new MenuScreen());
            var p = mc.player;
            if (p == null || mc.level == null || !TRAIL.on) return;
            double dx = p.getX() - p.xOld, dz = p.getZ() - p.zOld;
            if (dx * dx + dz * dz > 0.01)
                mc.level.addParticle(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0.01, 0);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof LivingEntity living) {
                target = living;
                targetUntil = System.currentTimeMillis() + 4000;
                Minecraft mc = Minecraft.getInstance();
                if (HIT.on && mc.level != null) {
                    for (int i = 0; i < 20; i++) {
                        mc.level.addParticle(ParticleTypes.ENCHANTED_HIT,
                                living.getX(), living.getY() + living.getBbHeight() / 2, living.getZ(),
                                Math.random() - 0.5, Math.random() - 0.3, Math.random() - 0.5);
                    }
                }
            }
            return InteractionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visuals", "hud"), Visuals::draw);
    }

    private static int color() {
        if (!RAINBOW.on) return 0xFF55CCFF;
        float hue = (System.currentTimeMillis() % 4000) / 4000f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.6f, 1f);
    }

    private static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null) return;
        int w = g.guiWidth(), h = g.guiHeight(), c = color();

        if (WATERMARK.on) panel(g, 4, 4, "Visuals 1.0", c);
        if (INFO.on) {
            panel(g, 4, 20, "FPS: " + mc.getFps(), c);
            panel(g, 4, 36, String.format("XYZ: %.0f %.0f %.0f", p.getX(), p.getY(), p.getZ()), c);
        }
        if (KEYS.on) {
            var o = mc.options;
            key(g, 26, 56, 20, "W", o.keyUp, c);
            key(g, 4, 78, 20, "A", o.keyLeft, c);
            key(g, 26, 78, 20, "S", o.keyDown, c);
            key(g, 48, 78, 20, "D", o.keyRight, c);
            key(g, 4, 100, 31, "ЛКМ", o.keyAttack, c);
            key(g, 37, 100, 31, "ПКМ", o.keyUse, c);
        }
        if (ARMOR.on) {
            int y = h / 2 - 36;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = p.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    g.item(stack, w - 22, y);
                    g.itemDecorations(mc.font, stack, w - 22, y);
                }
                y += 18;
            }
        }
        if (CROSSHAIR.on) g.fill(w / 2 - 1, h / 2 - 1, w / 2 + 1, h / 2 + 1, c);
        if (TARGET.on && target != null && target.isAlive() && System.currentTimeMillis() < targetUntil) {
            int x = w / 2 + 20, y = h / 2 + 10;
            float part = Math.clamp(target.getHealth() / target.getMaxHealth(), 0f, 1f);
            g.fill(x, y, x + 120, y + 30, 0x90000000);
            g.text(mc.font, target.getName().getString(), x + 5, y + 5, 0xFFFFFFFF, true);
            g.fill(x + 5, y + 19, x + 115, y + 24, 0xFF333333);
            g.fill(x + 5, y + 19, x + 5 + (int) (110 * part), y + 24, c);
        }
    }

    private static void panel(GuiGraphicsExtractor g, int x, int y, String text, int c) {
        var font = Minecraft.getInstance().font;
        g.fill(x, y, x + font.width(text) + 10, y + 14, 0x90000000);
        g.fill(x, y, x + 2, y + 14, c);
        g.text(font, text, x + 6, y + 3, 0xFFFFFFFF, true);
    }

    private static void key(GuiGraphicsExtractor g, int x, int y, int w, String name, KeyMapping k, int c) {
        var font = Minecraft.getInstance().font;
        g.fill(x, y, x + w, y + 20, k.isDown() ? c : 0x90000000);
        g.text(font, name, x + (w - font.width(name)) / 2, y + 6, 0xFFFFFFFF, true);
    }
}
