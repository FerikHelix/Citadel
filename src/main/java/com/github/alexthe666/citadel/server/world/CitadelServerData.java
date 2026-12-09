package com.github.alexthe666.citadel.server.world;

import com.github.alexthe666.citadel.server.tick.ServerTickRateTracker;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

public class CitadelServerData extends SavedData {

    private static final Identifier ID = Identifier.parse("citadel:citadel_world_data");

    private final MinecraftServer server;

    private ServerTickRateTracker tickRateTracker = null;

    public CitadelServerData(MinecraftServer server) {
        super();
        this.server = server;
    }

    public CitadelServerData(MinecraftServer server, ServerTickRateTracker tickRateTracker) {
        this(server);
        this.tickRateTracker = tickRateTracker;
    }

    public static SavedDataType<CitadelServerData> type() {
        return new SavedDataType<>(
            ID,
            (ServerLevel level) -> new CitadelServerData(level.getServer()),
            (ServerLevel level) -> codec(level.getServer())
        );
    }

    private static Codec<CitadelServerData> codec(MinecraftServer server) {
        return CompoundTag.CODEC.xmap(
            tag -> {
                CompoundTag trackerTag = tag.getCompoundOrEmpty("TickRateTracker");
                ServerTickRateTracker tracker = trackerTag.isEmpty()
                    ? new ServerTickRateTracker(server)
                    : new ServerTickRateTracker(server, trackerTag);
                return new CitadelServerData(server, tracker);
            },
            data -> {
                CompoundTag tag = new CompoundTag();
                if (data.tickRateTracker != null) {
                    tag.put("TickRateTracker", data.tickRateTracker.toTag());
                }
                return tag;
            }
        );
    }

    public static CitadelServerData get(MinecraftServer server) {
        SavedDataStorage storage = server.overworld().getDataStorage();
        CitadelServerData data = storage.computeIfAbsent(type());
        data.setDirty();
        return data;
    }

    public ServerTickRateTracker getOrCreateTickRateTracker() {
        if (tickRateTracker == null) {
            tickRateTracker = new ServerTickRateTracker(server);
        }
        return tickRateTracker;
    }
}
