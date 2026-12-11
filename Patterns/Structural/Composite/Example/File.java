// The leaf: a simple item with no children.
public class File implements FileSystemItem {
    private final String name;
    private final int sizeInKb;

    public File(String name, int sizeInKb) {
        this.name = name;
        this.sizeInKb = sizeInKb;
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getSizeInKb() { return sizeInKb; }

    @Override
    public void print(String indent) {
        System.out.println(indent + name + " (" + sizeInKb + " KB)");
    }
}
