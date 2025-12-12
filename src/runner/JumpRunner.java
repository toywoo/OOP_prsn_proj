package runner;

import javax.swing.ImageIcon;

import ingame.Cookie;
import panels.GamePanel;
import util.Util;

public class JumpRunner implements Runnable {
    private Cookie target;
    private int jumpScale;
    private ImageIcon jumpIc;
    private ImageIcon doubleJumpIc;
    private GamePanel gamePanel;

    public JumpRunner(Cookie target, GamePanel gamePanel) {
        this.target = target;
        this.gamePanel = gamePanel;
        this.jumpScale = target.getJumpScale();
        this.jumpIc = target.getJumpIc();
        this.doubleJumpIc = target.getDoubleJumpIc();
    }

    @Override
    public void run() {

        target.setCountJump(target.getCountJump() + 1); // 점프 횟수 증가

        int nowJump = target.getCountJump(); // 이번점프가 점프인지 더블점프인지 저장

        target.setJump(true); // 점프중으로 변경

        if (target.getCountJump() == 1) { // 점프 횟수가 1이라면

            System.out.println("점프");
            target.setNowImage(jumpIc.getImage());

        } else if (target.getCountJump() == 2) { // 점프 횟수가 2라면

            System.out.println("더블점프");
            target.setNowImage(doubleJumpIc.getImage());

        }

        long t1 = Util.getTime(); // 현재시간을 가져온다
        long t2;
        int jumpY = 1; // 1이상으로만 설정하면 된다.(while문 조건 때문)

        while (jumpY >= 0) { // 상승 높이가 0일때까지 반복

            t2 = Util.getTime() - t1; // 지금 시간에서 t1을 뺀다

            jumpY = jumpScale - (int) ((t2) / 40); // jumpY 를 세팅한다.

            target.setY(target.getY() - jumpY); // Y값을 변경한다.

            if (nowJump != target.getCountJump()) { // 점프가 한번 더되면 첫번째 점프는 멈춘다.
                break;
            }

            if (gamePanel.isPaused()) {
                long tempT1 = Util.getTime();
                long tempT2 = 0;
                while (gamePanel.isPaused()) {
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                tempT2 = Util.getTime() - tempT1;
                t1 = t1 + tempT2;
            }

            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        if (nowJump == target.getCountJump()) { // 점프가 진짜 끝났을 때를 확인
            target.setJump(false); // 점프상태를 false로 변경
        }

    }
}

