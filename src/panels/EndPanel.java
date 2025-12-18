package panels;

import java.awt.Color;
import java.awt.Font;
import java.awt.SystemColor;
import java.awt.event.MouseListener;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import lombok.Getter;
import main.Main;
import util.RankerRepository;

@Getter
public class EndPanel extends JPanel {
	
	private ImageIcon homeBtn = new ImageIcon("img/end/homeButton.png");
	private JButton btnNewButton;
	private JLabel scoreTitleLabel;
	private JLabel scoreLable;
	private JLabel bgLabel;
	private LeaderBoardPanel leaderBoardPanel;
	private JPanel addRankerPanel;
	private int resultScore;
	private RankerRepository rankerRepository;
	private boolean isMultiPlay = false;
	private Main main;
	
	public void setResultScore(int resultScore, boolean isMultiPlay) {
		this.resultScore = resultScore;
		this.isMultiPlay = isMultiPlay;
		this.rankerRepository.clearRankers();
		rankerRepository.initClientRankers(isMultiPlay);
		System.out.println("rankerRepository: " + rankerRepository.getRankers().toString());
		leaderBoardPanel.updateRankPanel();
		scoreLable.setText(resultScore+"");
	}

	public EndPanel(Object o) {
		this.main = (Main) o;
		
		rankerRepository = new RankerRepository();

		//???
		btnNewButton = new JButton(homeBtn);
		btnNewButton.setName("endAccept");
		btnNewButton.addMouseListener((MouseListener) o);
		btnNewButton.setBounds(550, 370, 199, 81);
		btnNewButton.setBorderPainted(false);
		btnNewButton.setFocusPainted(false);
		btnNewButton.setContentAreaFilled(false);
		add(btnNewButton);
		
		scoreTitleLabel = new JLabel("SCORE");	
		scoreTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
		scoreTitleLabel.setFont(new Font("Gill Sans Ultra Bold", Font.PLAIN, 37));
		scoreTitleLabel.setBounds(451, 0, 205, 55);
		add(scoreTitleLabel);
		
		scoreLable = new JLabel("0");
		scoreLable.setHorizontalAlignment(SwingConstants.CENTER);
		scoreLable.setFont(new Font("Harlow Solid Italic", Font.PLAIN, 49));
		scoreLable.setBounds(313, 52, 459, 87);
		add(scoreLable);
		
		leaderBoardPanel = new LeaderBoardPanel(rankerRepository);
		leaderBoardPanel.setBounds(10, 50, 392, 350);
		leaderBoardPanel.setBackground(new Color(153, 204, 255, 150));
		add(leaderBoardPanel);
		
		addRankerPanel = new AddRankerPanel(this);
		addRankerPanel.setBounds(550, 230, 200, 200);
		addRankerPanel.setOpaque(false);
		add(addRankerPanel);

		bgLabel = new JLabel("");
		bgLabel.setHorizontalAlignment(SwingConstants.RIGHT);
		bgLabel.setBackground(SystemColor.activeCaptionText);
		bgLabel.setIcon(new ImageIcon("img/end/cookierunbg.jpg"));
		bgLabel.setBounds(0, 0, 784, 461);
		add(bgLabel);

	}

	int getResultScore() {
		return this.resultScore;	
	}

	public LeaderBoardPanel getLeaderBoardPanel() {
		return leaderBoardPanel;
	}

	public ObjectOutputStream getSockOut() {
		return main.getOut();
	}

	public ObjectInputStream getSockIn() {
		return main.getIn();
	}
}
