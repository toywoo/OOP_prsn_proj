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
        try {
            while (true) {
                out.writeObject(new CookieSyncData(target, gamePanel));
                out.flush();

                CookieSyncData receiveCookieData = (CookieSyncData) in.readObject();
                enemy.setScore(receiveCookieData.getScore());

                enemy.setDownKeyOn(receiveCookieData.isDownKeyOn());
                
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
                // TODO 상대 쿠키 정보 제공
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
