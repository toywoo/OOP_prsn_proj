package runner;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import ingame.Cookie;
import panels.GamePanel;
import util.CookieSyncData;

public class SyncRunner implements Runnable {
	private ObjectOutputStream out;
	private ObjectInputStream in;
    private Cookie target;
    private Cookie enemy;
    private GamePanel gamePanel;

    public SyncRunner(ObjectOutputStream out, ObjectInputStream in, Cookie myCookie, Cookie enemyCookie, GamePanel gamePanel) {
        this.out = out;
        this.in = in; 
        this.target = myCookie;
        this.enemy = enemyCookie;
        this.gamePanel = gamePanel;
    }

    @Override
    public void run() {
        int lastProcessedJumpCount = 0;
        try {
            while (true) {
                out.writeObject(new CookieSyncData(target, gamePanel));
                out.flush();

                Object assumeCookieData = in.readObject();
                CookieSyncData receiveCookieData = null; // null 방지
                if (assumeCookieData instanceof CookieSyncData) {
                    receiveCookieData = (CookieSyncData) assumeCookieData;
                }
                else {
                    continue;
                }
                enemy.setScore(receiveCookieData.getScore());
                enemy.setDownKeyOn(receiveCookieData.isDownKeyOn());

                int remoteJumpCount = receiveCookieData.getCountJump();
                
                // 점프 감지: 수신된 점프 카운트가 이전에 처리한 카운트보다 클 때만 실행
                if (remoteJumpCount > 0 && remoteJumpCount > lastProcessedJumpCount) {
                    enemy.setJumpScale(receiveCookieData.getJumpScale());
                    // JumpRunner 내부에서 countJump를 1 증가시키므로, 실행 전 값을 조정
                    enemy.setCountJump(remoteJumpCount - 1);
                    
                    new Thread(new JumpRunner(enemy, gamePanel)).start();
                    
                    lastProcessedJumpCount = remoteJumpCount;
                } else if (remoteJumpCount == 0) {
                    lastProcessedJumpCount = 0;
                }
                
                // lifeScore가 -1이면 게임 종료 신호
                if (receiveCookieData.getLifeScore() == -1) {
                    enemy.setGameEnded(true);
                    enemy.setHealth(0); // 종료 시 체력 0 처리 (선택 사항)
                } else {
                    enemy.setHealth(receiveCookieData.getLifeScore());
                    enemy.setGameEnded(false);
                }

                gamePanel.setPeerEscKeyOn(receiveCookieData.isEscKeyOn());
                Thread.sleep(100);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
