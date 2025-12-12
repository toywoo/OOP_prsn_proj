package ingame;

import java.awt.Image;

import javax.swing.ImageIcon;

import lombok.Data;
import util.CookieType;

@Data
public class Cookie {
	
	// private Image image; // 쿠키 이미지
	private ImageIcon cookieIc; // 기본모션
	private ImageIcon jumpIc; // 점프모션
	private ImageIcon doubleJumpIc; // 더블점프모션
	private ImageIcon fallIc; // 낙하모션(더블 점프 후)
	private ImageIcon slideIc; // 슬라이드 모션
	private ImageIcon hitIc; // 부딛히는 모션
	
	// 쿠키의 좌표와 넓이 높이
	private int x = 160;
	private int y = 0;
	private int width = 80;
	private int height = 120;
	
	// 쿠키의 투명도 (0이 투명, 255가 완전 불투명)
	private int alpha = 255;
	
	// 쿠키의 체력
	private int health = 1000;
	
	// 쿠키의 상태 (거대화와 가속화 미구현)
	private int big = 0; // 거대화 남은 시간
	private int fast = 0; // 가속화 남은 시간
	private int countJump = 0; // 점프 횟수
	private boolean invincible = false; // 무적 여부
	private boolean fall = false; // 낙하 여부
	private boolean jump = false; // 점프 여부

	private int face; // 쿠키의 정면
	private int foot; // 쿠키의 발

	private int score = 0;

	private int jumpScale = 8; // 점프 계수 설정 (default set: 8, range: 6 ~ 12)

	private CookieType cookieType = CookieType.NONE;

	private Image nowImage;

	// 쿠키 이벤트용
	private boolean downKeyOn = false; // 다운키 눌렀는지 여부
	private boolean gameEnded = false;


	
	public Cookie(CookieType cookieType) {
		this.cookieType = cookieType;

		switch (cookieType) {
			case COOKIE1:
				nowImage = new ImageIcon("img/cookieimg/cookie1/player_origin.gif").getImage();
				cookieIc = new ImageIcon("img/cookieimg/cookie1/player_origin.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie1/player_up.gif");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie1/player_doubleup.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie1/player_jumpend.png");
				slideIc = new ImageIcon("img/cookieimg/cookie1/player_down.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie1/player_attack.png");
				break;

			case COOKIE2:
				nowImage = new ImageIcon("img/cookieimg/cookie2/normal.gif").getImage();
				cookieIc = new ImageIcon("img/cookieimg/cookie2/normal.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie2/jump.gif");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie2/doublejump.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie2/fall.png");
				slideIc = new ImageIcon("img/cookieimg/cookie2/slide.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie2/hit.gif");
				break;
			
			case COOKIE3:
				nowImage = new ImageIcon("img/cookieimg/cookie3/cookie.gif").getImage();
				cookieIc = new ImageIcon("img/cookieimg/cookie3/cookie.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie3/jump.png");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie3/doublejump.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie3/fall.png");
				slideIc = new ImageIcon("img/cookieimg/cookie3/slide.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie3/hit.png");
				break;
			
			case COOKIE4:
				nowImage = new ImageIcon("img/cookieimg/cookie4/kch.gif").getImage();
				cookieIc = new ImageIcon("img/cookieimg/cookie4/kch.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				slideIc = new ImageIcon("img/cookieimg/cookie4/kslide.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie4/kch.gif");
				break;
			
			default:
				nowImage = new ImageIcon("img/cookieimg/cookie4/kch.gif").getImage();
				cookieIc = new ImageIcon("img/cookieimg/cookie4/kch.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				slideIc = new ImageIcon("img/cookieimg/cookie4/kslide.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie4/kch.gif");
				break;
		}
	}
}

