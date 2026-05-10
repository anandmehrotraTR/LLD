package main.lld.filesystem;

public class FileSystem {
    private Folder root;

     /*
        Determines if it is a terminating path and whether to create a file or folder. HOW?
        Do I need 6 different methods one for file and one for folder
     */

    /**
     * Parses the path and create file at approproiate levels
     *
     * Issues: one of the folder doesn't exist, The file already exists, Trying to create file at root level
     *
     * @param path
     * @param contents
     * @return
     */
    public File createFile(String path, String contents) {
        String[] paths = path.split("/");
        if (paths.length == 1) {
            throw new RuntimeException("Cannot create file at root");
        }
        Folder parent = getLastParent(paths);
        if (parent.hasChild(paths[paths.length - 1])) {
            throw new RuntimeException("File already exists");
        }
        File file = new File(paths[paths.length - 1], parent, contents);
        parent.addChild(file);
        return file;
    }

    public Folder createFolder(String path) {
        String[] paths = path.split("/");
        Folder parent = paths.length == 1 ? root : getLastParent(paths);
        if (parent.hasChild(paths[paths.length - 1])) {
            throw new RuntimeException("Folder already exists");
        }
        Folder folder = new Folder(paths[paths.length - 1], parent);
        parent.addChild(folder);
        return folder;
    }

    public void delete(String path) {
        String[] paths = path.split("/");
        if (paths.length == 1) {
            throw new RuntimeException("Cannot delete  root");
        }

        Folder parent = getLastParent(paths);
        FileSystemEntry entry = parent.getChild(paths[paths.length - 1]);
        if (entry.isDirectory() && entry.getSize() > 0) {
            throw new RuntimeException("Cannot delete an empty directory");
        }
        parent.removeChild(paths[paths.length - 1]);

    }

    public FileSystemEntry rename(String path, String newName) {
        String[] paths = path.split("/");
        Folder parent = getLastParent(paths);
        FileSystemEntry entry = parent.getChild(paths[paths.length - 1]);
        if (parent.hasChild(paths[paths.length - 1])) {
            throw new RuntimeException("Entry already exists");
        }
        parent.removeChild(paths[paths.length - 1]);
        entry.setName(newName);
        parent.addChild(entry);
        return entry;
    }

    public FileSystemEntry move(String src, String dest) {
        /*
            isMovePossible(src, dest)
            dest is a folder
            src = file or folder
        * */
        String[] srcPaths = src.split("/");
        Folder srcParent = getLastParent(srcPaths);

        String[] destPaths = dest.split("/");
        Folder destParent = getLastParent(destPaths);

        FileSystemEntry srcEntry = destParent.getChild(srcPaths[srcPaths.length - 1]);
        FileSystemEntry destEntry = destParent.getChild(destPaths[destPaths.length - 1]);


        if (destEntry.isDirectory()) {
            // lca check
            FileSystemEntry entryToCheck = destEntry;
            while (entryToCheck != null) {
                if (entryToCheck == srcEntry) {
                    throw new RuntimeException("Cannot move parent into child");
                }
                entryToCheck = entryToCheck.getParent();
            }
        }

        srcParent.removeChild(srcEntry.getName());
        srcEntry.changeParent(destParent);
        destParent.addChild(srcEntry);
        return srcEntry;
    }

    /**
     * Resolve by recursively going insde
     * @param paths : Absolute path to a file or to a folder. If file then go to the last folder else
     * @return the last folder or error if it doesn't exist.
     */
    private Folder getLastParent(String[] paths) {
        Folder current = root; // root is returned if paths is empty
        for (int i = 0; i < paths.length - 1; i++) {
            if (current.hasChild(paths[i])) {
                current = current.getFolder(paths[i]);
            } else {
                throw new RuntimeException("One of the folders in the path doesn't exist");
            }
        }
        return current;
    }
}
