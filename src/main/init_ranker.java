package main;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

import ingame.Ranker;

// rankers.dat/worldRankers.dat 파일을 생성하는 프로그램
public class init_ranker {
    public static void main(String[] args) {
        ArrayList<Ranker> rankers = new ArrayList<>();

        for(int i = 0; i < 10; i++) {
            rankers.add(new Ranker("Ranker" + i, i * 100));
        }
         try (FileOutputStream fos = new FileOutputStream("resource/worldRankers.dat");
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            for (Ranker ranker : rankers) {
                oos.writeObject(ranker);
            }
        } catch (IOException e) {
            System.out.println("리더보드 파일을 열 수 없습니다.");
            e.printStackTrace();
        }
    }
}
