package ThirdMonthProject;

public class User implements Observer {
    private String userName;
    private int id;


    public User(String userName, int id) {
        this.userName = userName;
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "User<" +
                "userName ->  " + userName + '\'' +
                ", id -> " + id +
                '>';
    }

    @Override
    public void update(String randomMusic) {
        System.out.println("Yeni randomMusic " + randomMusic + " var.");
    }
}
