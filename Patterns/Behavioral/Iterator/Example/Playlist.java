import java.util.ArrayList;
import java.util.List;

// The concrete collection. It hides how songs are stored.
public class Playlist implements IterableCollection<String> {
    private final List<String> songs = new ArrayList<>();

    public void add(String song) {
        songs.add(song);
    }

    @Override
    public Iterator<String> createIterator() {
        return new PlaylistIterator(songs);
    }

    // The concrete iterator. Each call to createIterator() gets its own position.
    private static class PlaylistIterator implements Iterator<String> {
        private final List<String> songs;
        private int position = 0;

        PlaylistIterator(List<String> songs) {
            this.songs = songs;
        }

        @Override
        public boolean hasNext() {
            return position < songs.size();
        }

        @Override
        public String next() {
            return songs.get(position++);
        }
    }
}
