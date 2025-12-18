package main;

import java.awt.EventQueue;
import java.awt.event.MouseEvent;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.net.Socket;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import panels.EndPanel;
import panels.GamePanel;
import panels.IntroPanel;
import panels.MatchLoadPanel;
import panels.SelectPanel;
import util.Util;
import util.ConnState;
import util.CookieType;

import java.awt.CardLayout;

// windowBuilder 로 프레임만 제작하고 나머지는 입력

public class Main extends listenAdapter {

	private JFrame frame; // 창을 띄우기 위한 프레임

	private IntroPanel introPanel; // 인트로

	private SelectPanel selectPanel; // 캐릭터 선택

	private GamePanel gamePanel; // 게임진행

	private EndPanel endPanel; // 게임결과

	private MatchLoadPanel matchLoadPanel; // 게임결과

	private CardLayout cl; // 카드 레이이웃 오브젝트

	// private Cookie ci; // 쿠키이미지

	private Socket socket;

	private ObjectOutputStream out;
	
	private ObjectInputStream in;

	public Socket getSocket() {
		return socket;
	}

	public ObjectOutputStream getOut() {
		return out;
	}

	public ObjectInputStream getIn() {
		return in;
	}

	public GamePanel getGamePanel() {
		return gamePanel;
	}

	public void setGamePanel(GamePanel gamePanel) {
		this.gamePanel = gamePanel;
	}

	public EndPanel getEndPanel() {
		return endPanel;
	}


	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Main window = new Main();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public Main() {
		initialize();
	}

	private void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 800, 500); // 창 사이즈 (100,100좌표는 아래의 frame.setLocationRelativeTo(null) 때문에 의미가 없어진다)
		frame.setLocationRelativeTo(null); // 창을 화면 중앙에 배치
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 엑스버튼을 누르면 종료
		cl = new CardLayout(0, 0); // 카드레이아웃 객체 생성
		frame.getContentPane().setLayout(cl); // 프레임을 카드레이아웃으로 변경

		introPanel = new IntroPanel();
		introPanel.addMouseListener(this); // intro패널은 여기서 바로 넣는 방식으로 마우스리스너를 추가함.
		
		selectPanel = new SelectPanel(this); // Main의 리스너를 넣기위한 this
		gamePanel = new GamePanel(frame, cl, this); // Main의 프레임 및 카드레이아웃을 이용하고 리스너를 넣기위한 this
		endPanel = new EndPanel(this); // Main의 리스너를 넣기위한 this

		matchLoadPanel = new MatchLoadPanel(this);
		
		// 모든 패널의 레이아웃을 null로 변환
		introPanel.setLayout(null);
		selectPanel.setLayout(null);
		gamePanel.setLayout(null);
		endPanel.setLayout(null);
		matchLoadPanel.setLayout(null);
		
		// 프레임에 패널들을 추가한다.(카드 레이아웃을 위한 패널들)
		frame.getContentPane().add(introPanel, "intro");
		frame.getContentPane().add(selectPanel, "select");
		frame.getContentPane().add(gamePanel, "game");
		frame.getContentPane().add(endPanel, "end");
		frame.getContentPane().add(matchLoadPanel, "matchLoad");
	}

	boolean isConnectMatch() {
		try {
            this.socket = new Socket(Util.IP, Util.PORT);
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());
            
            this.out.writeObject("MATCH"); // 서버의 readObject 대기를 풀기 위한 더미 데이터 전송
            this.out.flush();

            // 서버로부터 첫 번째 지시를 기다림
    
            ConnState command = (ConnState) in.readObject();

            if (command == ConnState.WAIT) {  
				// 대기 상태에서 다시 서버의 다음 신호("START")를 기다림
				ConnState nextCommand = (ConnState) in.readObject();
				if (nextCommand == ConnState.START) {
					return true;
				}

			} else if (command == ConnState.START) {
				// 대기 없이 바로 시작 (내가 2번째로 들어온 경우)
				return true;
			}

			return false;
			
        } catch (IOException e) {
            e.printStackTrace();
			System.out.println("[Client]: IO 설정 및 함수 실행 실패");
            return false;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
			System.out.println("[Client]: 패킷 역직렬화 실패");
            return false;
        }
    }

	@Override
	public void mousePressed(MouseEvent e) { // mouseClicked로 변경가능
		if (e.getComponent().toString().contains("IntroPanel")) { // IntroPanel에서 마우스를 눌렀다면
			try {
				Thread.sleep(300);
			} catch (InterruptedException e1) {
				e1.printStackTrace();
			}
			cl.show(frame.getContentPane(), "select"); // select패널을 카드레이아웃 최상단으로 변경
			selectPanel.requestFocus(); // 리스너를 select패널에 강제로 줌
			
		} else if (e.getComponent().getName().equals("StartBtn")) { // StartBtn이라는 이름을 가진 버튼을 눌렀다면
			if (selectPanel.getCi() == CookieType.NONE) {
				JOptionPane.showMessageDialog(null, "캐릭터를 골라주세요"); // 캐릭터를 안골랐을경우 팝업
			} else {
				cl.show(frame.getContentPane(), "game"); // 캐릭터를 골랐다면 게임패널을 카드레이아웃 최상단으로 변경
				gamePanel.gameSet(selectPanel.getCi(), false); // 싱글플레이
				gamePanel.gameStart(); // 게임시작
				gamePanel.requestFocus(); // 리스너를 game패널에 강제로 줌
			}
			
		} else if (e.getComponent().getName().equals("multiStartBtn")) {
			if (selectPanel.getCi() == CookieType.NONE) {
				JOptionPane.showMessageDialog(null, "캐릭터를 골라주세요"); // 캐릭터를 안골랐을경우 팝업
			} else {
				cl.show(frame.getContentPane(), "matchLoad");
				matchLoadPanel.requestFocus();
				System.out.println("멀티 게임 서버 연결 시도 시작");
				
				new Thread(new Runnable() {
					@Override
					public void run() {
						if (isConnectMatch()) {
							System.out.println("멀티 게임 서버 연결 성공");
							EventQueue.invokeLater(new Runnable() {
								public void run() {
									cl.show(frame.getContentPane(), "game");
									gamePanel.gameSet(selectPanel.getCi(), true); // 쿠키이미지를 넘겨주고 게임패널 세팅
									gamePanel.gameStart(); // 게임시작
									gamePanel.requestFocus(); // 리스너를 game패널에 강제로 줌
								}
							});
						} else {
							EventQueue.invokeLater(new Runnable() {
								public void run() {
									JOptionPane.showMessageDialog(null, "서버 연결 실패! 다음에 다시 시도해주세요.");
									cl.show(frame.getContentPane(), "intro");
									introPanel.requestFocus();
								}
							});
						}
					}
				}).start();
			} 
		} else if (e.getComponent().getName().equals("cancelConnBtn")) {
			System.out.println("[Client]: 멀티 게임 서버 연결 취소");
			cl.show(frame.getContentPane(), "intro");
			introPanel.requestFocus();
			
			new Thread(new Runnable() {
				@Override
				public void run() {
					System.out.println("[Client]: 멀티 게임 클라이언트 소켓 닫아서 연결 취소");
					try {
						if (socket != null && !socket.isClosed()) {
							socket.close();
						}
					} catch (IOException e) {
						e.printStackTrace();
						System.out.println("[Client]: 소켓 닫기 실패"); 
					}
				}
			}).start();

		} else if (e.getComponent().getName().equals("endAccept")) { // endAccept 이라는 이름을 가진 버튼을 눌렀다면
			frame.getContentPane().remove(gamePanel); // 방금 했던 게임 패널을 프레임에서 삭제
			gamePanel = new GamePanel(frame, cl, this); // 게임패널을 새 패널로 교체
			gamePanel.setLayout(null);
			frame.getContentPane().add(gamePanel, "game"); // 프레임에 새 게임패널 추가(카드레이아웃 하단)
			
			frame.getContentPane().remove(selectPanel); // 방금 선택했던 select패널을 삭제
			selectPanel = new SelectPanel(this); // select 패널을 새 패널로 교체
			selectPanel.setLayout(null);
			frame.getContentPane().add(selectPanel, "select"); // 프레임에 새 select패널 추가(카드레이아웃 하단)
			cl.show(frame.getContentPane(), "select"); // 새 select패널을 카드레이아웃 최상단으로 이동 (화면에 보임)
			selectPanel.requestFocus(); // 리스너를 select패널에 강제로 줌
		}
	}
}
