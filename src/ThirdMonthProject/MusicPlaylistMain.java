package ThirdMonthProject;
import java.io.*;
import java.nio.file.Path;
import java.util.*;

public class MusicPlaylistMain   {
    private static final MusicMethods musicMethods = new MusicMethods();
    private static final Scanner scanner = new Scanner(System.in);
    private static final File  USER_FILE_PATH = new File("users.txt");
    private static final File  MainPlaylists = new File("playlistsAndMusics.txt");
    private static final File  MainMusics = new File("Musics.txt");



    public static void main(String[] args) {

        loadMusicsFromFile();
        List<User> users = loadUsersFromFile();
        List<Playlist> initialPlaylists = loadPlaylistsFromFile();
        musicMethods.setPlaylists(initialPlaylists);


        MusicNotifier musicNotifier =  new MusicNotifier();
        for (User user : users) {
            musicNotifier.addObserver(user);
        }

        musicNotifier.notifyAllUsersWithRandomMusic();

        boolean exitprogram = false;

        System.out.println("=============================================");
        System.out.println("          Musiqi Kitabxanası Proqramı");
        System.out.println("=============================================");
        System.out.println(" 1. Giris edin" +
                "\n 2. Yeni hesab acin" +
                "\n 0. Proqramdan cixis");

        int secim = getInputChoice();

        switch (secim) {
            case 0:
                System.out.println("Proqramdan cixilir...");
                break;
            case 1:
                System.out.println("--- Giriş Paneli ---");
                System.out.print("Istifadeci adinizi daxil edin: ");
                String name = scanner.nextLine();

                System.out.print("Sifrenizi qeyd edin: ");
                int id = getInputChoice();


                final int finalId = id;
                boolean loginSuccessful = users.stream()
                        .anyMatch(u -> u.getUserName().equals(name) && u.getId() == finalId);

                if (loginSuccessful) {
                    System.out.println("Giriş uğurludur. Xoş gəlmisiniz, " + name + "!");
                    while (!exitprogram) {
                        printMenu();
                        int choice = getInputChoice();

                        switch (choice) {
                            case 0:
                                exitprogram = true;
                                System.out.println("Proqramdan çıxılır...");
                                break;
                            case 1: addMusic(); break;
                            case 2: deleteMusic(); break;
                            case 3: musicMethods.printAllMusics(); break;
                            case 4: findMusicByName(); break;
                            case 5: filterByStartingLetter(); break;
                            case 6: filterByDuration(); break;
                            case 7: filterByGenre(); break;
                            case 8: musicMethods.musicListByName(); break;
                            case 9: musicMethods.musicListByTime(); break;
                            case 10: createNewPlaylist(); break;
                            case 11: deletePlaylist(); break;
                            case 12: addMusicToPlaylist(); break;
                            case 13: removeMusicFromPlaylist(); break;
                            case 14: calculatePlaylistDuration(); break;
                            case 15: musicMethods.MostFrequentGenre(); break;
                            case 16: testMusicLengthFunction(); break;
                            case 17:readMusic(); break;
                            case 18:readPlaylist(); break;
                            case 19:musicMethods.stopMusic(); break;
                            default:
                                System.out.println("Yanlış seçim. Zəhmət olmasa 0-19 arası bir rəqəm seçin.");
                        }

                    }


                } else {
                    System.out.println("Hesab tapilmadi. Yeni hesab acmaq isteyirsinizmi (Beli ve ya Xeyr)");
                    String cavab = scanner.nextLine();
                    if (cavab.equalsIgnoreCase("Beli")) {
                        users.add(createNewUser(users));
                        saveUsersToFile(users);
                    } else if (!cavab.equalsIgnoreCase("xeyr")) {
                        System.out.println("Yanlis secim");
                    }
                }
                break;

            case 2:
                users.add(createNewUser(users));
                saveUsersToFile(users);
                break;

            default:
                System.out.println("Yanlış əsas seçim.");
                break;
        }
        if (secim != 0) {
            saveUsersToFile(users);
            saveMusicsToFile(musicMethods.getAllMusicLibrary());
            savePlaylistToFile(musicMethods.getPlaylists());
        }

        scanner.close();
    }

    private static void loadMusicsFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(MainMusics))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    try {
                        String name = parts[0].trim();
                        double time = Double.parseDouble(parts[1].trim());
                        String singerName = parts[2].trim();
                        Janr janr = Janr.valueOf(parts[3].trim().toUpperCase());
                        Path path = Path.of(parts[4].trim());
                        musicMethods.addMusic(new Music(name, time, singerName, janr, path));
                    } catch (Exception e) {
                        System.err.println("Xəta: Musiqi faylında səhv format: " + line);
                    }
                }
            }
            System.out.println(">> " + musicMethods.getAllMusicLibrary().size() + " musiqi fayldan uğurla yükləndi.");
        } catch (FileNotFoundException e) {
            System.out.println(">> Musiqi faylı tapılmadı ("+ MainMusics.getName() +"), boş kitabxana ilə başlanılır.");
        } catch (IOException e) {
            System.err.println("Musiqi faylını oxuyarkən xəta: " + e.getMessage());
        }
    }

    private static List<User> loadUsersFromFile() {
        List<User> users = new ArrayList<>();
        users.add(new User("Rehim", 1711));
        users.add(new User("Fazil", 2011));
        users.add(new User("admin", 1234));

        try (BufferedReader reader = new BufferedReader(new FileReader(USER_FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    try {
                        String name = parts[0].trim();
                        int id = Integer.parseInt(parts[1].trim());
                        if (users.stream().noneMatch(u -> u.getUserName().equals(name) && u.getId() == id)) {
                            users.add(new User(name, id));
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Xəta: Faylda səhv ID formatı: " + line);
                    }
                }
            }
            System.out.println(">> " + users.size() + " istifadəçi fayldan uğurla yükləndi.");
        } catch (FileNotFoundException e) {
            System.out.println(">> İstifadəçi faylı tapılmadı, yeni fayl yaradılacaq.");
        } catch (IOException e) {
            System.err.println("İstifadəçi faylını oxuyarkən xəta: " + e.getMessage());
        }
        return users;
    }

    private static List<Playlist> loadPlaylistsFromFile() {
        List<Playlist> playlists = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(MainPlaylists))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length < 1) continue;
                String playlistName = parts[0].trim();
                Playlist newPlaylist = new Playlist(playlistName);
                if (parts.length == 2 && !parts[1].trim().isEmpty()) {
                    String[] musicNames = parts[1].trim().split(",");
                    for (String musicName : musicNames) {
                        musicName = musicName.trim();
                        if (musicName.isEmpty()) continue;
                        List<Music> foundMusics = musicMethods.findByName(musicName);
                        if (!foundMusics.isEmpty()) {
                            newPlaylist.addMusic(foundMusics.getFirst());
                        } else {
                            System.err.println("Xəbərdarlıq: Musiqi kitabxanasında '" + musicName +
                                    "' adlı mahnı tapılmadı. Playliste əlavə edilmədi.");
                        }
                    }
                }
                String finalPlaylistName = playlistName;
                if (playlists.stream().noneMatch(p -> p.getName().equalsIgnoreCase(finalPlaylistName))) {
                    playlists.add(newPlaylist);
                }
            }
            System.out.println(">> " + playlists.size() + " playlist fayldan uğurla yükləndi.");
        } catch (FileNotFoundException e) {
            System.out.println(">> Playlist faylı tapılmadı (" + MainPlaylists.getName() +
                    "), boş playlist siyahısı ilə davam edilir.");
        } catch (IOException e) {
            System.err.println("Playlist faylını oxuyarkən xəta: " + e.getMessage());
        }

        return playlists;
    }

    private static void saveUsersToFile(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_FILE_PATH, false))) {
            users
                    .forEach(user -> writer.println(user.getUserName() + "," + user.getId()));

            System.out.println(">> İstifadəçi məlumatları '" + USER_FILE_PATH + "' faylına yazıldı.");
        } catch (IOException e) {
            System.err.println("İstifadəçi məlumatlarını fayla yazarkən xəta: " + e.getMessage());
        }
    }

    private static void saveMusicsToFile(Collection<Music> musics) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MainMusics, false))) {
            musics.forEach(music -> {
                writer.println(
                        music.getName() + "," +
                                music.getTime() + "," +
                                music.getSingerName() + "," +
                                music.getJanr().name() + "," +
                                music.getPath().toString()
                );
            });

            System.out.println(">> Musiqi kitabxanası '" + MainMusics.getName() + "' faylına yazıldı.");
        } catch (IOException e) {
            System.err.println("Musiqi məlumatlarını fayla yazarkən xəta: " + e.getMessage());
        }
    }

    private static void savePlaylistToFile(List<Playlist> playlists) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MainPlaylists, false))) {
            for (Playlist playlist : playlists) {
                writer.print(playlist.getName() + ":");
                Set<Music> musics = playlist.getMusicSet();
                boolean first = true;
                for (Music music : musics) {
                    if (!first) {
                        writer.print(",");
                    }
                    writer.print(music.getName());
                    first = false;
                }
                writer.println();
            }
            System.out.println(">> Playlist məlumatları '" + MainPlaylists + "' faylına yazıldı.");
        } catch (IOException e) {
            System.err.println("Playlist məlumatlarını fayla yazarkən xəta: " + e.getMessage());
        }
    }

    public static void deletePlaylist() {
        System.out.println("Silmək istədiyiniz playlist adını daxil edin:");
        String playlistName = scanner.nextLine();
        musicMethods.deletePlaylist(playlistName);
        List<Playlist> updatedPlaylists = musicMethods.getPlaylists();
        savePlaylistToFile(updatedPlaylists);
    }


    private static User createNewUser(List<User> users) {
        System.out.println("--- Yeni Hesab Aç ---");
        String name;
        do {
            System.out.print("Istifadeci adinizi daxil edin: ");
            name = scanner.nextLine();
            String finalName = name;
            if (users.stream().anyMatch(u -> u.getUserName().equalsIgnoreCase(finalName))) {
                System.out.println("Bu istifadəçi adı artıq mövcuddur. Başqa ad seçin.");
            } else {
                break;
            }
        } while (true);

        System.out.print("Sifrenizi qeyd edin: ");
        int id = getInputChoice();

        User newUser = new User(name, id);
        System.out.println("Yeni hesab (" + name + ") uğurla yaradıldı. İndi giriş edə bilərsiniz.");
        return newUser;
    }



    private static int getInputChoice() {
        while(true) {
            String input = scanner.nextLine();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Xahiş edirik, düzgün bir rəqəm daxil edin: ");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=============================================");
        System.out.println("          🎵 Musiqi Kitabxanası Menyu 🎶");
        System.out.println("=============================================");
        System.out.println("--- 📀 Oxutma & İdarəetmə ---");
        System.out.println(" 17. Mahnını oxut (readMusic)");
        System.out.println(" 18. Playlisti oxut (readPlaylist) ");
        System.out.println(" 19. Musiqini dayandır (stopMusic)");
        System.out.println(" 1. Yeni mahnı əlavə et");
        System.out.println(" 2. Kitabxanadan mahnı sil");
        System.out.println(" 3. Bütün musiqiləri göstər");
        System.out.println("\n--- 🔍 Axtarış & Filtrləmə ---");
        System.out.println(" 4. Mahnını ada görə tap");
        System.out.println(" 5. Başlanğıc hərfinə görə filtrlə");
        System.out.println(" 6. Müddətə görə filtrlə (uzun/qısa)");
        System.out.println(" 7. Janra görə filtrlə");
        System.out.println("\n--- 🗂️ Sıralama & Təhlil ---");
        System.out.println(" 8. Mahnıları ada görə sırala (A-Z)");
        System.out.println(" 9. Mahnıları müddətə görə sırala (qısa->uzun)");
        System.out.println(" 15. Ən çox təkrarlanan janrı tap");
        System.out.println(" 16. Müddət Funksiyasını sına (musicLength)");
        System.out.println("\n--- 📑 Playlist İdarəetməsi ---");
        System.out.println(" 10. Yeni Playlist yarat");
        System.out.println(" 11. Playlisti sil");
        System.out.println(" 12. Mahnını Playliste əlavə et");
        System.out.println(" 13. Mahnını Playlistdən sil");
        System.out.println(" 14. Playlistin ümumi müddətini hesabla");
        System.out.println("---------------------------------------------");
        System.out.println(" 0. Proqramdan Çıxış (Exit)");
        System.out.println("=============================================");
        System.out.print("Seçiminizi daxil edin (0-19): ");
    }
    private static void addMusic() {
        System.out.print("Musiqi adını daxil edin: ");
        String name = scanner.nextLine();
        double time = 0;
        while (true) {
            System.out.print("Musiqi müddətini saniyə ilə daxil edin: ");
            String inputTime = scanner.nextLine();
            try {
                time = Double.parseDouble(inputTime);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Yanlış vaxt formatı. Zəhmət olmasa rəqəm daxil edin (məs: 185.5).");
            }
        }
        System.out.print("Müğənni adını daxil edin: ");
        String singer = scanner.nextLine();
        Janr janr = getJanrFromUser();
        if (janr == null) return;

        System.out.print("Fayl yolunu (path) qeyd edin (məs: C:\\musics\\song.mp3): ");
        Path path = Path.of(scanner.nextLine());
        Music newMusic = new Music(name, time, singer, janr, path);
        musicMethods.addMusic(newMusic);
        saveMusicsToFile(musicMethods.getAllMusicLibrary());

    }

    private static Janr getJanrFromUser() {
        while (true) {
            try {
                System.out.println("Mövcud janrlar: " + Arrays.toString(Janr.values()));
                System.out.print("Janrı daxil edin: ");
                return Janr.valueOf(scanner.nextLine().toUpperCase().trim());
            } catch (IllegalArgumentException e) {
                System.out.println("Yanlış janr daxil edildi. Siyahıdan seçin.");
            }
        }
    }

    private static void deleteMusic() {
        System.out.print("Silmək istədiyiniz musiqinin adını daxil edin: ");
        String nameToRemove = scanner.nextLine();
        List<Music> foundMusics = musicMethods.findByName(nameToRemove);
        if (!foundMusics.isEmpty()) {
            musicMethods.deleteMusic(foundMusics.getFirst());
            saveMusicsToFile(musicMethods.getAllMusicLibrary());
            savePlaylistToFile(musicMethods.getPlaylists());
        }
    }

    private static void findMusicByName() {
        System.out.print("Tapmaq istədiyiniz musiqinin adını daxil edin: ");
        String name1 = scanner.nextLine();
        List<Music> found = musicMethods.findByName(name1);
        if (!found.isEmpty()) {
            System.out.println("Tapılan mahnılar:");
            found.forEach(System.out::println);
        }
    }

    private static void filterByStartingLetter() {
        System.out.print("Hansı hərflə başlayan musiqilərin tapılmasını istəyirsiniz: ");
        String letter = scanner.nextLine();
        if (!letter.isEmpty()) {
            musicMethods.filterByStartingLetter(letter);
        } else {
            System.out.println("Zəhmət olmasa bir hərf daxil edin.");
        }
    }

    private static void filterByDuration() {
        System.out.println("1. Müəyyən müddətdən UZUN mahnıları göstər");
        System.out.println("2. Müəyyən müddətdən QISA mahnıları göstər");
        System.out.print("Seçiminizi daxil edin (1-2): ");
        int secim = getInputChoice();
        if (secim != 1 && secim != 2) {
            System.out.println("Yanlış seçim.");
            return;
        }

        System.out.print("Müddəti saniyə ilə daxil edin: ");
        int zaman = getInputChoice();
        if (zaman < 0) {
            System.out.println("Müddət mənfi ola bilməz.");
            return;
        }

        if (secim == 1) {
            musicMethods.filterLongerThan(zaman);
        } else {
            musicMethods.filterShorterThan(zaman);
        }
    }

    private static void filterByGenre() {
        Janr janr1 = getJanrFromUser();
        if (janr1 != null) {
            musicMethods.GenreFilter(janr1);
        }
    }

    private static void createNewPlaylist() {
        System.out.print("Yaratmaq istədiyiniz playlistin adını daxil edin: ");
        String playlistName = scanner.nextLine();
        musicMethods.createNewPlaylist(new Playlist(playlistName));
        savePlaylistToFile(musicMethods.getPlaylists());
    }


    private static void addMusicToPlaylist() {
        System.out.println("Musiqi adini daxil edin");
        String musicToAdd = scanner.nextLine();
        Playlist playlist = getPlaylistFromUser();
        if (playlist == null) return;
        Music music = getMusicFromUser(musicToAdd);
        if (music == null) return;
        musicMethods.addMusicToPlaylist(playlist, music);
        savePlaylistToFile(musicMethods.getPlaylists());
    }

    private static void removeMusicFromPlaylist() {
        Playlist playlist = getPlaylistFromUser();
        if (playlist == null || playlist.getMusicSet().isEmpty()) {
            if (playlist != null) System.out.println("'" + playlist.getName() + "' playlisti boşdur.");
            return;
        }

        System.out.print("Playlistdən silmək istədiyiniz musiqinin adını daxil edin: ");
        String musicName = scanner.nextLine();

        Optional<Music> musicToRemove = playlist.getMusicSet().stream()
                .filter(m -> m.getName().equalsIgnoreCase(musicName.trim()))
                .findFirst();

        if (musicToRemove.isPresent()) {
            musicMethods.removeFromPlaylist(playlist, musicToRemove.get());
            savePlaylistToFile(musicMethods.getPlaylists());
        } else {
            System.out.println("'" + musicName + "' musiqisi '" + playlist.getName() + "' playlistində tapılmadı.");
        }
    }

    private static void calculatePlaylistDuration() {
        Playlist playlist = getPlaylistFromUser();
        if (playlist != null) {
            musicMethods.zamanHesabla(playlist);
        }
    }

    private static void testMusicLengthFunction() {
        System.out.println("Musiqi adini daxil edin");
        String musicNamee = scanner.nextLine();
        Music music = getMusicFromUser(musicNamee);
        if (music == null) return;
        System.out.print("Müddəti neçə dəfə artıraq? ");
        int time1 = getInputChoice();
        if (time1 > 0) {
            musicMethods.musicLength(music, time1);
        } else {
            System.out.println("Artım faktoru müsbət rəqəm olmalıdır.");
        }
    }

    private static Playlist getPlaylistFromUser() {
        System.out.print("Playlistin adını daxil edin: ");
        String playlistName = scanner.nextLine();
        Playlist playlist = musicMethods.findPlaylistByName(playlistName);
        if (playlist == null) {
            System.out.println("'" + playlistName + "' adında playlist tapılmadı.");
        }
        return playlist;
    }

    private static Music getMusicFromUser(String musicName) {
        List<Music> musics = musicMethods.findByName(musicName);
        if (musics.isEmpty()) {
            return null;
        }
        return musics.getFirst();
    }

    public static void readMusic() {
        System.out.print("Oxumaq istədiyiniz musiqinin adını daxil edin: ");
        String musicName = scanner.nextLine();
        Music musicToPlay = getMusicFromUser(musicName);
        if (musicToPlay == null) {
            System.out.println("Musiqi kitabxanada tapılmadı. Oxunma ləğv edildi.");
        } else {
            musicMethods.playMusic(musicToPlay);
        }
    }

    public static void readPlaylist() {
        System.out.print("Oxumaq istədiyiniz playlistin adını daxil edin: ");
        String playlistName = scanner.nextLine();
        Playlist playlistToPlay = findPlaylistByNameInternal(playlistName);
        if (playlistToPlay == null) {
            System.out.println("Playlist kitabxanada tapılmadı. Oxunma ləğv edildi.");
        } else {
            musicMethods.playPlaylist(playlistToPlay);
        }
    }


    private static Playlist findPlaylistByNameInternal(String playlistName) {
        List<Playlist> playlists = musicMethods.findByNamePlaylist(playlistName);
        if (playlists.isEmpty()) {
            return null;
        }
        return playlists.getFirst();
    }

}