package main;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

import handler.GameRoom;
import ingame.Ranker;
import util.Util;
import util.ConnState;
import util.MsgData;
import util.MsgType;
import util.RankerFilePath;
import util.RankerRepository;

public class CookieRunServer {
    private static Socket waitingPlayer = null;
    private static ObjectOutputStream waitingOut = null;
    private static ObjectInputStream waitingIn = null; // 대기중인 플레이어의 입력 스트림
    private static RankerRepository rankerRepository;
    
    public static void main(String[] args) {
        
        try (ServerSocket serverSocket = new ServerSocket(Util.PORT)) {
            rankerRepository = new RankerRepository();
            // 서버에서는 파일만 불러오는거라서 소켓이 필요하지 않아서 null이여도 안전하다.
            rankerRepository.initServerRankers();

            System.out.println(">>> [Server]: 서버가 시작되었습니다.");

            while (true) {
                Socket client = serverSocket.accept();
                System.out.println(">>> [Server]: 새로운 유저 접속: " + client.getInetAddress());
                ObjectOutputStream clientSockOut = new ObjectOutputStream(client.getOutputStream());
                ObjectInputStream clientSockIn = new ObjectInputStream(client.getInputStream());

                Object o =  clientSockIn.readObject();
                if (o instanceof MsgData<?>) {
                    handleRequest(clientSockOut, (MsgData<?>) o);
                }
                else {
                    // 매칭 로직 (동시성 문제를 위해 synchronized 블록 사용)
                    handleMatchmaking(client, clientSockIn, clientSockOut);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("[Server]: IO 설정 및 소켓 함수 실행 실패");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            System.out.println("[Server]: 클래스를 찾을 수 없습니다.");
        }
    }
    private static synchronized void handleRequest(ObjectOutputStream clientSockOut, MsgData<?> msgData) {
        try {
            rankerRepository.clearRankers();
            rankerRepository.initServerRankers();

            // 클라이언트에서 서버 랭커 리스트 보내기
            if (msgData.getType() == MsgType.GET) {
                sendRankers(clientSockOut);
            }
            else if (msgData.getType() == MsgType.POST) { // 클라이언트에서 추가할 랭커 정보 보내준거 처리하기
                if (msgData.getData() instanceof Ranker) {
                    Ranker ranker = (Ranker) msgData.getData();
                    rankerRepository.addRanker(ranker);
                    System.out.println("newRanker.getName() : " + ranker.getName() + " newRanker.getScore() : " + ranker.getScore());
                }
                rankerRepository.saveFileRankers(RankerFilePath.SERVER_RANKER_PATH);
                
                sendRankers(clientSockOut);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("[Server]: 소켓 통신 오류로 메시지 수신 실패");
            return;
        }
    }
    private static void sendRankers(ObjectOutputStream clientSockOut) throws IOException {
        ArrayList<Ranker> rankers = rankerRepository.getRankers();
        System.out.println("sendRankers: rankers.size() : " + rankers.size());
        clientSockOut.writeObject(rankers);
        clientSockOut.flush();
    }

    private static synchronized void handleMatchmaking(Socket newPlayer, ObjectInputStream newIn, ObjectOutputStream newOut) {
        try {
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
