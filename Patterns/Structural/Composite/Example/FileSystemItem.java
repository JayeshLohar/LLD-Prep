// The component: the common interface for single files and folders.
public interface FileSystemItem {
    String getName();

    int getSizeInKb();

    void print(String indent);
}
