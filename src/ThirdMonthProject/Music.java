package ThirdMonthProject;

import java.nio.file.Path;
import java.util.Objects;

public class Music {
    private String name;
    private double time;
    private String singerName;
    private Janr janr;
    private Path path;

    public Music(String name, double time, String singerName, Janr janr, Path path) {
        this.name = name;
        this.time = time;
        this.singerName = singerName; // Renamed
        this.janr = janr;
        this.path = path;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) { // Changed from int to double
        this.time = time;
    }

    public String getSingerName() { // Renamed
        return singerName;
    }

    public void setSingerName(String singerName) { // Renamed
        this.singerName = singerName;
    }

    public Janr getJanr() {
        return janr;
    }

    public void setJanr(Janr janr) {
        this.janr = janr;
    }

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return "--- Music Track Details ---" + "\n" +
                "  Name:     " + name + "\n" +
                "  Artist:   " + singerName + "\n" +
                "  Duration: " + time + "s\n" +
                "  Genre:    " + janr + "\n" +
                "  Path:     " + path;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Music music = (Music) o;
        return Double.compare(music.time, time) == 0 && Objects.equals(name, music.name) && Objects.equals(singerName, music.singerName) && janr == music.janr;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, time, singerName, janr);
    }


    public void  notifyObservers(){
        System.out.println("Update var : " + " Yeni musiqi var ");
    }
}