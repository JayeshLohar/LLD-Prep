// Runnable example of the Iterator pattern.
public class Main {

    public static void main(String[] args) {
        Playlist playlist = new Playlist();
        playlist.add("Song A");
        playlist.add("Song B");
        playlist.add("Song C");

        // The client walks the playlist without knowing it is a list inside.
        Iterator<String> it = playlist.createIterator();
        while (it.hasNext()) {
            System.out.println("Playing " + it.next());
        }

        System.out.println("---");

        // Two iterators on the same playlist do not disturb each other.
        Iterator<String> first = playlist.createIterator();
        Iterator<String> second = playlist.createIterator();
        System.out.println("first:  " + first.next());
        System.out.println("first:  " + first.next());
        System.out.println("second: " + second.next());
    }
}
