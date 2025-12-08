package panels;

import java.awt.Color;
import java.awt.Font;
import java.awt.SystemColor;
import java.awt.event.MouseListener;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ingame.Ranker;

public class EndPanel extends JPanel {
	
	private ImageIcon homeBtn = new ImageIcon("img/end/homeButton.png");
	private JButton btnNewButton;
	private JLabel lblNewLabel_1;
	private JLabel lblNewLabel_2;
	private JLabel lblNewLabel;
	private LeaderBoardPanel leaderBoardPanel;
	private JPanel addRankerPanel;
	private int resultScore;
	ArrayList<Ranker> rankers;
	
	public void setResultScore(int resultScore) {
		this.resultScore = resultScore;
		lblNewLabel_2.setText(resultScore+"");
	}

	public EndPanel(Object o) {
		rankers = new ArrayList<>();

		//???
		btnNewButton = new JButton(homeBtn);
		btnNewButton.setName("endAccept");
		btnNewButton.addMouseListener((MouseListener) o);
		btnNewButton.setBounds(550, 370, 199, 81);
		btnNewButton.setBorderPainted(false);
		btnNewButton.setFocusPainted(false);
		btnNewButton.setContentAreaFilled(false);
		add(btnNewButton);
		
		
		//???? ???? 
		lblNewLabel_1 = new JLabel("SCORE");	
		lblNewLabel_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1.setFont(new Font("Gill Sans Ultra Bold", Font.PLAIN, 37));
		lblNewLabel_1.setBounds(451, 0, 205, 55);
		add(lblNewLabel_1);
		
		lblNewLabel_2 = new JLabel("0");
		lblNewLabel_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_2.setFont(new Font("Harlow Solid Italic", Font.PLAIN, 49));
		lblNewLabel_2.setBounds(313, 52, 459, 87);
		add(lblNewLabel_2);
		
		getRanker();

		leaderBoardPanel = new LeaderBoardPanel(this);
		leaderBoardPanel.setBounds(10, 50, 392, 350);
		leaderBoardPanel.setBackground(new Color(153, 204, 255, 150));
		add(leaderBoardPanel);
		
		addRankerPanel = new AddRankerPanel(this);
		addRankerPanel.setBounds(550, 230, 200, 200);
		addRankerPanel.setOpaque(false);
		add(addRankerPanel);

		lblNewLabel = new JLabel("");
		lblNewLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel.setBackground(SystemColor.activeCaptionText);
		lblNewLabel.setIcon(new ImageIcon("img/end/cookierunbg.jpg"));
		lblNewLabel.setBounds(0, 0, 784, 461);
		add(lblNewLabel);

	}

	int getResultScore() {
		return this.resultScore;	
	}

	void getRanker() {
        try (
            FileInputStream fis = new FileInputStream("resource/rankers.dat");
            ObjectInputStream ois = new ObjectInputStream(fis)
        ) {
            for(int i = 0; i < 10; i++) {
                this.rankers.add((Ranker) ois.readObject());
            }

            rankers.sort((r1, r2) -> r2.getScore() - r1.getScore());
            
        } catch (EOFException e) {
            return;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("리더보드 파일이 없거나 제대로 읽을 수 없습니다.");
            e.printStackTrace();
        }
    }

	public LeaderBoardPanel getLeaderBoardPanel() {
		return leaderBoardPanel;
	}
}
