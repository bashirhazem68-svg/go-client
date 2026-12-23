package go.client;

import go.client.mixin.CameraAccessor;
import go.client.mixin.ClientAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class GoClient implements ClientModInitializer {
    private boolean shiftWas, middleWas;

    public static boolean isFriend(Entity e) {
        return Config.FRIENDLIST.on && e instanceof PlayerEntity p && Config.FRIENDS.contains(p.getGameProfile().name());
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(Identifier.of("goclient", "nametags"), (ctx, counter) -> nametags(ctx));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            if (isFriend(entity) && Config.FRIENDLIST.get(1) == 1) return ActionResult.FAIL;
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient mc) {
        boolean shift = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (shift && !shiftWas && mc.currentScreen == null) mc.setScreen(new ClickGui());
        shiftWas = shift;
        if (mc.player == null || mc.world == null) return;

        boolean middle = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
        if (middle && !middleWas && mc.currentScreen == null && Config.FRIENDLIST.on && Config.FRIENDLIST.get(0) == 1
                && mc.targetedEntity instanceof PlayerEntity p) {
            String name = p.getGameProfile().name();
            if (!Config.FRIENDS.remove(name)) Config.FRIENDS.add(name);
            Config.save();
        }
        middleWas = middle;

        if (Config.FASTXP.on && mc.player.getMainHandStack().isOf(Items.EXPERIENCE_BOTTLE)) {
            ClientAccessor a = (ClientAccessor) mc;
            a.setItemUseCooldown(Math.min(a.getItemUseCooldown(), Config.FASTXP.get(0)));
        }

        // Crystal optimizer: remove the crystal locally as soon as you hit it.
        if (Config.CRYSTAL.on && mc.options.attackKey.isPressed() && mc.targetedEntity instanceof EndCrystalEntity c
                && c.age > 0 && mc.player.handSwinging) {
            mc.world.removeEntity(c.getId(), Entity.RemovalReason.DISCARDED);
        }
    }

    private void nametags(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.TAGS.on || mc.world == null || mc.player == null || mc.options.hudHidden) return;
        Camera cam = mc.gameRenderer.getCamera();
        Vec3d camPos = ((CameraAccessor) cam).getPosition();
        Vec3d forward = Vec3d.fromPolar(cam.getPitch(), cam.getYaw());
        Vec3d right = Vec3d.fromPolar(0, cam.getYaw() + 90);
        Vec3d up = right.crossProduct(forward);
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        double focal = (h / 2.0) / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2);
        float delta = mc.getRenderTickCounter().getTickProgress(false);
        int range = Config.TAGS.get(1);

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || p.isInvisibleTo(mc.player) || p.isSneaking() || mc.player.distanceTo(p) > range
                    || !mc.player.canSee(p)) continue;
            Vec3d rel = p.getLerpedPos(delta).add(0, p.getHeight() + 0.5, 0).subtract(camPos);
            double depth = rel.dotProduct(forward);
            if (depth < 0.1) continue;
            int x = (int) (w / 2.0 + rel.dotProduct(right) / depth * focal);
            int y = (int) (h / 2.0 - rel.dotProduct(up) / depth * focal);

            int hearts = (int) Math.ceil((p.getHealth() + p.getAbsorptionAmount()) / 2);
            String text = p.getGameProfile().name() + "  " + hearts;
            int half = mc.textRenderer.getWidth(text) / 2 + 3;
            ctx.fill(x - half, y - 2, x + half, y + 10, 0x90000000);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, text, x, y, isFriend(p) ? 0xFF55FF55 : 0xFFFFFFFF);

            if (Config.TAGS.get(0) == 1) {
                int ix = x - 32;
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack stack = p.getEquippedStack(slot);
                    if (!stack.isEmpty()) ctx.drawItem(stack, ix, y - 20);
                    ix += 16;
                }
            }
        }
    }
}
