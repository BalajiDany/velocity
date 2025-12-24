package io.github.velocity.explorer;

import java.util.List;

public record ExplorerResult(List<Directory> dirs, List<FileEntry> fileEntries) {
}

record Directory(String name, long sz, long ts) {
}

record FileEntry(String name, String ext, long sz, long ts) {
}