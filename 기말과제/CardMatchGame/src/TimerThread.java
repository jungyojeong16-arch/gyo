import javax.swing.JLabel;

/**
 * [스레드] 1초마다 경과 시간을 늘려 JLabel에 보여주는 타이머 스레드
 * Thread 클래스를 상속받아 run() 메소드를 구현한다.
 */
public class TimerThread extends Thread {
    private JLabel timeLabel;      // 시간을 표시할 레이블
    private int seconds = 0;       // 경과 시간(초)
    private boolean running = true;

    public TimerThread(JLabel timeLabel) {
        this.timeLabel = timeLabel;
    }

    @Override
    public void run() {
        while (running) {
            timeLabel.setText("시간 : " + seconds + "초");
            try {
                Thread.sleep(1000);   // 1초 쉬기
            } catch (InterruptedException e) {
                return;               // interrupt()가 호출되면 스레드 종료
            }
            if (running) seconds++;
        }
    }

    // 타이머 멈추기 (게임 종료 / 새 게임 시)
    public void stopTimer() {
        running = false;
        interrupt();
    }

    public int getSeconds() {
        return seconds;
    }
}
