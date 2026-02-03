package site.choice21.invsteal.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.text.Text;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SnapshotManager {
    private static final File SNAPSHOT_DIR = new File(MinecraftClient.getInstance().runDirectory, "inv_snapshots");
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");

    public static void saveSnapshot(PlayerInventory inventory) {
        if (!SNAPSHOT_DIR.exists()) {
            SNAPSHOT_DIR.mkdirs();
        }

        String fileName = "snapshot_" + DATE_FORMAT.format(new Date()) + ".nbt";
        File file = new File(SNAPSHOT_DIR, fileName);

        NbtList nbtList = new NbtList();
        inventory.writeNbt(nbtList);

        NbtCompound root = new NbtCompound();
        root.put("Inventory", nbtList);

        try {
            NbtIo.writeCompressed(root, file.toPath());
            MinecraftClient.getInstance().player.sendMessage(Text.of("Inventory saved: " + fileName), true);
        } catch (IOException e) {
            e.printStackTrace();
            MinecraftClient.getInstance().player.sendMessage(Text.of("Failed to save inventory!"), true);
        }
    }

    public static List<File> getSnapshots() {
        if (!SNAPSHOT_DIR.exists()) {
            return new ArrayList<>();
        }
        try (Stream<Path> paths = Files.list(SNAPSHOT_DIR.toPath())) {
            return paths
                    .filter(Files::isRegularFile)
                    .map(Path::toFile)
                    .filter(f -> f.getName().endsWith(".nbt"))
                    .sorted((f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified())) // Newest first
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void loadSnapshot(File file) {
         try {
            NbtCompound root = NbtIo.readCompressed(file.toPath(), NbtSizeTracker.ofUnlimitedBytes());
            NbtList nbtList = root.getList("Inventory", 10); // 10 is NbtCompound type

            PlayerInventory inventory = new PlayerInventory(null);
            inventory.readNbt(nbtList);
            
            restoreInventoryCreative(inventory);
            
            MinecraftClient.getInstance().player.sendMessage(Text.of("Inventory loaded: " + file.getName()), true);

        } catch (IOException e) {
            e.printStackTrace();
            MinecraftClient.getInstance().player.sendMessage(Text.of("Failed to load inventory!"), true);
        }
    }
    
    private static void restoreInventoryCreative(PlayerInventory snapshotInventory) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null) return;
        
        if (!client.player.getAbilities().creativeMode) {
            client.player.sendMessage(Text.of("You must be in Creative Mode to load snapshots!"), true);
            return;
        }
        
        // Mapping PlayerInventory index to PlayerScreenHandler index for clickCreativeStack
        // PlayerInventory 0-8 (Hotbar) -> ScreenHandler 36-44
        // PlayerInventory 9-35 (Main) -> ScreenHandler 9-35
        // PlayerInventory 36 (Boots) -> ScreenHandler 8
        // PlayerInventory 37 (Legs) -> ScreenHandler 7
        // PlayerInventory 38 (Chest) -> ScreenHandler 6
        // PlayerInventory 39 (Helmet) -> ScreenHandler 5
        // PlayerInventory 40 (Offhand) -> ScreenHandler 45

        for (int i = 0; i < snapshotInventory.size(); i++) {
            ItemStack stack = snapshotInventory.getStack(i);
             
             int targetSlot = -1;
             if (i >= 0 && i < 9) { // Hotbar
                 targetSlot = 36 + i;
             } else if (i >= 9 && i < 36) { // Main
                 targetSlot = i;
             } else if (i == 36) targetSlot = 8; // Boots
             else if (i == 37) targetSlot = 7; // Legs
             else if (i == 38) targetSlot = 6; // Chest
             else if (i == 39) targetSlot = 5; // Helmet
             else if (i == 40) targetSlot = 45; // Offhand
             
             if (targetSlot != -1) {
                 client.interactionManager.clickCreativeStack(stack, targetSlot);
             }
        }
    }

    public static void deleteSnapshot(File file) {
        if (file.exists()) {
            file.delete();
        }
    }
}
