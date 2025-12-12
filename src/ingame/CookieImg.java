package ingame;

import javax.swing.ImageIcon;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import util.CookieType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CookieImg {
	private ImageIcon cookieIc; // 기본모션
	private ImageIcon jumpIc; // 점프모션
	private ImageIcon doubleJumpIc; // 더블점프모션
	private ImageIcon fallIc; // 낙하모션(더블 점프 후)
	private ImageIcon slideIc; // 슬라이드 모션
	private ImageIcon hitIc; // 부딛히는 모션

	public CookieImg(CookieType cookieType) {
		switch (cookieType) {
			case COOKIE1:
				cookieIc = new ImageIcon("img/cookieimg/cookie1/player_origin.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie1/player_up.gif");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie1/player_doubleup.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie1/player_jumpend.png");
				slideIc = new ImageIcon("img/cookieimg/cookie1/player_down.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie1/player_attack.png");
				break;

			case COOKIE2:
				cookieIc = new ImageIcon("img/cookieimg/cookie2/normal.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie2/jump.gif");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie2/doublejump.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie2/fall.png");
				slideIc = new ImageIcon("img/cookieimg/cookie2/slide.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie2/hit.gif");
				break;
			
			case COOKIE3:
				cookieIc = new ImageIcon("img/cookieimg/cookie3/cookie.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie3/jump.png");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie3/doublejump.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie3/fall.png");
				slideIc = new ImageIcon("img/cookieimg/cookie3/slide.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie3/hit.png");
				break;
			
			case COOKIE4:
				cookieIc = new ImageIcon("img/cookieimg/cookie4/kch.gif");
				jumpIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				doubleJumpIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				fallIc = new ImageIcon("img/cookieimg/cookie4/kjump.gif");
				slideIc = new ImageIcon("img/cookieimg/cookie4/kslide.gif");
				hitIc = new ImageIcon("img/cookieimg/cookie4/kch.gif");
				break;
			
			default:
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
