package handler;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class GameRoom implements Runnable {
    // private Socket p1;
    // private Socket p2;
    private ObjectOutputStream p1Out;
    private ObjectInputStream p1In;
    private ObjectOutputStream p2Out;
    private ObjectInputStream p2In;

    public GameRoom(ObjectOutputStream p1Out, ObjectInputStream p1In, 
                    ObjectOutputStream p2Out, ObjectInputStream p2In) {
        this.p1Out = p1Out;
        this.p1In = p1In;
        
        this.p2Out = p2Out;
        this.p2In = p2In;
    }

    @Override
    public void run() {
        try {
            // P1의 메시지를 P2로 보내는 작업
            new Thread(() -> relayMessage(p1In, p2Out)).start();
            
            // P2의 메시지를 P1로 보내는 작업
            new Thread(() -> relayMessage(p2In, p1Out)).start();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 한쪽에서 듣고 다른 쪽으로 말해주는 메소드 (중계)
    private void relayMessage(ObjectInputStream in, ObjectOutputStream out) {
        try {
            Object msg;
            while ((msg = in.readObject()) != null) {
                // System.out.println("중계: " + (String) msg);
                out.writeObject(msg); // 상대방에게 그대로 전송
                out.flush();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println(">>> 한 플레이어의 연결이 끊어졌습니다.");
            // 실제 게임에선 여기서 상대방에게 "승리/종료" 메시지를 보내야 함
        }
    }
}