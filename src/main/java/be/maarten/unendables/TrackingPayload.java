package be.maarten.unendables;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record TrackingPayload(List<Integer> enemies, List<Integer> targets) implements CustomPacketPayload {
    public static final Type<TrackingPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Unendables.MODID, "tracking"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TrackingPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), TrackingPayload::enemies,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), TrackingPayload::targets, TrackingPayload::new);
    @Override public Type<TrackingPayload> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) { event.registrar("1").playToClient(TYPE, CODEC); }
}
