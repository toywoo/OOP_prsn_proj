package panels;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class MultiStartPanel extends JPanel {

    private JLabel connMsgLabel;
    private JTextField addrField;
    private JButton checkConnBtn;
    private JButton multiStartBtn;
    private ImageIcon multiStartImg = new ImageIcon("img/select/MultiGameStartBtn.png");
    private ImageIcon checkConnImg = new ImageIcon("img/select/CheckConnBtn.png");

    public MultiStartPanel(MouseListener o) {
        setLayout(null);
        setOpaque(false);
        
        connMsgLabel = new JLabel("");
        connMsgLabel.setBounds(0, 0, 300, 30);
        connMsgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        connMsgLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        connMsgLabel.setForeground(Color.WHITE);
        connMsgLabel.setVisible(true);
        
        // 초기 텍스트 설정
        connMsgLabel.setText("Please enter the opponent's ip:port");
        add(connMsgLabel);
        
        // 텍스트 필드 설정
        addrField = new JTextField();
        addrField.setBounds(0, 35, 180, 30); // 라벨 아래에 위치
		add(addrField);

        checkConnBtn = new JButton(checkConnImg);
		checkConnBtn.setName("checkConnBtn");
		checkConnBtn.addMouseListener(o);
		checkConnBtn.setBounds(200, 35, 100, 30);
		add(checkConnBtn);
		checkConnBtn.setBorderPainted(false);
		checkConnBtn.setContentAreaFilled(false);
		checkConnBtn.setFocusPainted(false);
        
       // 멀티플레이 버튼
		multiStartBtn = new JButton(multiStartImg);
		multiStartBtn.setName("multiStartBtn");
		multiStartBtn.addMouseListener(o);
		multiStartBtn.setBounds(0, 70, 291, 81);
		add(multiStartBtn);
		multiStartBtn.setBorderPainted(false);
		multiStartBtn.setContentAreaFilled(false);
		multiStartBtn.setFocusPainted(false);
        
    }

}
