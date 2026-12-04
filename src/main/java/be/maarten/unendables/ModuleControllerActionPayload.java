package be.maarten.unendables;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record ModuleControllerActionPayload(boolean toggle) implements CustomPacketPayload {
    public static final Type<ModuleControllerActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Unendables.MODID, "controller_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ModuleControllerActionPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ModuleControllerActionPayload::toggle, ModuleControllerActionPayload::new);

    @Override public Type<ModuleControllerActionPayload> type() { return TYPE; }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) context.enqueueWork(() -> ModuleControllerActions.handle(player, payload.toggle()));
        });
    }
}
