package be.maarten.unendables;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record ModuleOverviewPayload(List<Identifier> modules) implements CustomPacketPayload {
    public static final Type<ModuleOverviewPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Unendables.MODID, "module_overview"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ModuleOverviewPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()), ModuleOverviewPayload::modules, ModuleOverviewPayload::new);

    @Override public Type<ModuleOverviewPayload> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) { event.registrar("1").playToClient(TYPE, CODEC); }
}
