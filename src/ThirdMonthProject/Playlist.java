package ThirdMonthProject;

import java.util.HashSet;
import java.util.Objects;

public class Playlist {
    private String name;
    private HashSet<Music> musicSet;
    public Playlist(String name) {
        this.name = name;
        this.musicSet = new HashSet<>();
    }
    public String getName() {
        return name;
    }
    public HashSet<Music> getMusicSet() {
        return musicSet;
    }
    public void addMusic(Music music) {
        this.musicSet.add(music);
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Playlist playlist = (Playlist) o;
        return Objects.equals(name, playlist.name);
    }
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
    @Override
    public String toString() {
        return "Playlist Adı: " + name + " (Mahnı sayı: " + musicSet.size() + ")";
    }
}