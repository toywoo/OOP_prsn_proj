package util;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

import ingame.Ranker;


public class RankerRepository {
    ArrayList<Ranker> rankers;

    public RankerRepository() {
        this.rankers = new ArrayList<>();
    }

    public ArrayList<Ranker> getRankers() {
        return this.rankers;
    }

    void initRankers(ObjectInputStream ois, boolean isFromServer) throws ClassNotFoundException, IOException {
        System.out.println("[Client]: start get rankers");
        
        if (isFromServer) {
            Object assumeRankers = ois.readObject();
            this.changeServerRankers(assumeRankers);
        }
        else {
            for(int i = 0; i < 10; i++) {
                this.rankers.add((Ranker) ois.readObject());
            }
        }

        this.sortRankers();
        
    }
    
    public void initServerRankers() {
        try {
            FileInputStream fis = new FileInputStream(RankerFilePath.SERVER_RANKER_PATH.getPath());
            ObjectInputStream ois = new ObjectInputStream(fis);
            
            initRankers(ois, false);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("initServerRankers: 리더보드 파일이 없거나 제대로 읽을 수 없습니다.");
            e.printStackTrace();
        }
    }

    public void initClientRankers(boolean isMultiPlay) {
        try {
            FileInputStream fis = new FileInputStream(RankerFilePath.CLIENT_RANKER_PATH.getPath());
            ObjectInputStream ois;

            if (isMultiPlay == true) {
                this.clearRankers();
                Socket socket = new Socket(Util.IP, Util.PORT);
                ObjectOutputStream sockOut = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream sockIn = new ObjectInputStream(socket.getInputStream());

                sockOut.writeObject(new MsgData<String>(MsgType.GET, Util.RANKERS_MSG));
                sockOut.flush();
                ois = sockIn;
                initRankers(ois, true); // this methods reads the list
                
                socket.close();
            }
            else {
                ois = new ObjectInputStream(fis);
                initRankers(ois, false);
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("initClientRankers: 리더보드 파일이 없거나 제대로 읽을 수 없습니다.");
            e.printStackTrace();
        }
    }

    public void postRankerToServer(Ranker ranker) {
        try {
            Socket socket = new Socket(Util.IP, Util.PORT);
            ObjectOutputStream sockOut = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream sockIn = new ObjectInputStream(socket.getInputStream());

            sockOut.writeObject(new MsgData<Ranker>(MsgType.POST, ranker));
            sockOut.flush();

            this.clearRankers();
            Object assumeRankers = sockIn.readObject();
            this.changeServerRankers(assumeRankers);
            
            socket.close();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void changeServerRankers(Object assumeRankers) {
        System.out.println("changeServerRankers");
        if (assumeRankers != null) {
            System.out.println("changeServerRankers: incoming object type: " + assumeRankers.getClass().getName());
        } else {
            System.out.println("changeServerRankers: incoming object is null");
        }

        if (assumeRankers instanceof ArrayList<?>) {
            ArrayList<?> rList = (ArrayList<?>) assumeRankers;
            System.out.println("changeServerRankers: list size: " + rList.size());
            
            ArrayList<Ranker> rankers = new ArrayList<>();
            for (Object obj : rList) {
                if (obj instanceof Ranker) {
                    rankers.add((Ranker) obj);
                } else {
                    System.out.println("changeServerRankers: Skip invalid object: " + (obj == null ? "null" : obj.getClass().getName()));
                }
            }
            this.rankers = rankers;
            System.out.println("changeServerRankers: Updated rankers (count: " + this.rankers.size() + ")");
        } else {
            System.out.println("changeServerRankers: Object is not ArrayList");
        }
    }

    public void saveFileRankers(RankerFilePath rankerFilePath) {
        ObjectOutputStream oos;
        try {
            FileOutputStream fos = new FileOutputStream(rankerFilePath.getPath());
            oos = new ObjectOutputStream(fos);

            for (Ranker ranker : rankers) {
                oos.writeObject(ranker);
            }
            oos.flush();
            oos.close();
        } catch (IOException e) {
            System.out.println("리더보드 파일을 열 수 없습니다.");
            e.printStackTrace();
        }
    }
    public void sortRankers() {
        this.rankers.sort((r1, r2) -> r2.getScore() - r1.getScore());
    }

    public void addRanker(Ranker ranker) {
        this.rankers.add(ranker);
        this.alignRankers();
    }

    public void alignRankers() {
        this.sortRankers();
        if (this.rankers.size() > 9) {
            this.rankers.remove(10);
        }
    }

    public void clearRankers() {
        this.rankers.clear();
    }
}
