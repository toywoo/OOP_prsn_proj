package util;

import java.io.Serializable;

import ingame.Cookie;
import lombok.Data;
import panels.GamePanel;

@Data
public class CookieSyncData implements Serializable {
    private int x;
    private int y;
    private int jumpScale;
    private int score;
    private int lifeScore;

    private boolean isFall;
    private boolean fadeOn;
    private boolean escKeyOn;
    private boolean downKeyOn;

    private boolean jump;
    private int countJump;

    public CookieSyncData(Cookie target, GamePanel gamePanel) {
        this.x = target.getX();
        this.y = target.getY();
        this.jumpScale = target.getJumpScale();
        this.score = target.getScore();
        
        // gameEnded 상태를 동기화하기 위해 lifeScore 필드를 활용
        // lifeScore가 -1이면 게임 종료로 간주
        if (target.isGameEnded()) {
            this.lifeScore = -1;
        } else {
            this.lifeScore = target.getHealth();
        }

        this.fadeOn = gamePanel.isFadeOn();
        this.escKeyOn = gamePanel.isEscKeyOn() && !target.isGameEnded();
        this.downKeyOn = target.isDownKeyOn();

        this.jump = target.isJump();
        this.countJump = target.getCountJump();
    }
}
