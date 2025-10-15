package ThirdMonthProject;

import javazoom.jl.player.Player;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public class MusicMethods {

    private final HashSet<Music> allMusicLibrary;
    private final HashSet<Playlist> allPlaylists;
    private Player currentPlayer;
    private Thread playbackThread;
    private volatile boolean isStopping = false;


    public MusicMethods() {
        this.allMusicLibrary = new HashSet<>();
        this.allPlaylists = new HashSet<>();
    }
    public HashSet<Playlist> getAllPlaylists() {
        return allPlaylists;
    }

    public List<Playlist> getPlaylists() {
        return new ArrayList<>(allPlaylists);
    }

    public void setPlaylists(List<Playlist> loadedPlaylists) {
        this.allPlaylists.clear();
        this.allPlaylists.addAll(loadedPlaylists);
    }

    public HashSet<Music> getAllMusicLibrary() {
        return allMusicLibrary;
    }

    public void addMusic(Music music) {
        if (allMusicLibrary.add(music)) {
            System.out.println("Ugurla tetbiqe əlavə olundu: " + music.getName());
        } else {
            System.out.println("Bu musiqi artiq kitabxanada movcuddur.");
        }
    }

    public List<Music> findByName(String name) {
        List<Music> found = allMusicLibrary.stream()
                .filter(music -> music.getName().equalsIgnoreCase(name.trim()))
                .collect(Collectors.toList());
        if (found.isEmpty()) {
            System.out.println("Adı '" + name + "' olan mahnı tapılmadı.");
        }
        return found;
    }


    public List<Playlist> findByNamePlaylist(String name) {
        List<Playlist> found = allPlaylists.stream()
                .filter(pl -> pl.getName().equalsIgnoreCase(name.trim()))
                .collect(Collectors.toList());
        if (found.isEmpty()) {
            System.out.println("Adı '" + name + "' olan playlist tapılmadı.");
        }
        return found;
    }

    public void stopMusic() {
        if (playbackThread != null && playbackThread.isAlive()) {
            System.out.println(">> Musiqi dayandırılır...");
            isStopping = true;
            if (currentPlayer != null) {
                currentPlayer.close();
            }
            playbackThread.interrupt();
            System.out.println(">> Musiqi dayandırıldı.");
        } else {
            System.out.println(">> Hal-hazırda oxunan musiqi yoxdur.");
        }
    }

    public void playMusic(Music music) {
        Path filePath = music.getPath();

        if (filePath == null || !filePath.toFile().exists()) {
            System.out.println("Xəta: Musiqi faylı tapılmadı və ya yol düzgün deyil.");
            return;
        }

        stopMusic();
        isStopping = false;

        playbackThread = new Thread(() -> {
            try (FileInputStream fis = new FileInputStream(filePath.toFile());
                 BufferedInputStream bis = new BufferedInputStream(fis)) {

                System.out.println("\n>> Oxunur: " + music.getName());
                currentPlayer = new Player(bis);
                currentPlayer.play();

            } catch (Exception e) {
                if (!isStopping) {
                    System.err.println("Musiqi oxunarkən xəta baş verdi: " + e.getMessage());
                }
            } finally {
                if (!isStopping) {
                    System.out.println(">> Musiqi oxunması bitdi: " + music.getName());
                }
                currentPlayer = null;
                playbackThread = null;
                isStopping = false;
            }
        }, "MusicPlayback-" + music.getName());
        playbackThread.start();
    }

    public void playPlaylist(Playlist playlist) {
        if (playlist == null || playlist.getMusicSet().isEmpty()) {
            System.out.println("Xəta: Pleylist boşdur və ya mövcud deyil.");
            return;
        }

        stopMusic();
        isStopping = false;

        playbackThread = new Thread(() -> {
            System.out.println("\n>> Pleylistə başlanır: " + playlist.getName());
            for (Music music : playlist.getMusicSet()) {
                if (isStopping) {
                    break;
                }
                Path filePath = music.getPath();
                if (filePath == null || !filePath.toFile().exists()) {
                    System.out.println("Xəta: Mahnı faylı tapılmadı: " + music.getName() + ". Növbəti mahnıya keçilir.");
                    continue;
                }
                try (FileInputStream fis = new FileInputStream(filePath.toFile());
                     BufferedInputStream bis = new BufferedInputStream(fis)) {
                    System.out.println("\n--- Oxunur: " + music.getName() + " ---");
                    currentPlayer = new Player(bis);
                    currentPlayer.play();
                    if (!isStopping) {
                        System.out.println("--- Mahnı bitdi: " + music.getName() + " ---");
                    }
                } catch (Exception e) {
                    if (!isStopping) {
                        System.err.println("Mahnı oxunarkən xəta: " + music.getName() + ". Xəta: " + e.getMessage());
                    }
                }
            }

            if (!isStopping) {
                System.out.println("\n>> Bütün Pleylist oxunması bitdi: " + playlist.getName());
            }
            currentPlayer = null;
            playbackThread = null;
            isStopping = false;

        }, "PlaylistPlayback-" + playlist.getName());
        playbackThread.start();
    }

    public void deleteMusic(Music music) {
        if (allMusicLibrary.remove(music)) {
            System.out.println("Mahnı silindi: " + music.getName());
            allPlaylists.forEach(playlist -> playlist.getMusicSet().remove(music));
        } else {
            System.out.println("Mahnı kitabxanada tapılmadı.");
        }
    }


    public void addMusicToPlaylist(Playlist playlist, Music music) {
        if (!allMusicLibrary.contains(music)) {
            System.out.println("Bu musiqi kitabxanada mövcud deyil. Əvvəlcə əlavə edin.");
            return;
        }
        if (playlist.getMusicSet().add(music)) {
            System.out.println("Playliste əlavə olundu: '" + music.getName() + "' ---> '" + playlist.getName() + "'");
        } else {
            System.out.println("Bu musiqi artıq playlistdə mövcuddur: '" + music.getName() + "'");
        }
    }

    public void removeFromPlaylist(Playlist playlist, Music music) {
        if (playlist.getMusicSet().remove(music)) {
            System.out.println("Musiqi playlistdən silindi: '" + music.getName() + "' <- '" + playlist.getName() + "'");
        } else {
            System.out.println("Musiqi bu playlistdə tapılmadı: '" + music.getName() + "'");
        }
    }

    public void createNewPlaylist(Playlist playlist) {
        if (allPlaylists.add(playlist)) {
            System.out.println("Playlist yaradıldı: " + playlist.getName());
        } else {
            System.out.println("Bu adda playlist artıq mövcuddur.");
        }
    }

    public void deletePlaylist(String playlistName) {
        boolean removed = allPlaylists.removeIf(playlist -> playlist.getName().equalsIgnoreCase(playlistName.trim()));
        if (removed) {
            System.out.println("'" + playlistName + "' playlisti silindi.");
        } else {
            System.out.println("'" + playlistName + "' adında playlist tapılmadı.");
        }
    }

    public Playlist findPlaylistByName(String name) {
        return allPlaylists.stream()
                .filter(playlist -> playlist.getName().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElse(null);
    }

    public void printAllMusics() {
        System.out.println("----- Bütün Musiqilər (" + allMusicLibrary.size() + ") -----");
        if (allMusicLibrary.isEmpty()) {
            System.out.println("Musiqi kitabxanası boşdur.");
        } else {
            allMusicLibrary.forEach(m -> {
                System.out.println(m);
                System.out.println("-----------------------------");
            });
        }
    }

    public void filterByStartingLetter(String letter) {
        final String searchLetter = letter.trim().toUpperCase();
        List<Music> filteredMusic = allMusicLibrary.stream()
                .filter(music -> music.getName().trim().toUpperCase().startsWith(searchLetter))
                .toList();
        if (filteredMusic.isEmpty()) {
            System.out.println("Adı '" + letter + "' hərfi ilə başlayan musiqi tapılmadı.");
        } else {
            System.out.println("\n--- Adı '" + letter + "' hərfi ilə başlayan mahnılar ---");
            filteredMusic.forEach(System.out::println);
        }
    }

    public void filterShorterThan(int maximumTimeInSeconds) {
        List<Music> filteredMusic = allMusicLibrary.stream()
                .filter(music -> music.getTime() < maximumTimeInSeconds)
                .toList();
        if (filteredMusic.isEmpty()) {
            System.out.println("Müddəti " + maximumTimeInSeconds + " saniyədən qısa olan mahnı tapılmadı.");
        } else {
            System.out.println("\n--- Müddəti " + maximumTimeInSeconds + " saniyədən QISA olan mahnılar (" + filteredMusic.size() + ") ---");
            filteredMusic.forEach(System.out::println);
        }
    }

    public void filterLongerThan(int minimumTimeInSeconds) {
        List<Music> filteredMusic = allMusicLibrary.stream()
                .filter(music -> music.getTime() > minimumTimeInSeconds)
                .toList();
        if (filteredMusic.isEmpty()) {
            System.out.println("Müddəti " + minimumTimeInSeconds + " saniyədən uzun olan mahnı tapılmadı.");
        } else {
            System.out.println("\n--- Müddəti " + minimumTimeInSeconds + " saniyədən UZUN olan mahnılar (" + filteredMusic.size() + ") ---");
            filteredMusic.forEach(System.out::println);
        }
    }

    public void GenreFilter(Janr targetJanr) {
        List<Music> filteredMusic = allMusicLibrary.stream()
                .filter(music -> music.getJanr().equals(targetJanr))
                .toList();
        if (filteredMusic.isEmpty()) {
            System.out.println(targetJanr + " janrında mahnı tapılmadı.");
        } else {
            System.out.println("\n--- " + targetJanr + " janrında olan mahnılar ---");
            filteredMusic.forEach(System.out::println);
        }
    }

    public void musicLength(Music music, int time) {
        MusicFunctional musicFunctional = (musicParam, timeParam) -> (int) (musicParam.getTime() * timeParam);
        int netice = musicFunctional.musiclength(music, time);
        System.out.println("'" + music.getName() + "' musiqisinin müddəti " + time + " dəfə artırılsa: " + netice + " saniyə olar.");
    }

    public void musicListByName() {
        List<Music> filteredMusics = allMusicLibrary.stream()
                .sorted(Comparator.comparing(Music::getName))
                .toList();

        System.out.println("--- Musiqilər Əlifba sırası ilə ---");
        filteredMusics.forEach(System.out::println);
    }

    public void musicListByTime() {
        List<Music> filteredMusics = allMusicLibrary.stream()
                .sorted(Comparator.comparing(Music::getTime))
                .toList();

        System.out.println("--- Musiqilər Müddətə görə (Qısadan Uzuna) ---");
        filteredMusics.forEach(System.out::println);
    }

    public void zamanHesabla(Playlist playlist) {
        double musictime = playlist.getMusicSet().stream()
                .mapToDouble(Music::getTime)
                .sum();
        System.out.println("'" + playlist.getName() + "' playlistinin ümumi uzunluğu: " + musictime + " saniyə.");
    }

    public void MostFrequentGenre() {
        if (allMusicLibrary.isEmpty()) {
            System.out.println("Kitabxana bosdur");
            return;
        }
        allMusicLibrary.stream()
                .collect(groupingBy(Music::getJanr, counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(entry -> System.out.println("Ən çox təkrarlanan janr: " + entry.getKey() + " (" + entry.getValue() + " dəfə)"));
    }
}