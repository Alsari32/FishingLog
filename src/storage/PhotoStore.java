package storage;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class PhotoStore
{
    private final Path folder;

    public PhotoStore(Path folder)
    {
        this.folder = folder;
    }

    private String makeNewName(String originalName)
    {
        if (originalName == null) throw new IllegalArgumentException("Photo file is missing");

        int dot = originalName.lastIndexOf('.');
        if (dot == -1) throw new IllegalArgumentException("Photo file has no extension");

        String extension = originalName.substring(dot).toLowerCase();

        if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png"))
        {
            throw new IllegalArgumentException("Only jpg, jpeg and png photos are allowed");
        }

        return UUID.randomUUID().toString() + extension;
    }

    public String copyIn(File source)
    {
        if (source == null) throw new IllegalArgumentException("Photo file is missing");

        String newName = makeNewName(source.getName());

        try
        {
            Files.createDirectories(folder);
            Path target = folder.resolve(newName);
            Files.copy(source.toPath(), target);
        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Could not copy the photo", e);
        }

        return newName;
    }

    public File getFile(String name)
    {
        if (name == null) throw new IllegalArgumentException("Photo name is missing");

        return folder.resolve(name).toFile();
    }
}