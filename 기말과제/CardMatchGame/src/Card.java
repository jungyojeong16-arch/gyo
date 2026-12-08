import javax.swing.ImageIcon;
import javax.swing.JButton;

/**
 * 카드 한 장의 정보를 담는 클래스
 * - 그림 번호(1~8)가 같은 카드 두 장이 한 쌍이 된다.
 * - 화면에 보이는 JButton과 앞면/뒷면 이미지를 함께 가지고 있다.
 */
public class Card {
    private int imageNo;        // 그림 번호 (같은 번호끼리 짝)
    private boolean opened;     // 현재 앞면이 보이는지
    private boolean matched;    // 이미 짝을 맞췄는지
    private JButton button;     // 화면에 표시되는 버튼
    private ImageIcon front;    // 앞면 이미지
    private ImageIcon back;     // 뒷면 이미지

    public Card(int imageNo, ImageIcon front, ImageIcon back) {
        this.imageNo = imageNo;
        this.front = front;
        this.back = back;
    }

    // 카드를 앞면으로 뒤집는다 (setIcon으로 버튼의 이미지를 바꿈)
    public void open() {
        opened = true;
        button.setIcon(front);
    }

    // 카드를 다시 뒷면으로 뒤집는다
    public void close() {
        opened = false;
        button.setIcon(back);
    }

    // 두 카드가 같은 그림인지 비교
    public boolean isPairOf(Card other) {
        return this.imageNo == other.imageNo;
    }

    public boolean isOpened() { return opened; }
    public boolean isMatched() { return matched; }
    public void setMatched(boolean matched) { this.matched = matched; }
    public JButton getButton() { return button; }
    public void setButton(JButton button) { this.button = button; }
}
