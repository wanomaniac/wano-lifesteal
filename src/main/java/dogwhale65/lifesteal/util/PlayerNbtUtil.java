package dogwhale65.lifesteal.util;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.File;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record PlayerNbtUtil(MinecraftServer server) {
    public boolean doesNbtPlayerDataExist(String name) {
        Optional<GameProfile> profile = Objects.requireNonNull(server.getApiServices().profileResolver().getProfileByName(name));
        if (profile.isEmpty()) return false;

        UUID uuid = profile.get().id();

        File file = new File(server.getSavePath(WorldSavePath.PLAYERDATA).toFile(),
                uuid.toString() + ".dat");

        return file.exists();
    }

    public void writeHealthToNbtPlayer(String name, double hearts) {
        Optional<GameProfile> profile = Objects.requireNonNull(server.getApiServices().profileResolver()).getProfileByName(name);
        if (profile.isEmpty()) return;

        UUID uuid = profile.get().id();

        File file = new File(server.getSavePath(WorldSavePath.PLAYERDATA).toFile(),
                uuid.toString() + ".dat");

        if (!file.exists()) return;

        try {
            NbtCompound nbt = NbtIo.readCompressed(file.toPath(), new NbtSizeTracker(512, 512));
            Optional<NbtList> attributesOpt = nbt.getList("Attributes");
            if (attributesOpt.isEmpty()) return;
            NbtList attributes = attributesOpt.get();

            boolean found = false;
            for (int i = 0; i < attributes.size(); i++) {
                Optional<NbtCompound> attrOpt = attributes.getCompound(i);
                if (attrOpt.isEmpty()) return;
                NbtCompound attr = attrOpt.get();
                Optional<String> nameOpt = attr.getString("Name");
                if (nameOpt.isEmpty()) return;
                String atrName = nameOpt.get();

                if (atrName.equals("minecraft:generic.max_health")) {
                    attr.putDouble("Base", hearts);
                    found = true;
                }
            }

            if (!found) {
                NbtCompound attr = new NbtCompound();
                attr.putString("Name", "minecraft:generic.max_health");
                attr.putDouble("Base", hearts);
                attributes.add(attr);
            }

            NbtIo.writeCompressed(nbt, file.toPath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public double getHealthFromNbtPlayer(String name) {
        Optional<GameProfile> profile = Objects.requireNonNull(server.getApiServices().profileResolver()).getProfileByName(name);
        if (profile.isEmpty()) return -1;

        UUID uuid = profile.get().id();

        File file = new File(server.getSavePath(WorldSavePath.PLAYERDATA).toFile(),
                uuid.toString() + ".dat");

        if (!file.exists()) return -1;

        try {
            NbtCompound nbt = NbtIo.readCompressed(file.toPath(), new NbtSizeTracker(512, 512));
            Optional<NbtList> attributesOpt = nbt.getList("Attributes");
            if (attributesOpt.isEmpty()) return 0;
            NbtList attributes = attributesOpt.get();

            for (int i = 0; i < attributes.size(); i++) {
                Optional<NbtCompound> attrOpt = attributes.getCompound(i);
                if (attrOpt.isEmpty()) return 0;
                NbtCompound attr = attrOpt.get();
                Optional<String> nameOpt = attr.getString("Name");
                if (nameOpt.isEmpty()) continue;
                String atrName = nameOpt.get();

                if ("minecraft:generic.max_health".equals(atrName)) {
                    Optional<Double> healthOpt = attr.getDouble("Base");
                    if (healthOpt.isEmpty()) return 0;
                    return healthOpt.get();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1; // value not found
    }
}

