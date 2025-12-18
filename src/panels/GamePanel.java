package panels;

import java.awt.AlphaComposite;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

import ingame.Back;
import ingame.Cookie;
import ingame.CookieImg;
import ingame.Field;
import ingame.Jelly;
import ingame.MapObjectImg;
import ingame.Tacle;
import lombok.Getter;
import main.Main;
import runner.FallRunner;
import runner.JumpRunner;
import runner.SyncRunner;
import util.CookieType;
import util.Util;

@Getter
public class GamePanel extends JPanel {
	private final int MAX_ITEM_SCORE = 300000; // 30만점을 채우면 랜덤 아이템을 획득할 수 있다.

	// 배경 이미지
	private ImageIcon backIc; // 제일 뒷 배경
	private ImageIcon secondBackIc; // 2번째 배경

	private ImageIcon backIc2;
	private ImageIcon secondBackIc2;

	private ImageIcon backIc3;
	private ImageIcon secondBackIc3;

	private ImageIcon backIc4;
	private ImageIcon secondBackIc4;

	// 젤리 이미지 아이콘들
	private ImageIcon jelly1Ic;
	private ImageIcon jelly2Ic;
	private ImageIcon jelly3Ic;
	private ImageIcon jellyHPIc;

	private ImageIcon jellyEffectIc;

	// 발판 이미지 아이콘들
	private ImageIcon field1Ic; // 발판
	private ImageIcon field2Ic; // 공중발판

	// 장애물 이미지 아이콘들
	private ImageIcon tacle10Ic; // 1칸 장애물
	private ImageIcon tacle20Ic; // 2칸 장애물
	private ImageIcon tacle30Ic; // 3칸 장애물
	private ImageIcon tacle40Ic; // 4칸 장애물

	// 체력 게이지
	private ImageIcon lifeBar;

	// 특수 아이템 게이지
	private ImageIcon itemBar;

	private ImageIcon redBg; // 피격시 붉은 화면

	private ImageIcon jumpButtonIconUp;
	private ImageIcon jumpButtonIconDown;

	// life bar, item bar src
	private ImageIcon slideIconUp;
	private ImageIcon slideIconDown;

	private ImageIcon exItemIcon;
	private ImageIcon noExItemIcon;

	Image jumpBtn;
	Image slideBtn;
	Image itemBtn;

	// 리스트 생성
	private List<Jelly> jellyList; // 젤리 리스트

	private List<Field> fieldList; // 발판 리스트

	private List<Tacle> tacleList; // 장애물 리스트

	private List<Integer> mapLengthList;

	private int mapLength = 0;

	private int runPage = 0; // 한 화면 이동할때마다 체력을 깎기 위한 변수

	private int runStage = 1; // 스테이지를 확인하는 변수이다.

	private int itemScore = 0; // 특수 아이템을 수집하는 변수

	private int gameSpeed = 5; // 게임 속도

	private int nowField = 2000; // 발판의 높이를 저장.

	private String itemInfoMsg = "";

	private JButton escButton; // esc 버튼 (테스트 중)

	private boolean fadeOn = false;

	private boolean escKeyOn = false; // 일시정지를 위한 esc키 확인

	private boolean peerEscKeyOn = false;
	
	// private boolean gameEnded = false;

	private boolean downKeyOn = false; // 다운키 눌렀는지 여부

	private boolean redScreen = false; // 피격시 반짝 붉은 화면 여부

	// 이미지 파일로 된 맵을 가져온다.
	private int[] sizeArr; // 이미지의 넓이와 높이를 가져오는 1차원 배열
	private int[][] colorArr; // 이미지의 x y 좌표의 픽셀 색값을 저장하는 2차원배열

	private Image buffImage; // 더블버퍼 이미지
	private Graphics buffg; // 더블버퍼 g

	private AlphaComposite alphaComposite; // 투명도 관련 오브젝트

	Cookie c1; // 쿠키 오브젝트
	
	Cookie c2; // 상대방 쿠키 오브젝트
	CookieImg oppCookieImg; // 상대방 쿠키 이미지 세트

	Back b11; // 배경1-1 오브젝트
	Back b12; // 배경1-2 오브젝트
	
	Back b21; // 배경2-1 오브젝트
	Back b22; // 배경2-2 오브젝트

	Color backFade; // 배경이 바뀔 때 페이드 아웃 페이드 인 하기 위한 컬러변수

	// 맵 오브젝트의 이미지들
	MapObjectImg mo1;
	MapObjectImg mo2;
	MapObjectImg mo3;
	MapObjectImg mo4;

	// 외부
	JFrame superFrame;
	CardLayout cl;
	Main main;

	// 멀티 플레이 관련
	ObjectInputStream in;
	ObjectOutputStream out;
	private boolean isMultiPlay;


	// 게임패널 생성자 (상위 프레임과 카드레이아웃, 그리고 Main인스턴스를 받는다)
	public GamePanel(JFrame superFrame, CardLayout cl, Object o) {

		this.superFrame = superFrame;
		this.cl = cl;
		this.main = (Main) o;

		// 일시정지 버튼
		escButton = new JButton("back");
		escButton.setBounds(350, 200, 100, 30);
		escButton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				remove(escButton);
				escKeyOn = false;
			}
		});

	}

	// 게임을 세팅한다
	public void gameSet(CookieType ci, boolean isMultiPlay) {

		setFocusable(true);

		this.isMultiPlay = isMultiPlay;

		c1 = new Cookie(ci);

		initObject(); // 게임 내 지형지물 인스턴스 생성

		if (isMultiPlay) {
			try {
				out = main.getOut();
				in = main.getIn();

				out.writeObject(ci);
				out.flush();

				CookieType oppCookieType = (CookieType) in.readObject();
				System.out.println("상대방 캐릭터 ID: " + oppCookieType.toString());

				c2 = new Cookie(oppCookieType);
				c2.setInvincible(true);
				// c2 초기 위치 설정 (c1과 동일하거나 약간 뒤에?)
				c2.setX(c1.getX());
				c2.setY(c1.getY());
			} catch (Exception e) {
				e.printStackTrace();
					
			}
		}

		initListener(); // 키리스너 추가

		runRepaint(); // 리페인트 무한반복 실행
	}

	// 게임을 시작한다
	public void gameStart() {

		mapMove(); // 배경 젤리 발판 장애물 작동

		fall(); // 낙하 스레드 발동
		if (isMultiPlay == true) {
			sync(); // 동기화 스레드 발동
		}

	}

	// 화면을 그린다
	@Override
	protected void paintComponent(Graphics g) {

		// 더블버퍼는 그림을 미리그려놓고 화면에 출력한다.
		// 더블버퍼 관련
		if (buffg == null) {
			buffImage = createImage(this.getWidth(), this.getHeight());
			if (buffImage == null) {
				System.out.println("더블 버퍼링용 오프 스크린 생성 실패");
			} else {
				buffg = buffImage.getGraphics();
			}
		}

		// 투명도 관련
		Graphics2D g2 = (Graphics2D) buffg;

		super.paintComponent(buffg); // 이전 화면을 지운다.

		// 배경이미지를 그린다
		buffg.drawImage(b11.getImage(), b11.getX(), 0, b11.getWidth(), b11.getHeight() * 5 / 4, null);
		buffg.drawImage(b12.getImage(), b12.getX(), 0, b12.getWidth(), b12.getHeight() * 5 / 4, null);
		buffg.drawImage(b21.getImage(), b21.getX(), 0, b21.getWidth(), b21.getHeight() * 5 / 4, null);
		buffg.drawImage(b22.getImage(), b22.getX(), 0, b22.getWidth(), b22.getHeight() * 5 / 4, null);

		// 스테이지 넘어갈시 페이드아웃 인 효과
		if (fadeOn) {
			buffg.setColor(backFade); // 투명하게 하는방법 1
			buffg.fillRect(0, 0, this.getWidth(), this.getHeight());
		}

		// 발판을 그린다
		for (int i = 0; i < fieldList.size(); i++) {

			Field tempFoot = fieldList.get(i);

			// 사양을 덜 잡아먹게 하기위한 조치
			if (tempFoot.getX() > -90 && tempFoot.getX() < 810) { // x값이 -90~810인 객체들만 그린다.

				buffg.drawImage(tempFoot.getImage(), tempFoot.getX(), tempFoot.getY(), tempFoot.getWidth(),
						tempFoot.getHeight(), null);
			}

		}

		// 젤리를 그린다
		for (int i = 0; i < jellyList.size(); i++) {

			Jelly tempJelly = jellyList.get(i);

			if (tempJelly.getX() > -90 && tempJelly.getX() < 810) {

				alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
						(float) tempJelly.getAlpha() / 255);
				g2.setComposite(alphaComposite); // 투명하게 하는방법 2

				buffg.drawImage(tempJelly.getImage(), tempJelly.getX(), tempJelly.getY(), tempJelly.getWidth(),
						tempJelly.getHeight(), null);

				// alpha값을 되돌린다
				alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) 255 / 255);
				g2.setComposite(alphaComposite);
			}
		}

		// 장애물을 그린다
		for (int i = 0; i < tacleList.size(); i++) {

			Tacle tempTacle = tacleList.get(i);

			if (tempTacle.getX() > -90 && tempTacle.getX() < 810) {

				buffg.drawImage(tempTacle.getImage(), tempTacle.getX(), tempTacle.getY(), tempTacle.getWidth(),
						tempTacle.getHeight(), null);
			}
		}

		if (c1.isInvincible()) { // 무적상태일 경우
			// 쿠키의 alpha값을 받아온다
			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) c1.getAlpha() / 255);
			g2.setComposite(alphaComposite);

			// 쿠키를 그린다
			buffg.drawImage(c1.getCookieIc().getImage(), c1.getX() - 110, c1.getY() - 170,
					c1.getCookieIc().getImage().getWidth(null) * 8 / 10, c1.getCookieIc().getImage().getHeight(null) * 8 / 10, null);

			// alpha값을 되돌린다
			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) 255 / 255);
			g2.setComposite(alphaComposite);

		} else { // 무적상태가 아닐 경우

			// 쿠키를 그린다
			buffg.drawImage(c1.getNowImage(), c1.getX() - 110, c1.getY() - 170,
					c1.getCookieIc().getImage().getWidth(null) * 8 / 10, c1.getCookieIc().getImage().getHeight(null) * 8 / 10, null);
		}
		
		// 상대방 쿠키 그리기 (반투명)
		if (c2 != null && isMultiPlay == true) {
			float alpha = 0.6f; // 반투명
			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha);
			g2.setComposite(alphaComposite);

			if (c2.isDownKeyOn() == true && !c2.isJump() && !c2.isFall()) {
				c2.setNowImage(c2.getSlideIc().getImage());
			} else if (!c2.isJump() && !c2.isFall()) {
				c2.setNowImage(c2.getCookieIc().getImage());
			}

			buffg.drawImage(c2.getNowImage(), c2.getX() - 110, c2.getY() - 170,
					c2.getNowImage().getWidth(null) * 8 / 10, c2.getNowImage().getHeight(null) * 8 / 10, null);
			
			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f); // 원복
			g2.setComposite(alphaComposite);
		}

		// 피격시 붉은 화면
		if (redScreen) {

			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) 125 / 255);
			g2.setComposite(alphaComposite);

			buffg.drawImage(redBg.getImage(), 0, 0, this.getWidth(), this.getHeight(), null);

			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) 255 / 255);
			g2.setComposite(alphaComposite);
		}

		// 점수를 그린다
		Util.drawFancyString(g2, Integer.toString(c1.getScore()), 600, 58, 30, Color.WHITE);
		if (isMultiPlay == true) {
			Util.drawFancyString(g2, Integer.toString(c2.getScore()), 600, 88, 30, Color.WHITE);
			if (c2.isGameEnded()) {
				Util.drawFancyString(g2, "상대 패배", 600, 118, 30, Color.WHITE);
			}
			else {
				Util.drawFancyString(g2, String.format("%.1f", (((double)(c2.getHealth()) / 1000) * 100)) + "%", 600, 118, 30, Color.WHITE);
			}
		}

		// 아이템 정보를 그린다
		if (itemInfoMsg != null) {
			Util.drawFancyString(g2, itemInfoMsg, 150, 420, 3, Color.WHITE);
		}

		// 체력게이지를 그린다
		// w: 540 h: 60 -> down -20% w: 432 h: 48
		buffg.drawImage(lifeBar.getImage(), 20, 30, null);
		buffg.setColor(Color.BLACK);
		buffg.fillRect(53 + (int) (376 * ((double) c1.getHealth() / 1000)), 50,
		1 + 376 - (int) (376 * ((double) c1.getHealth() / 1000)), 14);
		
		// 특수아이템 게이지 그리기
		buffg.drawImage(itemBar.getImage(), 14, 70, null);
		buffg.setColor(Color.BLACK);
		buffg.fillRect(75 + (int)(itemScore * 330 / MAX_ITEM_SCORE), 115,  
			1 + 330 - (int)(itemScore * 330 / MAX_ITEM_SCORE), 14);   

		// 특수아이템 버튼을 점수가 넘겼는지 확인 후 그린다
		if (itemScore > MAX_ITEM_SCORE) {
			itemBtn = exItemIcon.getImage();
		}
		else {
			itemBtn = noExItemIcon.getImage();
		}
		// 버튼을 그린다
		buffg.drawImage(jumpBtn, 0, 360, 132, 100, null);
		buffg.drawImage(slideBtn, 650, 360, 132, 100, null);
		buffg.drawImage(itemBtn, 320, 390, 70, 70, null);


		if (isPaused()) { // esc키를 누를경우 화면을 흐리게 만든다

			// alpha값을 반투명하게 만든다
			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) 100 / 255);
			g2.setComposite(alphaComposite);

			buffg.setColor(Color.BLACK);

			buffg.fillRect(0, 0, 850, 550);

			// alpha값을 되돌린다
			alphaComposite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) 255 / 255);
			g2.setComposite(alphaComposite);
		}

		// 버퍼이미지를 화면에 출력한다
		g.drawImage(buffImage, 0, 0, this);

	}

	// 맵 오브젝트 이미지들을 저장
	private void makeMo() {

		mo1 = new MapObjectImg(new ImageIcon("img/Objectimg/map1img/bg1.png"),
				new ImageIcon("img/Objectimg/map1img/bg2.png"), new ImageIcon("img/Objectimg/map1img/jelly1.png"),
				new ImageIcon("img/Objectimg/map1img/jelly2.png"), new ImageIcon("img/Objectimg/map1img/jelly3.png"),
				new ImageIcon("img/Objectimg/map1img/life.png"), new ImageIcon("img/Objectimg/map1img/effectTest.png"),
				new ImageIcon("img/Objectimg/map1img/fieldIc1.png"),
				new ImageIcon("img/Objectimg/map1img/fieldIc2.png"), new ImageIcon("img/Objectimg/map1img/tacle1.gif"),
				new ImageIcon("img/Objectimg/map1img/tacle2.png"), new ImageIcon("img/Objectimg/map1img/tacle3.png"),
				new ImageIcon("img/Objectimg/map1img/tacle3.png"));

		mo2 = new MapObjectImg(new ImageIcon("img/Objectimg/map2img/back1.png"),
				new ImageIcon("img/Objectimg/map2img/back2.png"), new ImageIcon("img/Objectimg/map1img/jelly1.png"),
				new ImageIcon("img/Objectimg/map1img/jelly2.png"), new ImageIcon("img/Objectimg/map1img/jelly3.png"),
				new ImageIcon("img/Objectimg/map1img/life.png"), new ImageIcon("img/Objectimg/map1img/effectTest.png"),
				new ImageIcon("img/Objectimg/map2img/field1.png"), new ImageIcon("img/Objectimg/map2img/field2.png"),
				new ImageIcon("img/Objectimg/map2img/tacle1.png"), new ImageIcon("img/Objectimg/map2img/tacle2.png"),
				new ImageIcon("img/Objectimg/map2img/tacle3.png"), new ImageIcon("img/Objectimg/map2img/tacle3.png"));

		mo3 = new MapObjectImg(new ImageIcon("img/Objectimg/map3img/bg.png"),
				new ImageIcon("img/Objectimg/map3img/bg2.png"), new ImageIcon("img/Objectimg/map1img/jelly1.png"),
				new ImageIcon("img/Objectimg/map1img/jelly2.png"), new ImageIcon("img/Objectimg/map1img/jelly3.png"),
				new ImageIcon("img/Objectimg/map1img/life.png"), new ImageIcon("img/Objectimg/map1img/effectTest.png"),
				new ImageIcon("img/Objectimg/map3img/field.png"), new ImageIcon("img/Objectimg/map3img/field2.png"),
				new ImageIcon("img/Objectimg/map3img/tacle1.png"), new ImageIcon("img/Objectimg/map3img/tacle2.png"),
				new ImageIcon("img/Objectimg/map3img/tacle3.png"), new ImageIcon("img/Objectimg/map3img/tacle3.png"));

		mo4 = new MapObjectImg(new ImageIcon("img/Objectimg/map4img/bback.png"),
				new ImageIcon("img/Objectimg/map4img/bback2.png"), new ImageIcon("img/Objectimg/map1img/jelly1.png"),
				new ImageIcon("img/Objectimg/map1img/jelly2.png"), new ImageIcon("img/Objectimg/map1img/jelly3.png"),
				new ImageIcon("img/Objectimg/map1img/life.png"), new ImageIcon("img/Objectimg/map1img/effectTest.png"),
				new ImageIcon("img/Objectimg/map4img/ffootTest.png"),
				new ImageIcon("img/Objectimg/map4img/ffootTest2.png"),
				new ImageIcon("img/Objectimg/map4img/tacle1.png"), new ImageIcon("img/Objectimg/map4img/tacle2.png"),
				new ImageIcon("img/Objectimg/map4img/tacle2.png"), new ImageIcon("img/Objectimg/map4img/tacle2.png"));

	}

	// 젤리 발판 장애물 등을 인스턴스화
	private void initImageIcon(MapObjectImg mo) {

		// 젤리 이미지 아이콘들
		jelly1Ic = mo.getJelly1Ic();
		jelly2Ic = mo.getJelly2Ic();
		jelly3Ic = mo.getJelly3Ic();
		jellyHPIc = mo.getJellyHPIc();

		jellyEffectIc = mo.getJellyEffectIc();

		// 발판 이미지 아이콘들
		field1Ic = mo.getField1Ic(); // 발판
		field2Ic = mo.getField2Ic(); // 공중발판

		// 장애물 이미지 아이콘들
		tacle10Ic = mo.getTacle10Ic(); // 1칸 장애물
		tacle20Ic = mo.getTacle20Ic(); // 2칸 장애물
		tacle30Ic = mo.getTacle30Ic(); // 3칸 장애물
		tacle40Ic = mo.getTacle40Ic(); // 4칸 장애물
	}

	// 맵의 구조를 그림판 이미지를 받아서 세팅
	private void initMap(int num, int mapLength) {

		String tempMap = null;
		int tempMapLength = 0;

		if (num == 1) {
			tempMap = "img/map/map1.png";
		} else if (num == 2) {
			tempMap = "img/map/map2.png";
		} else if (num == 3) {
			tempMap = "img/map/map3.png";
		} else if (num == 4) {
			tempMap = "img/map/map4.png";
		}

		// 맵 정보 불러오기
		try {
			sizeArr = Util.getSize(tempMap); // 맵 사이즈를 배열에 저장
			colorArr = Util.getPic(tempMap); // 맵 픽셀값을 배열에 저장
		} catch (Exception e1) {
			e1.printStackTrace();
		}

		tempMapLength = sizeArr[0];
		int maxX = sizeArr[0]; // 맵의 넓이
		int maxY = sizeArr[1]; // 맵의 높이

		for (int i = 0; i < maxX; i += 1) { // 젤리는 1칸을 차지하기 때문에 1,1사이즈로 반복문을 돌린다.
			for (int j = 0; j < maxY; j += 1) {
				if (colorArr[i][j] == 16776960) { // 색값이 16776960일 경우 기본젤리 생성
					// 좌표에 40을 곱하고, 넓이와 높이는 30으로 한다.
					jellyList.add(new Jelly(jelly1Ic.getImage(), i * 40 + mapLength * 40, j * 40, 30, 30, 255, 1234));

				} else if (colorArr[i][j] == 13158400) { // 색값이 13158400일 경우 노란젤리 생성
					// 좌표에 40을 곱하고, 넓이와 높이는 30으로 한다.
					jellyList.add(new Jelly(jelly2Ic.getImage(), i * 40 + mapLength * 40, j * 40, 30, 30, 255, 2345));

				} else if (colorArr[i][j] == 9868800) { // 색값이 9868800일 경우 노란젤리 생성
					// 좌표에 40을 곱하고, 넓이와 높이는 30으로 한다.
					jellyList.add(new Jelly(jelly3Ic.getImage(), i * 40 + mapLength * 40, j * 40, 30, 30, 255, 3456));

				} else if (colorArr[i][j] == 16737280) { // 색값이 16737280일 경우 피 물약 생성
					// 좌표에 40을 곱하고, 넓이와 높이는 30으로 한다.
					jellyList.add(new Jelly(jellyHPIc.getImage(), i * 40 + mapLength * 40, j * 40, 30, 30, 255, 4567));
				}
			}
		}

		for (int i = 0; i < maxX; i += 2) { // 발판은 4칸을 차지하는 공간이기 때문에 2,2사이즈로 반복문을 돌린다.
			for (int j = 0; j < maxY; j += 2) {
				if (colorArr[i][j] == 0) { // 색값이 0 일경우 (검은색)
					// 좌표에 40을 곱하고, 넓이와 높이는 80으로 한다.
					fieldList.add(new Field(field1Ic.getImage(), i * 40 + mapLength * 40, j * 40, 80, 80));

				} else if (colorArr[i][j] == 6579300) { // 색값이 6579300 일경우 (회색)
					// 좌표에 40을 곱하고, 넓이와 높이는 80으로 한다.
					fieldList.add(new Field(field2Ic.getImage(), i * 40 + mapLength * 40, j * 40, 80, 80));
				}
			}
		}

		for (int i = 0; i < maxX; i += 2) { // 장애물은 4칸 이상을 차지한다. 추후 수정
			for (int j = 0; j < maxY; j += 2) {
				if (colorArr[i][j] == 16711680) { // 색값이 16711680일 경우 (빨간색) 1칸
					// 좌표에 40을 곱하고, 넓이와 높이는 80으로 한다.
					tacleList.add(new Tacle(tacle10Ic.getImage(), i * 40 + mapLength * 40, j * 40, 80, 80, 0));

				} else if (colorArr[i][j] == 16711830) { // 색값이 16711830일 경우 (분홍) 2칸
					// 좌표에 40을 곱하고, 넓이와 높이는 160으로 한다.
					tacleList.add(new Tacle(tacle20Ic.getImage(), i * 40 + mapLength * 40, j * 40, 80, 160, 0));

				} else if (colorArr[i][j] == 16711935) { // 색값이 16711830일 경우 (핫핑크) 3칸
					// 좌표에 40을 곱하고, 넓이와 높이는 240으로 한다.
					tacleList.add(new Tacle(tacle30Ic.getImage(), i * 40 + mapLength * 40, j * 40, 80, 240, 0));
				}
			}
		}

		this.mapLength = this.mapLength + tempMapLength;
	}

	// makeMo, initImageIcon, imitMap 메서드를 이용해서 객체 생성
	private void initObject() {

		// 생명게이지 크기 변경 후 이미지아이콘
		lifeBar = new ImageIcon("img/Objectimg/lifebar/lifeBar1.png");
		Image tmpLifeBarImg = lifeBar.getImage();
		lifeBar =  new ImageIcon(tmpLifeBarImg.getScaledInstance(432, 48, Image.SCALE_SMOOTH));

		itemBar = new ImageIcon("img/Objectimg/lifebar/itemBar.png");


		// 피격 붉은 이미지
		redBg = new ImageIcon("img/Objectimg/lifebar/redBg.png");

		// 점프버튼
		jumpButtonIconUp = new ImageIcon("img/Objectimg/lifebar/jumpno.png");
		jumpButtonIconDown = new ImageIcon("img/Objectimg/lifebar/jumpdim.png");

		// 슬라이드 버튼
		slideIconUp = new ImageIcon("img/Objectimg/lifebar/slideno.png");
		slideIconDown = new ImageIcon("img/Objectimg/lifebar/slidedim.png");

		// 특수 아이템 버튼
		exItemIcon = new ImageIcon("img/Objectimg/lifebar/exItem.png");
		noExItemIcon = new ImageIcon("img/Objectimg/lifebar/noItem.png");

		jumpBtn = jumpButtonIconUp.getImage();
		slideBtn = slideIconUp.getImage();
		itemBtn = noExItemIcon.getImage();

		jellyList = new ArrayList<>(); // 젤리 리스트

		fieldList = new ArrayList<>(); // 발판 리스트

		tacleList = new ArrayList<>(); // 장애물 리스트

		mapLengthList = new ArrayList<>(); // 다음 맵의 시작지점을 확인하기위한 배열

		// 맵 인스턴스들을 생성

		makeMo();

		initImageIcon(mo1);
		initMap(1, mapLength);
		mapLengthList.add(mapLength);

		initImageIcon(mo2);
		initMap(2, mapLength);
		mapLengthList.add(mapLength);

		initImageIcon(mo3);
		initMap(3, mapLength);
		mapLengthList.add(mapLength);

		initImageIcon(mo4);
		initMap(4, mapLength);

		// 배경이미지 아이콘
		backIc = mo1.getBackIc();
		secondBackIc = mo1.getSecondBackIc();

		backIc2 = mo2.getBackIc();
		secondBackIc2 = mo2.getSecondBackIc();

		backIc3 = mo3.getBackIc();
		secondBackIc3 = mo3.getSecondBackIc();

		backIc4 = mo4.getBackIc();
		secondBackIc4 = mo4.getSecondBackIc();

		// 쿠키의 정면 위치 / 쿠키의 x값과 높이를 더한 값
		c1.setFace(c1.getX() + c1.getWidth());

		// 쿠키의 발밑 위치 / 쿠키의 y값과 높이를 더한 값
		c1.setFoot(c1.getY() + c1.getHeight());

		// 배경1-1 인스턴스 생성
		b11 = new Back(backIc.getImage(), 0, 0, backIc.getImage().getWidth(null), backIc.getImage().getHeight(null));

		// 배경1-2 인스턴스 생성
		b12 = new Back(backIc.getImage(), backIc.getImage().getWidth(null), 0, // y 값 (조정 필요)
				backIc.getImage().getWidth(null), backIc.getImage().getHeight(null));

		// 배경2-1 인스턴스 생성
		b21 = new Back(secondBackIc.getImage(), 0, 0, secondBackIc.getImage().getWidth(null),
				secondBackIc.getImage().getHeight(null));

		// 배경2-2 인스턴스 생성
		b22 = new Back(secondBackIc.getImage(), secondBackIc.getImage().getWidth(null), 0, // y 값 (조정 필요)
				secondBackIc.getImage().getWidth(null), secondBackIc.getImage().getHeight(null));

		backFade = new Color(0, 0, 0, 0);

	}

	// 리스너 추가 메서드
	private void initListener() {
		addKeyListener(new KeyAdapter() { // 키 리스너 추가

			@Override
			public void keyPressed(KeyEvent e) {

				if (e.getKeyCode() == KeyEvent.VK_ESCAPE) { // esc키를 눌렀을 때
					if (!escKeyOn) {
						escKeyOn = true;
						add(escButton);
						repaint(); // 화면을 어둡게 하기위한 리페인트
					} else {
						remove(escButton);
						escKeyOn = false;
					}
				}

				if (!escKeyOn) {
					if (e.getKeyCode() == KeyEvent.VK_SPACE) {// 스페이스 키를 누르고 더블점프가 2가 아닐때
						jumpBtn = jumpButtonIconDown.getImage();
						if (c1.getCountJump() < 2) {
							jump(); // 점프 메서드 가동
						}
					}
					if (e.getKeyCode() == KeyEvent.VK_DOWN) { // 다운키를 눌렀을 때
						slideBtn = slideIconDown.getImage();
						c1.setDownKeyOn(true); // downKeyOn 변수를 true로

						if (c1.getNowImage() != c1.getSlideIc().getImage() // 쿠키이미지가 슬라이드 이미지가 아니고
								&& !c1.isJump() // 점프 중이 아니며
								&& !c1.isFall()) { // 낙하 중도 아닐 때

							c1.setNowImage(c1.getSlideIc().getImage()); // 이미지를 슬라이드이미지로 변경

						}
					}
					if (e.getKeyCode() == KeyEvent.VK_SLASH) {
						if (itemScore > MAX_ITEM_SCORE) {
							Random rand = new Random();
							int randomNum = rand.nextInt(50);
							if (randomNum < 10) {
								// 싱글플레이일 때, 멀티플레이에서 동기화 문제가 일어나서 적용 안 함
								if (!isMultiPlay) { 
									int befGameSpeed = gameSpeed;
									int newGameSpeed = rand.nextInt(3, 12);
									gameSpeed = newGameSpeed;
									System.out.println("랜덤 아이템 효과 발동! gameSpeed: " + gameSpeed);
									itemInfoMsg = String.format("랜덤 아이템 효과 발동! 쿠키 속도 %.1f%%", ((double)(newGameSpeed - befGameSpeed)) * 100 / befGameSpeed);
								}
								else {
									System.out.println("멀티 플레이에 따른 속도 랜덤 아이템 효과 발동 실패!!");
									itemInfoMsg = String.format("랜덤 아이템 효과 발동 실패!!");
								}
							}
							else if (randomNum < 20) {
								int newHealth = rand.nextInt(100, 999);
								int befHealth = c1.getHealth();
								c1.setHealth(newHealth);
								System.out.println("랜덤 아이템 효과 발동! 체력: " + newHealth);
								itemInfoMsg = String.format("랜덤 아이템 효과 발동! 체력 %.1f%%", ((double)(newHealth - befHealth)) * 100 / befHealth);
							}
							else if (randomNum < 30) {
								int newJumpScale = rand.nextInt(6, 12);
								int befJumpScale = c1.getJumpScale();
								c1.setJumpScale(newJumpScale);
								System.out.println("랜덤 아이템 효과 발동! 점프스케일: " + newJumpScale);
								itemInfoMsg = String.format("랜덤 아이템 효과 발동! 점프 높이 %.1f%%", ((double)(newJumpScale - befJumpScale)) * 100 / befJumpScale);
							} 
							else {
								System.out.println("랜덤 아이템 효과 발동 실패!!");
								itemInfoMsg = String.format("랜덤 아이템 효과 발동 실패!!");
							}

							itemScore = 0;
						}
					}
				}
			}

			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_DOWN) { // 다운키를 뗐을 때
					slideBtn = slideIconUp.getImage();
					c1.setDownKeyOn(false); // downKeyOn 변수를 false로

					if (c1.getNowImage() != c1.getCookieIc().getImage() // 쿠키이미지가 기본이미지가 아니고
							&& !c1.isJump() // 점프 중이 아니며
							&& !c1.isFall()) { // 낙하 중도 아닐 때

						c1.setNowImage(c1.getCookieIc().getImage()); // 이미지를 기본이미지로 변경
					}
				}

				if (e.getKeyCode() == KeyEvent.VK_SPACE) {
					jumpBtn = jumpButtonIconUp.getImage();
				}
			}
		});
	}

	// 리페인트 전용 쓰레드 추가 메서드
	private void runRepaint() {
		// 리페인트 전용 쓰레드
		new Thread(new Runnable() {
			@Override
			public void run() {
				while (true) {
					repaint();

					if (isPaused()) { // esc 키를 누를경우 리페인트를 멈춘다
						while (isPaused()) {
							try {
								Thread.sleep(10);
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
					}

					try {
						Thread.sleep(10);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		}).start();
	}

	// 화면을 움직이고 젤리를 먹거나, 장애물에 부딛히는 등의 이벤트를 발생시키는 메서드
	private void mapMove() {
		new Thread(new Runnable() {

			@Override
			public void run() {
				while (true) {

					if (runPage > 800) { // 800픽셀 이동 마다 체력이 10씩 감소한다 (추후 맵길이에 맟추어 감소량 조절)
						c1.setHealth(c1.getHealth() - 10);
						runPage = 0;
					}

					runPage += gameSpeed; // 화면이 이동하면 runPage에 이동한 만큼 저장된다.

						c1.setFoot(c1.getY() + c1.getHeight()); // 캐릭터 발 위치 재스캔
					if (c1.getFoot() > 1999 || c1.getHealth() < 1) {
						c1.setGameEnded(true);
						main.getEndPanel().setResultScore(c1.getScore(), isMultiPlay);
						cl.show(superFrame.getContentPane(), "end");
						main.setGamePanel(new GamePanel(superFrame, cl, main));
						superFrame.requestFocus();
						escKeyOn = true;
					}

					if (isMultiPlay && c2 != null && c2.isGameEnded()) {
						c2.setY(c2.getY() + 10);
						c2.setFoot(c2.getY() + c2.getHeight());
					}

					// 배경 이미지 변경
					if (fadeOn == false) { // 페이드아웃인 상태가 아닐때
						if (mapLength > mapLengthList.get(2) * 40 + 800 && b11.getImage() != backIc4.getImage()) {
							fadeOn = true;
							addStageNum();

							new Thread(new Runnable() {

								@Override
								public void run() {

									backFadeOut();

									b11 = new Back(backIc4.getImage(), 0, 0, backIc4.getImage().getWidth(null),
											backIc4.getImage().getHeight(null));

									b12 = new Back(backIc4.getImage(), backIc4.getImage().getWidth(null), 0,
											backIc4.getImage().getWidth(null), backIc4.getImage().getHeight(null));

									b21 = new Back(secondBackIc4.getImage(), 0, 0,
											secondBackIc4.getImage().getWidth(null),
											secondBackIc4.getImage().getHeight(null));

									b22 = new Back(secondBackIc4.getImage(), secondBackIc4.getImage().getWidth(null), 0,
											secondBackIc4.getImage().getWidth(null),
											secondBackIc4.getImage().getHeight(null));

									backFadeIn();
									fadeOn = false;
								}
							}).start();

						} else if (mapLength > mapLengthList.get(1) * 40 + 800
								&& mapLength < mapLengthList.get(2) * 40 + 800
								&& b11.getImage() != backIc3.getImage()) {
							fadeOn = true;
							addStageNum();
								
							new Thread(new Runnable() {

								@Override
								public void run() {

									backFadeOut();

									b11 = new Back(backIc3.getImage(), 0, 0, backIc3.getImage().getWidth(null),
											backIc3.getImage().getHeight(null));

									b12 = new Back(backIc3.getImage(), backIc3.getImage().getWidth(null), 0,
											backIc3.getImage().getWidth(null), backIc3.getImage().getHeight(null));

									b21 = new Back(secondBackIc3.getImage(), 0, 0,
											secondBackIc3.getImage().getWidth(null),
											secondBackIc3.getImage().getHeight(null));

									b22 = new Back(secondBackIc3.getImage(), secondBackIc3.getImage().getWidth(null), 0,
											secondBackIc3.getImage().getWidth(null),
											secondBackIc3.getImage().getHeight(null));

									backFadeIn();
									fadeOn = false;
								}
							}).start();

						} else if (mapLength > mapLengthList.get(0) * 40 + 800
								&& mapLength < mapLengthList.get(1) * 40 + 800
								&& b11.getImage() != backIc2.getImage()) {
							fadeOn = true;
							addStageNum();
		
							new Thread(new Runnable() {

								@Override
								public void run() {

									backFadeOut();

									b11 = new Back(backIc2.getImage(), 0, 0, backIc2.getImage().getWidth(null),
											backIc2.getImage().getHeight(null));

									b12 = new Back(backIc2.getImage(), backIc2.getImage().getWidth(null), 0,
											backIc2.getImage().getWidth(null), backIc2.getImage().getHeight(null));

									b21 = new Back(secondBackIc2.getImage(), 0, 0,
											secondBackIc2.getImage().getWidth(null),
											secondBackIc2.getImage().getHeight(null));

									b22 = new Back(secondBackIc2.getImage(), secondBackIc2.getImage().getWidth(null), 0,
											secondBackIc2.getImage().getWidth(null),
											secondBackIc2.getImage().getHeight(null));

									backFadeIn();
									fadeOn = false;
								}
							}).start();
						}
					}

					// 배경이미지 변경을 위한 맵이동 길이 측정
					mapLength += gameSpeed;

					if (b11.getX() < -(b11.getWidth() - 1)) { // 배경1-1 이 -(배경넓이)보다 작으면, 즉 화면밖으로 모두나가면 배경 1-2뒤에 붙음
						b11.setX(b11.getWidth());
					}
					if (b12.getX() < -(b12.getWidth() - 1)) { // 배경1-2 가 -(배경넓이)보다 작으면, 즉 화면밖으로 모두나가면 배경 1-1뒤에 붙음
						b12.setX(b12.getWidth());
					}

					if (b21.getX() < -(b21.getWidth() - 1)) { // 배경1-1 이 -(배경넓이)보다 작으면, 즉 화면밖으로 모두나가면 배경 1-2뒤에 붙음
						b21.setX(b21.getWidth());
					}
					if (b22.getX() < -(b22.getWidth() - 1)) { // 배경1-2 가 -(배경넓이)보다 작으면, 즉 화면밖으로 모두나가면 배경 1-1뒤에 붙음
						b22.setX(b22.getWidth());
					}

					// 배경의 x좌표를 -1 해준다 (왼쪽으로 흐르는 효과)
					b11.setX(b11.getX() - gameSpeed / 3);
					b12.setX(b12.getX() - gameSpeed / 3);

					b21.setX(b21.getX() - gameSpeed * 2 / 3);
					b22.setX(b22.getX() - gameSpeed * 2 / 3);

					// 발판위치를 -3 씩 해준다. (왼쪽으로 흐르는 효과)
					for (int i = 0; i < fieldList.size(); i++) {

						Field tempField = fieldList.get(i); // 임시 변수에 리스트 안에 있는 개별 발판을 불러오자

						if (tempField.getX() < -90) { // 발판의 x좌표가 -90 미만이면 해당 발판을 제거한다.(최적화)

							fieldList.remove(tempField);

						} else {

							tempField.setX(tempField.getX() - gameSpeed); // 위 조건에 해당이 안되면 x좌표를 줄이자

						}
					}

					// 젤리위치를 -4 씩 해준다.
					for (int i = 0; i < jellyList.size(); i++) {

						Jelly tempJelly = jellyList.get(i); // 임시 변수에 리스트 안에 있는 개별 젤리를 불러오자

						if (tempJelly.getX() < -90) { // 젤리의 x 좌표가 -90 미만이면 해당 젤리를 제거한다.(최적화)

							fieldList.remove(tempJelly);

						} else {

							tempJelly.setX(tempJelly.getX() - gameSpeed); // 위 조건에 해당이 안되면 x좌표를 줄이자
							if (tempJelly.getImage() == jellyEffectIc.getImage() && tempJelly.getAlpha() > 4) {
								tempJelly.setAlpha(tempJelly.getAlpha() - 5);
							}

							c1.setFoot(c1.getY() + c1.getHeight()); // 캐릭터 발 위치 재스캔

							if ( // 캐릭터의 범위 안에 젤리가 있으면 아이템을 먹는다.
							c1.getNowImage() != c1.getSlideIc().getImage()
									&& tempJelly.getX() + tempJelly.getWidth() * 20 / 100 >= c1.getX()
									&& tempJelly.getX() + tempJelly.getWidth() * 80 / 100 <= c1.getFace()
									&& tempJelly.getY() + tempJelly.getWidth() * 20 / 100 >= c1.getY()
									&& tempJelly.getY() + tempJelly.getWidth() * 80 / 100 <= c1.getFoot()
									&& tempJelly.getImage() != jellyEffectIc.getImage()) {

								if (tempJelly.getImage() == jellyHPIc.getImage()) {
									if ((c1.getHealth() + 100) > 1000) {
										c1.setHealth(1000);
									} else {
										c1.setHealth(c1.getHealth() + 100);
									}
								}
								tempJelly.setImage(jellyEffectIc.getImage()); // 젤리의 이미지를 이펙트로 바꾼다
								c1.setScore(c1.getScore() + tempJelly.getScore()); // 총점수에 젤리 점수를 더한다
								if (itemScore != MAX_ITEM_SCORE) { // 특수아이템 점수 수집을 위해서 젤리 점수를 더한다.
									itemScore += tempJelly.getScore();
								}

							} else if ( // 슬라이딩 하는 캐릭터의 범위 안에 젤리가 있으면 아이템을 먹는다.
							c1.getNowImage() == c1.getSlideIc().getImage()
									&& tempJelly.getX() + tempJelly.getWidth() * 20 / 100 >= c1.getX()
									&& tempJelly.getX() + tempJelly.getWidth() * 80 / 100 <= c1.getFace()
									&& tempJelly.getY() + tempJelly.getWidth() * 20 / 100 >= c1.getY()
											+ c1.getHeight() * 1 / 3
									&& tempJelly.getY() + tempJelly.getWidth() * 80 / 100 <= c1.getFoot()
									&& tempJelly.getImage() != jellyEffectIc.getImage()) {

								if (tempJelly.getImage() == jellyHPIc.getImage()) {
									if ((c1.getHealth() + 100) > 1000) {
										c1.setHealth(1000);
									} else {
										c1.setHealth(c1.getHealth() + 100);
									}
								}
								tempJelly.setImage(jellyEffectIc.getImage()); // 젤리의 이미지를 이펙트로 바꾼다
								c1.setScore(c1.getScore() + tempJelly.getScore()); // 총점수에 젤리 점수를 더한다
								if (itemScore != MAX_ITEM_SCORE) { // 특수아이템 점수 수집을 위해서 젤리 점수를 더한다.
									itemScore += tempJelly.getScore();
								}
							}
						}
					}

					// 장애물위치를 - 4 씩 해준다.
					for (int i = 0; i < tacleList.size(); i++) {

						Tacle tempTacle = tacleList.get(i); // 임시 변수에 리스트 안에 있는 개별 장애물을 불러오자

						if (tempTacle.getX() < -90) {

							fieldList.remove(tempTacle); // 장애물의 x 좌표가 -90 미만이면 해당 젤리를 제거한다.(최적화)

						} else {

							tempTacle.setX(tempTacle.getX() - gameSpeed); // 위 조건에 해당이 안되면 x좌표를 줄이자

							c1.setFace(c1.getX() + c1.getWidth()); // 캐릭터 정면 위치 재스캔
							c1.setFoot(c1.getY() + c1.getHeight()); // 캐릭터 발 위치 재스캔

							if ( // 무적상태가 아니고 슬라이드 중이 아니며 캐릭터의 범위 안에 장애물이 있으면 부딛힌다
							!c1.isInvincible() && c1.getNowImage() != c1.getSlideIc().getImage()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 >= c1.getX()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 <= c1.getFace()
									&& tempTacle.getY() + tempTacle.getHeight() / 2 >= c1.getY()
									&& tempTacle.getY() + tempTacle.getHeight() / 2 <= c1.getFoot()) {

								hit(); // 피격 + 무적 쓰레드 메서드

							} else if ( // 슬라이딩 아닐시 공중장애물
							!c1.isInvincible() && c1.getNowImage() != c1.getSlideIc().getImage()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 >= c1.getX()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 <= c1.getFace()
									&& tempTacle.getY() <= c1.getY()
									&& tempTacle.getY() + tempTacle.getHeight() * 95 / 100 > c1.getY()) {

								hit(); // 피격 + 무적 쓰레드 메서드

							} else if ( // 무적상태가 아니고 슬라이드 중이며 캐릭터의 범위 안에 장애물이 있으면 부딛힌다
							!c1.isInvincible() && c1.getNowImage() == c1.getSlideIc().getImage()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 >= c1.getX()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 <= c1.getFace()
									&& tempTacle.getY() + tempTacle.getHeight() / 2 >= c1.getY()
											+ c1.getHeight() * 2 / 3
									&& tempTacle.getY() + tempTacle.getHeight() / 2 <= c1.getFoot()) {

								hit(); // 피격 + 무적 쓰레드 메서드

							} else if ( // 슬라이딩시 공중장애물
							!c1.isInvincible() && c1.getNowImage() == c1.getSlideIc().getImage()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 >= c1.getX()
									&& tempTacle.getX() + tempTacle.getWidth() / 2 <= c1.getFace()
									&& tempTacle.getY() < c1.getY() && tempTacle.getY()
											+ tempTacle.getHeight() * 95 / 100 > c1.getY() + c1.getHeight() * 2 / 3) {

								hit(); // 피격 + 무적 쓰레드 메서드
							}
						}
					}

					// 쿠키가 밟을 발판을 계산하는 코드
					int tempField; // 발판위치를 계속 스캔하는 지역변수
					int tempNowField; // 캐릭터와 발판의 높이에 따라 저장되는 지역변수, 결과를 nowField에 저장한다

					// 쿠키가 무적상태라면 낙사 하지 않기 때문에 400으로 세팅 / 무적이 아니라면 2000(낙사지점);
					if (c1.isInvincible()) {
						tempNowField = 400;
					} else {
						tempNowField = 2000;
					}

					for (int i = 0; i < fieldList.size(); i++) { // 발판의 개수만큼 반복

						int tempX = fieldList.get(i).getX(); // 발판의 x값

						if (tempX > c1.getX() - 60 && tempX <= c1.getFace()) { // 발판이 캐릭 범위 안이라면

							tempField = fieldList.get(i).getY(); // 발판의 y값을 tempField에 저장한다

							c1.setFoot(c1.getY() + c1.getHeight()); // 캐릭터 발 위치 재스캔

							// 발판위치가 tempNowField보다 높고, 발바닥 보다 아래 있다면
							// 즉, 캐릭터 발 아래에 제일 높이 있는 발판이라면 tempNowField에 저장한다.
							if (tempField < tempNowField && tempField >= c1.getFoot()) {

								tempNowField = tempField;

							}
						}
					}

					nowField = tempNowField; // 결과를 nowField에 업데이트 한다.

					if (isPaused()) { // esc키를 누르면 게임이 멈춘다
						while (isPaused()) {
							try {
								Thread.sleep(10);
							} catch (InterruptedException e) {
								e.printStackTrace();
							}
						}
					}

					try {
						Thread.sleep(10);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}

				}
			}
			// 스테이지 번호를 증가 시키고 스테이지가 넘어가면 게임속도를 1 증가시킨다.
			private void addStageNum() {
				runStage++;
				gameSpeed++;
			}
		}).start();
	}

	// 부딛혔을 때 일어나는 상태를 담당하는 메서드
	private void hit() {
		new Thread(new Runnable() {

			@Override
			public void run() {

				c1.setInvincible(true); // 쿠키를 무적상태로 전환

				System.out.println("피격무적시작");

				redScreen = true; // 피격 붉은 이펙트 시작

				c1.setHealth(c1.getHealth() - 100); // 쿠키의 체력을 100 깎는다

				c1.setNowImage(c1.getHitIc().getImage()); // 쿠키를 부딛힌 모션으로 변경

				c1.setAlpha(80); // 쿠키의 투명도를 80으로 변경

				try { // 0.5초 대기
					Thread.sleep(250);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}

				redScreen = false; // 피격 붉은 이펙트 종료

				try { // 0.5초 대기
					Thread.sleep(250);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}

				if (c1.getNowImage() == c1.getHitIc().getImage()) { // 0.5초 동안 이미지가 바뀌지 않았다면 기본이미지로 변경

					c1.setNowImage(c1.getCookieIc().getImage());

				}

				for (int j = 0; j < 11; j++) { // 2.5초간 캐릭터가 깜빡인다. (피격후 무적 상태를 인식)

					if (c1.getAlpha() == 80) { // 이미지의 알파값이 80이면 160으로

						c1.setAlpha(160);

					} else { // 아니면 80으로

						c1.setAlpha(80);

					}
					try {
						Thread.sleep(250);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}

				c1.setAlpha(255); // 쿠키의 투명도를 정상으로 변경

				c1.setInvincible(false);
				System.out.println("피격무적종료");
			}
		}).start();
	}

	// 낙하 메서드
	private void fall() {
		new Thread(new FallRunner(c1, this)).start();
		if (isMultiPlay == true) {
			new Thread(new FallRunner(c2, this)).start();
		}
	}

	// 점프 메서드
	private void jump() {
		new Thread(new JumpRunner(c1, this)).start();
	}

	// 상대 데이터 동기화 메서드
	private void sync() {
		new Thread(new SyncRunner(out, in, c1, c2, this)).start();
	}

	private void backFadeOut() {
		for (int i = 0; i < 256; i += 2) {
			backFade = new Color(0, 0, 0, i);
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}

	}

	private void backFadeIn() {
		for (int i = 255; i >= 0; i -= 2) {
			backFade = new Color(0, 0, 0, i);
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}

	public void setEscKeyOn(boolean escKeyOn) {
		this.escKeyOn = escKeyOn;
	}

	
	public void setPeerEscKeyOn(boolean peerEscKeyOn) {
		this.peerEscKeyOn = peerEscKeyOn;
	}
	
	
	public boolean isPaused() {
		return escKeyOn || peerEscKeyOn;
	}

	public void setGameSpeed(int gameSpeed) {
		this.gameSpeed = gameSpeed;
	}
	public void addGameSpeed(int delta) {
		this.gameSpeed += delta;
	}

	public int getGameSpeed() {
		return this.gameSpeed;
	}
}