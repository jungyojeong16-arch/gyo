import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * 카드 짝 맞추기 게임 - 메인 화면
 *
 * [화면 구성 : BorderLayout]
 *   NORTH  : 제목 + 시간 / 시도 횟수 / 맞춘 쌍 (JLabel)
 *   CENTER : 4 x 4 카드 버튼 (GridLayout)
 *   SOUTH  : 새 게임, 랭킹 보기 버튼 (FlowLayout)
 */
public class CardGameFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int PAIR_COUNT = 8;                  // 카드 쌍의 수 (총 16장)
    private static final Color TABLE = new Color(34, 94, 64);  // 배경색 (카드 테이블 초록색)
    private static final Color CARD_BG = Color.WHITE;
    private static final Color HOVER_BG = new Color(255, 236, 150);

    // 이미지 (프로젝트 폴더의 images 폴더에서 읽음)
    private ImageIcon backIcon = new ImageIcon("images/back.png");
    private ImageIcon[] frontIcons = new ImageIcon[PAIR_COUNT + 1];

    // 컬렉션 : 16장의 카드를 담는 리스트
    private ArrayList<Card> cards = new ArrayList<Card>();

    // 제네릭 클래스 + 파일 입출력 : 랭킹 기록
    private RankingBoard<Score> ranking = new RankingBoard<Score>();
    private ScoreFile scoreFile = new ScoreFile("ranking.txt");

    private JPanel cardPanel = new JPanel(new GridLayout(4, 4, 8, 8));
    private JLabel timeLabel = new JLabel("시간 : 0초");
    private JLabel triesLabel = new JLabel("시도 : 0회");
    private JLabel pairLabel = new JLabel("맞춘 쌍 : 0 / " + PAIR_COUNT);

    private Card firstCard = null;   // 첫 번째로 뒤집은 카드
    private boolean locked = false;  // 틀린 카드가 다시 뒤집히는 동안 클릭 막기
    private int tries = 0;           // 시도 횟수
    private int matchedPairs = 0;    // 맞춘 쌍의 수
    private TimerThread timer;       // 경과 시간 스레드

    // 키보드 단축키 : F2 = 새 게임, R = 랭킹 보기
    private KeyAdapter shortcutKey = new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_F2) {
                startNewGame();
            } else if (e.getKeyChar() == 'r' || e.getKeyChar() == 'R') {
                showRanking(-1);
            }
        }
    };

    public CardGameFrame() {
        setTitle("카드 짝 맞추기 게임");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 앞면 이미지 8장 불러오기 (card1.png ~ card8.png)
        for (int i = 1; i <= PAIR_COUNT; i++) {
            frontIcons[i] = new ImageIcon("images/card" + i + ".png");
        }

        Container c = getContentPane();
        c.setLayout(new BorderLayout(10, 10));
        c.setBackground(TABLE);
        c.add(makeTopPanel(), BorderLayout.NORTH);
        cardPanel.setBackground(TABLE);
        c.add(cardPanel, BorderLayout.CENTER);
        c.add(makeBottomPanel(), BorderLayout.SOUTH);

        scoreFile.load(ranking);   // 저장된 랭킹 불러오기
        startNewGame();

        setSize(470, 610);
        setLocationRelativeTo(null);   // 화면 가운데에 표시
        setResizable(false);
        setVisible(true);
    }

    // 위쪽 패널 : 제목과 상태 정보
    private JPanel makeTopPanel() {
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.setBackground(TABLE);

        JLabel title = new JLabel("카드 짝 맞추기", JLabel.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        top.add(title);

        JPanel info = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 5));
        info.setBackground(TABLE);
        JLabel[] labels = { timeLabel, triesLabel, pairLabel };
        for (JLabel label : labels) {
            label.setFont(new Font("맑은 고딕", Font.BOLD, 15));
            label.setForeground(new Color(255, 236, 150));
            info.add(label);
        }
        top.add(info);
        return top;
    }

    // 아래쪽 패널 : 새 게임 / 랭킹 보기 버튼
    private JPanel makeBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        bottom.setBackground(TABLE);

        JButton newGameBtn = new JButton("새 게임 (F2)");
        JButton rankingBtn = new JButton("랭킹 보기 (R)");
        newGameBtn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        rankingBtn.setFont(new Font("맑은 고딕", Font.BOLD, 14));

        // 익명 클래스로 Action 이벤트 리스너 작성
        newGameBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startNewGame();
            }
        });
        rankingBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showRanking(-1);
            }
        });
        newGameBtn.addKeyListener(shortcutKey);
        rankingBtn.addKeyListener(shortcutKey);

        bottom.add(newGameBtn);
        bottom.add(rankingBtn);
        return bottom;
    }

    /*
     * 새 게임 시작
     * 1) 카드 16장(그림 8종 x 2장)을 만들어 리스트에 넣고
     * 2) Collections.shuffle()로 섞은 뒤
     * 3) 카드마다 버튼을 만들어 GridLayout 패널에 붙인다.
     */
    private void startNewGame() {
        if (timer != null) timer.stopTimer();   // 이전 게임 타이머 정지

        cards.clear();
        for (int i = 1; i <= PAIR_COUNT; i++) {
            cards.add(new Card(i, frontIcons[i], backIcon));
            cards.add(new Card(i, frontIcons[i], backIcon));
        }
        Collections.shuffle(cards);   // 카드 순서를 무작위로 섞기

        cardPanel.removeAll();
        for (Card card : cards) {
            JButton btn = new JButton(backIcon);
            btn.setBackground(CARD_BG);
            btn.setFocusPainted(false);
            card.setButton(btn);
            btn.addActionListener(new CardClickListener(card));  // 클릭 이벤트
            btn.addMouseListener(new HoverListener());           // 마우스 올림 효과
            btn.addKeyListener(shortcutKey);                     // 단축키
            cardPanel.add(btn);
        }
        cardPanel.revalidate();
        cardPanel.repaint();

        // 상태 초기화
        firstCard = null;
        locked = false;
        tries = 0;
        matchedPairs = 0;
        triesLabel.setText("시도 : 0회");
        pairLabel.setText("맞춘 쌍 : 0 / " + PAIR_COUNT);

        timer = new TimerThread(timeLabel);
        timer.start();   // 타이머 스레드 시작
    }

    /*
     * [내부 클래스] 카드 버튼을 클릭했을 때의 처리
     * - 첫 번째 카드 : 앞면으로 뒤집고 기억해 둔다.
     * - 두 번째 카드 : 첫 번째 카드와 그림을 비교한다.
     *     같으면 → 짝 성공 (그대로 앞면 유지)
     *     다르면 → 스레드로 0.7초 보여준 뒤 두 장 모두 다시 뒷면으로
     */
    class CardClickListener implements ActionListener {
        private Card card;

        CardClickListener(Card card) {
            this.card = card;
        }

        public void actionPerformed(ActionEvent e) {
            // 잠금 상태이거나, 이미 열려 있거나 맞춘 카드는 무시
            if (locked || card.isOpened() || card.isMatched()) return;

            card.open();

            if (firstCard == null) {           // 첫 번째 카드
                firstCard = card;
                return;
            }

            // 두 번째 카드 → 시도 횟수 증가
            tries++;
            triesLabel.setText("시도 : " + tries + "회");

            if (firstCard.isPairOf(card)) {    // 짝 성공
                firstCard.setMatched(true);
                card.setMatched(true);
                firstCard = null;
                matchedPairs++;
                pairLabel.setText("맞춘 쌍 : " + matchedPairs + " / " + PAIR_COUNT);
                if (matchedPairs == PAIR_COUNT) {
                    finishGame();
                }
            } else {                           // 짝 실패
                flipBackLater(firstCard, card);
                firstCard = null;
            }
        }
    }

    // 틀린 두 카드를 0.7초 뒤에 다시 뒤집는다 (화면이 멈추지 않도록 별도 스레드 사용)
    private void flipBackLater(final Card a, final Card b) {
        locked = true;
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    Thread.sleep(700);
                } catch (InterruptedException e) {
                    return;
                }
                a.close();
                b.close();
                locked = false;
            }
        });
        t.start();
    }

    // [어댑터 클래스] 마우스를 카드 위에 올리면 배경색을 바꾼다
    class HoverListener extends MouseAdapter {
        @Override
        public void mouseEntered(MouseEvent e) {
            JButton btn = (JButton) e.getSource();
            btn.setBackground(HOVER_BG);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            JButton btn = (JButton) e.getSource();
            btn.setBackground(CARD_BG);
        }
    }

    /*
     * 게임 종료 처리
     * 타이머를 멈추고, JOptionPane으로 이름을 입력받아
     * 랭킹에 추가한 뒤 파일에 저장하고 순위를 보여준다.
     */
    private void finishGame() {
        timer.stopTimer();
        int seconds = timer.getSeconds();

        String name = JOptionPane.showInputDialog(this,
                "축하합니다! 모든 카드를 맞췄습니다.\n"
                + "시도 " + tries + "회, " + seconds + "초 걸렸습니다.\n\n"
                + "랭킹에 등록할 이름을 입력하세요.",
                "게임 클리어", JOptionPane.INFORMATION_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            name = "익명";
        }
        name = name.trim().replace(",", " ");   // 파일 구분자(,)가 이름에 들어가지 않도록

        Score score = new Score(name, tries, seconds);
        ranking.add(score);           // 랭킹에 추가 (자동 정렬)
        scoreFile.save(ranking);      // 파일에 저장
        showRanking(ranking.getRank(score));
    }

    /*
     * 랭킹 TOP 10을 JTextArea에 써서 JOptionPane으로 보여준다.
     * myRank가 1 이상이면 방금 플레이한 기록의 순위도 함께 알려준다.
     */
    private void showRanking(int myRank) {
        JTextArea area = new JTextArea(12, 24);
        area.setEditable(false);
        area.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        area.setTabSize(6);   // 탭(\t)으로 열을 맞춘다

        List<Score> top = ranking.getTop(10);
        if (top.isEmpty()) {
            area.setText("아직 기록이 없습니다.\n게임을 클리어하면 기록이 저장됩니다.");
        } else {
            area.append("순위\t이름\t시도\t시간\n");
            area.append("------------------------------------------\n");
            for (int i = 0; i < top.size(); i++) {
                Score s = top.get(i);
                area.append((i + 1) + "위\t" + s.getName() + "\t"
                        + s.getTries() + "회\t" + s.getSeconds() + "초\n");
            }
            if (myRank > 0) {
                area.append("\n▶ 이번 기록은 " + ranking.size() + "명 중 "
                        + myRank + "위입니다!");
            }
        }
        JOptionPane.showMessageDialog(this, area, "랭킹 TOP 10", JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) {
        new CardGameFrame();
    }
}
