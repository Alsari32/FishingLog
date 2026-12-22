package storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class PhotoStoreTest
{
    @TempDir
    Path folder;

    @Test
    void deletingAPhotoKeepsTheOriginal() throws IOException
    {
        Path original = Files.writeString(folder.resolve("bass.jpg"), "picture");
        PhotoStore store = new PhotoStore(folder.resolve("photos"));
        String name = store.copyIn(original.toFile());

        store.delete(name);

        assertFalse(store.getFile(name).exists());
        assertTrue(Files.exists(original));
    }
}
