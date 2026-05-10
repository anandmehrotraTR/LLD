package main.lld.filesystem;

import java.util.ArrayList;
import java.util.List;

public abstract class FileSystemEntry {
    private String name;
    private Folder parent;

    public FileSystemEntry(String name, Folder parent) {
        this.name = name;
        this.parent = parent;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
    public abstract int getSize();

    public String getPath() {
        FileSystemEntry entry = this;
        List<String> path = new ArrayList<>();
        while (entry != null) {
            path.addFirst(entry.name);
            entry = entry.parent;
        }
        return String.join("/", path.reversed());
    }

    public void changeParent(Folder newParent) {
        this.parent = newParent;
    }
    public abstract boolean isDirectory();

    public Folder getParent() {
        return parent;
    }
// approaches
    /*
        1. Keep operations here to avoid concrete lookups. violates ISP/LSP
        2. Keep operations at appropriate levels. Need to lookup appropriate types at runtime to distinguish between file and folders
     */
}
