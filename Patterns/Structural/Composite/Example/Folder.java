import java.util.ArrayList;
import java.util.List;

// The composite: it holds children, and each child can be a File or another Folder.
public class Folder implements FileSystemItem {
    private final String name;
    private final List<FileSystemItem> children = new ArrayList<>();

    public Folder(String name) {
        this.name = name;
    }

    public void add(FileSystemItem item) {
        children.add(item);
    }

    @Override
    public String getName() { return name; }

    // The folder asks each child for its size. It does not care whether the child is a file or a folder.
    @Override
    public int getSizeInKb() {
        int total = 0;
        for (FileSystemItem child : children) {
            total += child.getSizeInKb();
        }
        return total;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + name + "/ (" + getSizeInKb() + " KB)");
        for (FileSystemItem child : children) {
            child.print(indent + "  ");
        }
    }
}
