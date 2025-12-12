package runner;

import ingame.Cookie;
import panels.GamePanel;
import util.Util;

public class FallRunner implements Runnable {

    private Cookie target;
    private GamePanel gamePanel;

    public FallRunner(Cookie target, GamePanel gamePanel) {
        this.target = target;
        this.gamePanel = gamePanel;
    }

    @Override
    public void run() {
        while (true) {

            target.setFoot(target.getY() + target.getHeight()); // 캐릭터 발 위치 재스캔

            // 발바닥이 발판보다 위에 있으면 작동
            if (!gamePanel.isPaused() // 일시중지가 발동 안됐을 때
                    && target.getFoot() < gamePanel.getNowField() // 공중에 있으며
                    && !target.isJump() // 점프 중이 아니며
                    && !target.isFall() // 떨어지는 중이 아닐 때
                    && !(target == gamePanel.getC2() && gamePanel.getNowField() >= 2000)) { // 상대 쿠키가 낭떨어지일 때는 낙하하지 않음

                target.setFall(true); // 떨어지는 중으로 전환
                System.out.println("낙하");

                if (target.getCountJump() == 2) { // 더블점프가 끝났을 경우 낙하 이미지로 변경
                    target.setNowImage(target.getFallIc().getImage());
                }

                long t1 = Util.getTime(); // 현재시간을 가져온다
                long t2;
                int set = 1; // 처음 낙하량 (0~10) 까지 테스트해보자

                while (target.getFoot() < gamePanel.getNowField()) { // 발이 발판에 닿기 전까지 반복

                    t2 = Util.getTime() - t1; // 지금 시간에서 t1을 뺀다

                    int fallY = set + (int) ((t2) / 40); // 낙하량을 늘린다.

                    target.setFoot(target.getY() + target.getHeight()); // 캐릭터 발 위치 재스캔

                    if (target.getFoot() + fallY >= gamePanel.getNowField()) { // 발바닥+낙하량 위치가 발판보다 낮다면 낙하량을 조정한다.
                        fallY = gamePanel.getNowField() - target.getFoot();
                    }

                    target.setY(target.getY() + fallY); // Y좌표에 낙하량을 더한다

                    if (target.isJump()) { // 떨어지다가 점프를 하면 낙하중지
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
                target.setFall(false);

                if (target.isDownKeyOn() // 다운키를 누른상태고
                        && !target.isJump() // 점프 상태가 아니고
                        && !target.isFall() // 낙하 상태가 아니고
                        && target.getNowImage() != target.getSlideIc().getImage()) { // 쿠키 이미지가 슬라이드 이미지가 아닐 경우

                    target.setNowImage(target.getSlideIc().getImage()); // 쿠키 이미지를 슬라이드로 변경

                } else if (!target.isDownKeyOn() // 다운키를 누른상태가 아니고
                        && !target.isJump() // 점프 상태가 아니고
                        && !target.isFall() // 낙하 상태가 아니고
                        && target.getNowImage() != target.getCookieIc().getImage()) { // 쿠키 이미지가 기본 이미지가 아닐 경우

                    target.setNowImage(target.getCookieIc().getImage());
                }

                if (!target.isJump()) { // 발이 땅에 닿고 점프 중이 아닐 때 더블점프 카운트를 0으로 변경
                    target.setCountJump(0);
                }
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

}
