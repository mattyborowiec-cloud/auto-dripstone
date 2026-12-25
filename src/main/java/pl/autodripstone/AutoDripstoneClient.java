package pl.autodripstone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.*;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import org.lwjgl.glfw.GLFW;

public class AutoDripstoneClient implements ClientModInitializer {
    private static final int MAX_HEIGHT = 20;   // jak wysoko nad celem szukac
    private static final double REACH = 4.5;    // zasieg klikniecia
    private boolean enabled = false;
    private int cooldown = 0;
    private KeyBinding toggle;

    @Override
    public void onInitializeClient() {
        toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autodripstone.toggle", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R, "category.autodripstone"));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        while (toggle.wasPressed()) {
            enabled = !enabled;
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("AutoDripstone: " + (enabled ? "ON" : "OFF")), true);
            }
        }
        if (cooldown > 0) { cooldown--; return; }
        if (!enabled || mc.player == null || mc.world == null
                || mc.interactionManager == null || mc.currentScreen != null
                || mc.player.isSneaking() || mc.player.isSpectator()) return;

        for (PlayerEntity target : mc.world.getPlayers()) {
            if (target == mc.player || !target.isAlive() || target.isSpectator() || target.isCreative()) continue;
            BlockPos trapdoor = findTrap(mc, target);
            if (trapdoor != null) {
                open(mc, trapdoor);
                cooldown = 10;
                return;
            }
        }
    }

    // Szuka: cel -> powietrze -> wiszacy dripstone -> zamknieta klapa (dolna polowa)
    private BlockPos findTrap(MinecraftClient mc, PlayerEntity target) {
        Box box = target.getBoundingBox().contract(0.01);
        int headY = MathHelper.floor(box.maxY);
        for (int x = MathHelper.floor(box.minX); x <= MathHelper.floor(box.maxX); x++) {
            for (int z = MathHelper.floor(box.minZ); z <= MathHelper.floor(box.maxZ); z++) {
                BlockPos.Mutable pos = new BlockPos.Mutable(x, headY, z);
                int limit = headY + MAX_HEIGHT;
                while (pos.getY() < limit && mc.world.getBlockState(pos).isAir()) pos.move(Direction.UP);
                if (!isStalactite(mc.world.getBlockState(pos))) continue;
                while (isStalactite(mc.world.getBlockState(pos))) pos.move(Direction.UP);

                BlockState state = mc.world.getBlockState(pos);
                if (state.getBlock() instanceof TrapdoorBlock && !state.isOf(Blocks.IRON_TRAPDOOR)
                        && !state.get(TrapdoorBlock.OPEN)
                        && state.get(TrapdoorBlock.HALF) == BlockHalf.BOTTOM
                        && mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) <= REACH * REACH) {
                    return pos.toImmutable();
                }
            }
        }
        return null;
    }

    private boolean isStalactite(BlockState state) {
        return state.isOf(Blocks.POINTED_DRIPSTONE)
                && state.get(Properties.VERTICAL_DIRECTION) == Direction.DOWN;
    }

    private void open(MinecraftClient mc, BlockPos pos) {
        Vec3d hit = Vec3d.ofCenter(pos).add(0, -0.4, 0);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND,
                new BlockHitResult(hit, Direction.DOWN, pos, false));
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
