package id.fourstones.client;

import id.fourstones.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.UUID;

public class FourStonesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding activate = key("activate", GLFW.GLFW_KEY_R);
        KeyBinding ultimate = key("ultimate", GLFW.GLFW_KEY_G);
        ClientTickEvents.END_CLIENT_TICK.register(FlightAnim::tick);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (activate.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(FourStones.ACTIVATE, PacketByteBufs.create());
            }
            while (ultimate.wasPressed()) {
                if (client.player != null) ClientPlayNetworking.send(FourStones.ULTIMATE, PacketByteBufs.create());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(FourStones.SYNC, (client, handler, buf, sender) -> {
            UUID id = buf.readUuid();
            var info = new ClientState.Info(Power.byIndex(buf.readInt()), buf.readInt(), buf.readInt(), buf.readInt());
            client.execute(() -> ClientState.PLAYERS.put(id, info));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientState.PLAYERS.clear();
            FlightAnim.clear();
        });

        for (Power p : Power.values()) {
            EntityModelLayerRegistry.registerModelLayer(BossModel.LAYERS.get(p), () -> BossModel.data(p));
            EntityRendererRegistry.register(Content.BOSSES.get(p), ctx -> new BossRenderer(ctx, p));
        }
        EntityRendererRegistry.register(Content.THORN_SPIKE, ThornSpikeRenderer::new);
        ModelPredicateProviderRegistry.register(Content.TIME_BOW, new Identifier("pulling"),
                (stack, world, entity, seed) -> entity != null && entity.isUsingItem()
                        && entity.getActiveItem() == stack ? 1f : 0f);
        ModelPredicateProviderRegistry.register(Content.TIME_BOW, new Identifier("pull"),
                (stack, world, entity, seed) -> entity == null || entity.getActiveItem() != stack ? 0f
                        : (stack.getMaxUseTime() - entity.getItemUseTimeLeft()) / 20f);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof PlayerEntityRenderer player) helper.register(new PowerGear(player));
        });

        HudRenderCallback.EVENT.register((draw, delta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            ClientState.Info info = ClientState.PLAYERS.get(mc.player.getUuid());
            if (info == null) return;
            if (info.power() == null) {
                if (info.cooldown() > 0) draw.drawTextWithShadow(mc.textRenderer,
                        Text.translatable("hud.fourstones.cooldown", info.cooldown() / 20 + 1), 8, 8, 0xAAAAAA);
                return;
            }
            Power p = info.power();
            int sec = (info.ticks() + 19) / 20;
            draw.fill(4, 4, 134, 44, 0x90000000);
            draw.drawTextWithShadow(mc.textRenderer, Text.translatable("item.fourstones." + p.id + "_stone"), 8, 8, p.color);
            draw.drawTextWithShadow(mc.textRenderer,
                    Text.literal(String.format("%02d:%02d", sec / 60, sec % 60)), 8, 19, 0xFFFFFF);
            Text ult = info.ultimate() > 0 ? Text.literal("Ultimate " + (info.ultimate() / 20 + 1) + "s")
                    : Text.translatable("hud.fourstones.ready", ultimate.getBoundKeyLocalizedText());
            draw.drawTextWithShadow(mc.textRenderer, ult, 48, 19, 0xCCCCCC);
            int width = (int) (122 * Math.min(1f, info.ticks() / (float) (Math.max(1, Config.durationSeconds) * 20)));
            draw.fill(8, 34, 130, 39, 0xFF333333);
            draw.fill(8, 34, 8 + width, 39, 0xFF000000 | p.color);
        });
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fourstones." + name, InputUtil.Type.KEYSYM, code, "category.fourstones"));
    }
}
