package ThirdMonthProject;

import java.util.ArrayList;
import java.util.List;

public class MusicNotifier {

    private final List<Observer> observers;

    public MusicNotifier() {
        this.observers = new ArrayList<>();
    }

    public void addObserver(Observer observer) {
        this.observers.add(observer);
        System.out.println(observer.toString() + " bildirişlərə abunə oldu.");
    }

    public void removeObserver(Observer observer) {
        this.observers.remove(observer);
        System.out.println(observer.toString() + " abunəlikdən çıxdı.");
    }

    public void notifyAllUsersWithRandomMusic() {
        String newRandomMusic = RandomMusic.randomMusic();
        System.out.println("\n--- Bütün İstifadəçilərə Yeni Bildiriş Göndərilir ---");
        for (Observer user : observers) {
            user.update(newRandomMusic);
        }
        System.out.println("--- Bildiriş prosesi bitdi. ---");
    }
}