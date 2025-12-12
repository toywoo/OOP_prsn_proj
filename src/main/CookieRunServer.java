package main;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import handler.GameRoom;
import util.Util;
import util.ConnState;

public class CookieRunServer {
    private static Socket waitingPlayer = null;
    private static ObjectOutputStream waitingOut = null;
    private static ObjectInputStream waitingIn = null; // 대기중인 플레이어의 입력 스트림

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(Util.PORT)) {
            System.out.println(">>> [Server]: 서버가 시작되었습니다.");

            while (true) {
                Socket client = serverSocket.accept();
                System.out.println(">>> [Server]: 새로운 유저 접속: " + client.getInetAddress());

                // 매칭 로직 (동시성 문제를 위해 synchronized 블록 사용)
                handleMatchmaking(client);
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("[Server]: IO 설정 및 소켓 함수 실행 실패");
        }
    }

    private static synchronized void handleMatchmaking(Socket newPlayer) {
        try {
            ObjectOutputStream newOut = new ObjectOutputStream(newPlayer.getOutputStream());
            newOut.flush(); // Header write
            
            ObjectInputStream newIn = new ObjectInputStream(newPlayer.getInputStream()); // Client가 접속하자마자 out을 만드므로 여기서 in만들어도 됨.

            if (waitingPlayer == null) {
                // 1. 대기자가 없는 경우
                waitingPlayer = newPlayer;
                waitingOut = newOut; // 스트림 저장
                waitingIn = newIn;
                
                newOut.writeObject(ConnState.WAIT);    // 클라이언트에게 "로딩(대기)해라" 명령 전송
                newOut.flush();
                System.out.println("[Server]: 유저 대기 중...");
                
            } else {
                // 2. 대기자가 있는 경우 (매칭 성사)
                if (waitingPlayer.getInetAddress().equals(newPlayer.getInetAddress()) && waitingPlayer.getPort() == newPlayer.getPort()) {
                    System.out.println("[Server]: 기존 대기자와 동일한 IP/Port 접속입니다. 매칭하지 않습니다.");
                    return;
                }

                Socket player1 = waitingPlayer;
                Socket player2 = newPlayer;
                ObjectOutputStream p1Out = waitingOut; // 저장된 스트림 사용
                ObjectInputStream p1In = waitingIn;
                
                // 대기석 비우기
                waitingPlayer = null;
                waitingOut = null;
                waitingIn = null;

                System.out.println("[Server]: 매칭 성사! 게임 룸 생성");

                // 두 플레이어에게 게임 시작 신호 전송
                try {
                    p1Out.writeObject(ConnState.START); // 기다리던 P1에게 시작 신호
                    p1Out.flush();
                } catch (IOException e) {
                    System.out.println("[Server]: 대기하던 유저(P1) 연결 끊김. P2를 대기자로 전환.");
                    waitingPlayer = newPlayer;
                    waitingOut = newOut;
                    waitingIn = newIn;
                    
                    newOut.writeObject(ConnState.WAIT);
                    newOut.flush();
                    return;
                }
                
                newOut.writeObject(ConnState.START); // 방금 들어온 P2에게 시작 신호
                newOut.flush();

                // 게임을 담당할 스레드 시작 (이전 답변의 GameRoom과 동일)
                new Thread(new GameRoom(p1Out, p1In, newOut, newIn)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("[Server]#handleMatchmaking: IO 설정 및 함수 실행 실패");
        }
    }


}
