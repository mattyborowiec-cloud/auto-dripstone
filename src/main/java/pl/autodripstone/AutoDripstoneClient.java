package pl.autodripstone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.*;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

public class AutoDripstoneClient implements ClientModInitializer {
    private boolean busy = false;

    @Override
    public void onInitializeClient() {
        UseBlockCallback.EVENT.register(this::onUse);
    }

    private ActionResult onUse(PlayerEntity user, World world, Hand hand, BlockHitResult hit) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (busy || !world.isClient || user != mc.player || hand != Hand.MAIN_HAND
                || mc.player.isSneaking() || mc.player.isSpectator()) return ActionResult.PASS;

        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof TrapdoorBlock) || state.isOf(Blocks.IRON_TRAPDOOR)
                || state.get(TrapdoorBlock.OPEN)
                || state.get(TrapdoorBlock.HALF) != BlockHalf.BOTTOM
                || !world.getBlockState(pos.down()).isAir()) return ActionResult.PASS;

        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.POINTED_DRIPSTONE)) { slot = i; break; }
        }
        if (slot == -1) return ActionResult.PASS;

        ClientPlayerEntity player = mc.player;
        int oldSlot = player.getInventory().selectedSlot;
        BlockHitResult click = new BlockHitResult(
                Vec3d.ofCenter(pos).add(0, -0.5, 0), Direction.DOWN, pos, false);
        busy = true;
        try {
            // 1. kucnij i postaw dripstone pod klapa
            player.getInventory().selectedSlot = slot;
            sneak(player, true);
            mc.interactionManager.interactBlock(player, Hand.MAIN_HAND, click);
            // 2. przestan kucac i otworz klape
            sneak(player, false);
            player.getInventory().selectedSlot = oldSlot;
            mc.interactionManager.interactBlock(player, Hand.MAIN_HAND, click);
            player.swingHand(Hand.MAIN_HAND);
        } finally {
            busy = false;
        }
        return ActionResult.FAIL; // zwykle klikniecie jest juz obsluzone
    }

    private void sneak(ClientPlayerEntity player, boolean on) {
        PlayerInput in = player.input.playerInput;
        player.input.playerInput = new PlayerInput(in.forward(), in.backward(), in.left(),
                in.right(), in.jump(), on, in.sprint());
        player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, on
                ? ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY
                : ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
    }
}
