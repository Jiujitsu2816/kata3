package katas.sofware.ulpgc;

import java.util.List;

public class main {
    record Todo(int id, int userid, String todo, boolean completed);
    record TodoPage();
    record Sumary(List<String>, int total);


    public static void main() {

    }
}
