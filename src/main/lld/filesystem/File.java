package main.lld.filesystem;

public class File extends FileSystemEntry {
    private String content;

    public File(String name, Folder parent, String content) {
        super(name, parent);
        this.content = content;
    }

    @Override
    public int getSize() {
        return content.length();
    }

    @Override
    public boolean isDirectory() {
        return false;
    }
}
