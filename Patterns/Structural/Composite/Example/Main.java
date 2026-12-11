// Runnable example of the Composite pattern.
public class Main {

    public static void main(String[] args) {
        Folder src = new Folder("src");
        src.add(new File("Main.java", 4));
        src.add(new File("Util.java", 2));

        Folder docs = new Folder("docs");
        docs.add(new File("guide.pdf", 120));

        Folder project = new Folder("project");
        project.add(src);
        project.add(docs);
        project.add(new File("README.md", 1));

        // The same call works on a file, on a folder, and on a folder that holds other folders.
        project.print("");
        System.out.println("Size of docs: " + docs.getSizeInKb() + " KB");
        System.out.println("Size of one file: " + new File("a.txt", 7).getSizeInKb() + " KB");
    }
}
