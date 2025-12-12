package panels;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ingame.Cookie;
import util.CookieType;

public class SelectPanel extends JPanel {

	
	// 선택할 캐릭터 이미지 아이콘
	private ImageIcon ch01 = new ImageIcon("img/select/selectCh1.png");
	private ImageIcon ch02 = new ImageIcon("img/select/selectCh2.png");
	private ImageIcon ch03 = new ImageIcon("img/select/selectCh3.png");
	private ImageIcon ch04 = new ImageIcon("img/select/selectCh4.png");

	// 선택된 캐릭터 이미지 아이콘
	private ImageIcon ch011 = new ImageIcon("img/select/selectedCh1.png");
	private ImageIcon ch022 = new ImageIcon("img/select/selectedCh2.png");
	private ImageIcon ch033 = new ImageIcon("img/select/selectedCh3.png");
	private ImageIcon ch044 = new ImageIcon("img/select/selectedCh4.png");

	// 시작 버튼 이미지아이콘
	private ImageIcon start = new ImageIcon("img/select/GameStartBtn.png");
    private ImageIcon multiStartImg = new ImageIcon("img/select/MultiGameStartBtn.png");
	
	// 이미지를 선택할 버튼
	private JButton ch1;
	private JButton ch2;
	private JButton ch3;
	private JButton ch4;

	// 시작 버튼
	private JButton StartBtn;
    private JButton multiStartBtn;
	
	// 게임에서 사용할 쿠키 이미지들을 담을 오브젝트
	private Cookie ci;

	// 쿠키 이미지를 메인에서 gamePanel로 보내기 위한 게터
	public CookieType getCi() {
		return ci.getCookieType();
	}

	public SelectPanel(Object o) {

		// 시작 버튼
		StartBtn = new JButton(start);
		StartBtn.setName("StartBtn");
		StartBtn.addMouseListener((MouseListener) o);
		StartBtn.setBounds(54, 350, 291, 81);
		add(StartBtn);
		StartBtn.setBorderPainted(false);
		StartBtn.setContentAreaFilled(false);
		StartBtn.setFocusPainted(false);

		// 멀티플레이 버튼
		multiStartBtn = new JButton(multiStartImg);
		multiStartBtn.setName("multiStartBtn");
		multiStartBtn.addMouseListener((MouseListener) o);
		multiStartBtn.setBounds(435, 350, 291, 81);
		add(multiStartBtn);
		multiStartBtn.setBorderPainted(false);
		multiStartBtn.setContentAreaFilled(false);
		multiStartBtn.setFocusPainted(false);

		// 캐릭터 ch1
		ch1 = new JButton(ch01);
		ch1.setName("ch1");
		ch1.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				ch1.setIcon(ch011);
				ch2.setIcon(ch02);
				ch3.setIcon(ch03);
				ch4.setIcon(ch04);
				ci = new Cookie(CookieType.COOKIE1);
			}
		});
		ch1.setBounds(90, 52, 150, 200);
		add(ch1);
		ch1.setBorderPainted(false);
		ch1.setContentAreaFilled(false);
		ch1.setFocusPainted(false);

		// 캐릭터 ch2
		ch2 = new JButton(ch02);
		ch2.setName("ch2");
		ch2.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				ch1.setIcon(ch01);
				ch2.setIcon(ch022);
				ch3.setIcon(ch03);
				ch4.setIcon(ch04);
				ci = new Cookie(CookieType.COOKIE2);
			}
		});
		ch2.setBounds(238, 52, 150, 200);
		add(ch2);
		ch2.setBorderPainted(false);
		ch2.setContentAreaFilled(false);
		ch2.setFocusPainted(false);

		// 캐릭터 ch3
		ch3 = new JButton(ch03);
		ch3.setName("ch3");
		ch3.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				ch1.setIcon(ch01);
				ch2.setIcon(ch02);
				ch3.setIcon(ch033);
				ch4.setIcon(ch04);
				ci = new Cookie(CookieType.COOKIE3);
			}
		});
		ch3.setBounds(386, 52, 150, 200);
		add(ch3);
		ch3.setBorderPainted(false);
		ch3.setContentAreaFilled(false);
		ch3.setFocusPainted(false);

		// 캐릭터 ch4
		ch4 = new JButton(ch04);
		ch4.setName("ch4");
		ch4.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				ch1.setIcon(ch01);
				ch2.setIcon(ch02);
				ch3.setIcon(ch03);
				ch4.setIcon(ch044);
				ci = new Cookie(CookieType.COOKIE4);
			}
		});
		ch4.setBounds(534, 52, 150, 200);
		add(ch4);
		ch4.setBorderPainted(false);
		ch4.setContentAreaFilled(false);
		ch4.setFocusPainted(false);
		
		// 배경
		JLabel selectBg = new JLabel("");
		selectBg.setForeground(Color.ORANGE);
		selectBg.setHorizontalAlignment(SwingConstants.CENTER);
		selectBg.setIcon(new ImageIcon("img/select/selectBg.png"));
		selectBg.setBounds(0, 0, 784, 461);
		add(selectBg);

		// 캐릭터 선택 타이틀
		JLabel selectTxt = new JLabel("");
		selectTxt.setHorizontalAlignment(SwingConstants.CENTER);
		selectTxt.setIcon(new ImageIcon("img/select/selectTxt.png"));
		selectTxt.setBounds(174, 20, 397, 112);
		add(selectTxt);

	}
}
