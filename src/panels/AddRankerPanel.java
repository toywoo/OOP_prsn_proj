package panels;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import ingame.Ranker;
import util.RankerFilePath;

public class AddRankerPanel extends JPanel {
    
    
    ImageIcon addBtnImg = new ImageIcon("img/end/addButton.png");
    private JTextField nameField;
    private JButton addBtn;
    private JLabel warnCharLabel;
    private EndPanel endPanel;
    
    
    public AddRankerPanel(EndPanel endPanel) {
        setLayout(null);
        this.endPanel = endPanel;
        
        // 경고 라벨 설정
        warnCharLabel = new JLabel("");
        warnCharLabel.setBounds(20, 0, 170, 30);
        warnCharLabel.setHorizontalAlignment(SwingConstants.CENTER);
        warnCharLabel.setFont(new Font("Harlow Solid Italic", Font.PLAIN, 14));
        warnCharLabel.setOpaque(true);
        warnCharLabel.setBackground(Color.WHITE);
        warnCharLabel.setVisible(true);
        
        // 초기 텍스트 설정
        warnCharLabel.setText("등록할 별명을 입력해주세요.");
        warnCharLabel.setForeground(Color.BLACK);
        add(warnCharLabel);
        
        // 텍스트 필드 설정
        nameField = new JTextField();
        nameField.setBounds(20, 40, 170, 40); // 라벨 아래에 위치
		nameField.setFont(new Font("Harlow Solid Italic", Font.PLAIN, 18));
        nameField.setOpaque(false);
		add(nameField);
        
        addBtn = new JButton(addBtnImg);
        addBtn.setName("addRanker");
        addBtn.addMouseListener(new addBtnMouseListener());
		addBtn.setBounds(0, 80, 199, 81); // 상위 패널 기준 (550, 310) -> 내부 기준 (0, 80)
		addBtn.setBorderPainted(false);
		addBtn.setFocusPainted(false);
		addBtn.setContentAreaFilled(false);
        addBtn.setOpaque(false);
		add(addBtn);
        
    }

    private final class addBtnMouseListener implements MouseListener {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (nameField.getText().length() > 10) {
                warnCharLabel.setText("10자 이내로 입력해주세요.");
                warnCharLabel.setForeground(Color.RED);
            } else {
                warnCharLabel.setText("등록할 별명을 입력해주세요.");
                warnCharLabel.setForeground(Color.BLACK);
                System.out.println("등록 과정 시작");
                if (endPanel.isMultiPlay()) {
                    endPanel.getRankerRepository().postRankerToServer(new Ranker(nameField.getText(), endPanel.getResultScore()));
                    endPanel.getLeaderBoardPanel().updateRankPanel();
                }
                else {
                    Ranker newRanker = new Ranker(nameField.getText(), endPanel.getResultScore());
                    System.out.println("newRanker.getName() : " +newRanker.getName() + " newRanker.getScore() : " +newRanker.getScore());
                    endPanel.getRankerRepository().addRanker(newRanker);
                    endPanel.getLeaderBoardPanel().updateRankPanel();
                    endPanel.getRankerRepository().saveFileRankers(RankerFilePath.CLIENT_RANKER_PATH);
                }
                System.out.println("등록 과정 완료");
                warnCharLabel.setText("등록이 완료되었습니다.");
                warnCharLabel.setForeground(new Color(39, 174, 96));
            }
        }
    
        @Override
        public void mousePressed(MouseEvent e) {
        }
    
        @Override
        public void mouseReleased(MouseEvent e) {
        }
    
        @Override
        public void mouseEntered(MouseEvent e) {
        }
    
        @Override
        public void mouseExited(MouseEvent e) {
        }
    }
}
