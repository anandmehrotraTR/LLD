package main.lld.filesystem;

import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

public class Folder extends FileSystemEntry {
    private Map<String, FileSystemEntry> childMap;

    public Folder(String name, Folder parent) {
        super(name, parent);
        childMap = new HashMap<>();
    }


    @Override
    public int getSize() {
        return childMap.values().size();
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    public boolean hasChild(String path) {
        return childMap.containsKey(path);
    }

    public FileSystemEntry getChild(String path) {
        return childMap.get(path);
    }

    public Folder getFolder(String path) {
        return childMap.get(path) != null && childMap.get(path).isDirectory() ? (Folder) childMap.get(path) : null;
    }

    public void addChild(FileSystemEntry child) {
        childMap.put(child.getName(), child);
    }
    public FileSystemEntry removeChild(String name) {
       return childMap.remove(name);
    }

    /**
     * Create file, Dleete a file, Move file(get file reference + update references in both places), List contents
     */
}
