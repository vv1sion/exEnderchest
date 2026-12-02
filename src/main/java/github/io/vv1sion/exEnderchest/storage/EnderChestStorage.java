package github.io.vv1sion.exEnderchest.storage;

import github.io.vv1sion.exEnderchest.model.EnderChestData;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.zip.GZIPInputStream;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;

public final class EnderChestStorage {

    private static final int MAGIC = 0x41534845;
    private static final int GZIP_FIRST_BYTE = 0x1f;
    private static final int GZIP_SECOND_BYTE = 0x8b;

    private final Path folder;

    public EnderChestStorage(File dataFolder) {
        this.folder = new File(dataFolder, "playerdata").toPath();
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create " + folder, e);
        }
    }

    public EnderChestData load(UUID playerId) {
        Path file = fileFor(playerId);
        if (!Files.exists(file)) {
            return EnderChestData.fresh();
        }
        try (var in = new BufferedInputStream(Files.newInputStream(file))) {
            in.mark(2);
            int first = in.read();
            int second = in.read();
            in.reset();
            if (first == GZIP_FIRST_BYTE && second == GZIP_SECOND_BYTE) {
                return readLegacy(in);
            }
            return readCurrent(in);
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load Ender Chest data of " + playerId, e);
        }
    }

    public void save(UUID playerId, EnderChestData data) {
        Path target = fileFor(playerId);
        Path temp = folder.resolve(playerId + ".tmp");
        try {
            try (var out = new DataOutputStream(Files.newOutputStream(temp))) {
                byte[] items = ItemStack.serializeItemsAsBytes(withoutNulls(data.extraItems()));
                out.writeInt(MAGIC);
                out.writeInt(data.rows());
                out.writeInt(items.length);
                out.write(items);
            }
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save Ender Chest data of " + playerId, e);
        }
    }

    private EnderChestData readCurrent(InputStream raw) throws IOException {
        var in = new DataInputStream(raw);
        if (in.readInt() != MAGIC) {
            throw new IOException("Unknown Ender Chest file format");
        }
        int rows = in.readInt();
        byte[] items = new byte[in.readInt()];
        in.readFully(items);
        return new EnderChestData(rows, ItemStack.deserializeItemsFromBytes(items));
    }

    private EnderChestData readLegacy(InputStream raw) throws IOException, ClassNotFoundException {
        try (var in = new BukkitObjectInputStream(new GZIPInputStream(raw))) {
            int rows = in.readInt();
            var items = new ItemStack[in.readInt()];
            for (int i = 0; i < items.length; i++) {
                items[i] = (ItemStack) in.readObject();
            }
            return new EnderChestData(rows, items);
        }
    }

    private ItemStack[] withoutNulls(ItemStack[] items) {
        var result = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++) {
            result[i] = items[i] != null ? items[i] : ItemStack.empty();
        }
        return result;
    }

    private Path fileFor(UUID playerId) {
        return folder.resolve(playerId + ".dat");
    }
}
