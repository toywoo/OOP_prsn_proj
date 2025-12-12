package panels;

import java.awt.Color;
import java.awt.event.MouseListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MatchLoadPanel extends JPanel {

	public MatchLoadPanel(Object o) {
		
		// 버튼
		JButton cancelConnBtn = new JButton("cancelConnBtn");
		cancelConnBtn.setName("cancelConnBtn");
		cancelConnBtn.addMouseListener((MouseListener) o);
		cancelConnBtn.setIcon(new ImageIcon("img/matchload/CancelConnBtn.png"));
		cancelConnBtn.setBounds(280, 150, 300, 100);
		cancelConnBtn.setContentAreaFilled(false);
		cancelConnBtn.setBorderPainted(false);
		cancelConnBtn.setFocusPainted(false);
		add(cancelConnBtn);

		// 배경
		JLabel selectBg = new JLabel("");
		selectBg.setForeground(Color.ORANGE);
		selectBg.setHorizontalAlignment(SwingConstants.CENTER);
		selectBg.setIcon(new ImageIcon("img/matchload/MatchLoadBg.png"));
		selectBg.setBounds(0, 0, 784, 461);
		add(selectBg);
	}
}
