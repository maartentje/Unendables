package be.maarten.unendables;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record TotemCooldownPayload(int ticks) implements CustomPacketPayload {
    public static final Type<TotemCooldownPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Unendables.MODID, "totem_cooldown"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TotemCooldownPayload> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, TotemCooldownPayload::ticks, TotemCooldownPayload::new);
    @Override public Type<TotemCooldownPayload> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) { event.registrar("1").playToClient(TYPE, CODEC); }
}
