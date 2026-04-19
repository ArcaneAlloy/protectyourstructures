package me.khajiitos.protectyourstructures;

import com.google.gson.*;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.fml.loading.FMLPaths;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final File file = FMLPaths.GAMEDIR.get().resolve("config/protectyourstructures.json").toFile();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final List<ResourceKey<Structure>> structures = new ArrayList<>();

    /** Called during FMLCommonSetupEvent — always runs, creates the file if missing. */
    public static void createIfMissing() {
        if (file.exists()) return;

        try {
            if (!file.getParentFile().exists() && !file.getParentFile().mkdirs()) {
                ProtectYourStructures.LOGGER.error("Failed to create config directory for protectyourstructures.json");
                return;
            }
            try (FileWriter fileWriter = new FileWriter(file)) {
                JsonObject object = new JsonObject();
                object.add("structures", new JsonArray());
                fileWriter.write(GSON.toJson(object));
            }
            ProtectYourStructures.LOGGER.info("[ProtectYourStructures] Created default config at {}", file.getAbsolutePath());
        } catch (IOException e) {
            ProtectYourStructures.LOGGER.error("[ProtectYourStructures] Failed to create config file", e);
        }
    }

    /** Called during ServerStartingEvent — loads structure entries from the file. */
    public static void load(RegistryAccess registryAccess) {
        structures.clear(); // avoid duplicates on world reload

        if (!file.exists()) {
            ProtectYourStructures.LOGGER.warn("[ProtectYourStructures] Config file not found at {}", file.getAbsolutePath());
            return;
        }

        try (FileReader fileReader = new FileReader(file)) {
            JsonObject object = GSON.fromJson(fileReader, JsonObject.class);
            JsonArray structuresArray = object.get("structures").getAsJsonArray();

            structuresArray.forEach(jsonElement -> {
                try {
                    String resourceKeyStr = jsonElement.getAsString();
                    ResourceLocation resourceLocation = ResourceLocation.parse(resourceKeyStr);
                    Registry<Structure> structureRegistry = registryAccess.registryOrThrow(Registries.STRUCTURE);
                    Structure structure = structureRegistry.get(resourceLocation);

                    if (structure != null) {
                        structures.add(ResourceKey.create(Registries.STRUCTURE, resourceLocation));
                    } else {
                        ProtectYourStructures.LOGGER.warn("[ProtectYourStructures] Skipping unknown structure: {}", resourceKeyStr);
                    }
                } catch (IllegalArgumentException | ClassCastException ignored) {}
            });

            ProtectYourStructures.LOGGER.info("[ProtectYourStructures] Loaded {} structure(s) from config", structures.size());

        } catch (JsonIOException | JsonSyntaxException e) {
            ProtectYourStructures.LOGGER.error("[ProtectYourStructures] JSON error in config", e);
        } catch (IOException e) {
            ProtectYourStructures.LOGGER.error("[ProtectYourStructures] Error while loading config", e);
        }
    }

    public static void save() {
        try (FileWriter fileWriter = new FileWriter(file)) {
            JsonObject object = new JsonObject();
            JsonArray structuresArray = new JsonArray();
            structures.forEach(structureKey -> structuresArray.add(structureKey.location().toString()));
            object.add("structures", structuresArray);
            fileWriter.write(GSON.toJson(object));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
