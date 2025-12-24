package io.github.velocity.explorer;

import io.github.velocity.volume.VolumeRegistry;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ExplorerService {

    private final VolumeRegistry volumeRegistry;

    private static final ExplorerResult EMPTY_RESULT = new ExplorerResult(Collections.emptyList(), Collections.emptyList());

    public ExplorerResult listDirectory(@NonNull String pathStr, @NonNull String volume) {
        String basePath = volumeRegistry.getPath(volume);
        if (basePath == null) return EMPTY_RESULT;

        Path path = Path.of(basePath, pathStr).normalize();

        // ConcurrentLinkedQueue is lock-free and much faster for parallel adds than synchronizedList
        var dirs = new ConcurrentLinkedQueue<Directory>();
        var files = new ConcurrentLinkedQueue<FileEntry>();

        try (Stream<Path> stream = Files.list(path)) {
            stream.parallel().forEach(entry -> {
                try {
                    // Fetching all attributes in ONE system call
                    BasicFileAttributes attrs = Files.readAttributes(entry, BasicFileAttributes.class);
                    String name = entry.getFileName().toString();
                    long ts = attrs.lastModifiedTime().toMillis();
                    long sz = attrs.size();

                    if (attrs.isDirectory()) {
                        dirs.add(new Directory(name, sz, ts));
                    } else {
                        int dotIndex = name.lastIndexOf('.');
                        String ext = (dotIndex == -1) ? null : name.substring(dotIndex + 1);
                        files.add(new FileEntry(name, ext, sz, ts));
                    }
                } catch (IOException ignored) {
                    // Ignored
                }
            });
        } catch (IOException e) {
            return EMPTY_RESULT;
        }

        return new ExplorerResult(
                List.copyOf(dirs),
                List.copyOf(files)
        );
    }

}