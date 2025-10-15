package ThirdMonthProject;

import java.util.List;
import java.util.Random;

public class RandomMusic {
    private static final Random random = new Random();
    private static final List<String> PLAYLIST = List.of(
            "RunAway",
            "Roddy Rich"
    );
    public static String randomMusic(){
        if (PLAYLIST.isEmpty()) {
            return "Playlist boşdur.";
        }
        int index = random.nextInt(PLAYLIST.size());
        return PLAYLIST.get(index);
    }

}