package panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import ingame.Ranker;
import util.RankerRepository;

public class LeaderBoardPanel extends JPanel {
    
    private ImageIcon leaderBoardIc;
    private JLabel leaderBoardLable;
    private RankerRepository rankerRepository;
    private JPanel rankPanel;
    
    public LeaderBoardPanel(RankerRepository rankerRepository) {
        this.rankerRepository = rankerRepository;

        leaderBoardIc = new ImageIcon("img/leaderboard/trophy.png");

        setLayout(new BorderLayout());
        
        leaderBoardLable = new JLabel("LeaderBoard");	
		leaderBoardLable.setHorizontalAlignment(SwingConstants.CENTER);
		leaderBoardLable.setIcon(leaderBoardIc);
		add(leaderBoardLable, BorderLayout.NORTH);

        rankPanel = new JPanel(new GridLayout(10, 1));
        rankPanel.setOpaque(true);
        rankPanel.setBackground(new Color(153, 204, 255, 150));
        updateRankPanel();
        add(rankPanel, BorderLayout.CENTER);
    }
    
    public void updateRankPanel() {

        rankPanel.removeAll();
        for (Ranker ranker : rankerRepository.getRankers()) {
            JLabel rankerLabel = new JLabel();
            if (ranker != null) {
                rankerLabel.setText(ranker.getName() + " " + ranker.getScore());
            }
            rankerLabel.setFont(new Font("Harlow Solid Italic", Font.PLAIN, 18));
            rankerLabel.setForeground(Color.BLACK);
            rankerLabel.setBackground(new Color(153, 204, 255, 150));
            rankerLabel.setHorizontalAlignment(SwingConstants.CENTER);
            rankPanel.add(rankerLabel);
        }
        rankPanel.revalidate();
        rankPanel.repaint();
    }
    
}
