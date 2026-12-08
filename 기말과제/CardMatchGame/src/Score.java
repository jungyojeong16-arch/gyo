/**
 * 게임 한 판의 기록(이름, 시도 횟수, 걸린 시간)
 * Comparable<Score>를 구현하여 랭킹 순서대로 정렬할 수 있게 한다.
 */
public class Score implements Comparable<Score> {
    private String name;   // 플레이어 이름
    private int tries;     // 시도 횟수 (카드 두 장을 뒤집은 횟수)
    private int seconds;   // 걸린 시간(초)

    public Score(String name, int tries, int seconds) {
        this.name = name;
        this.tries = tries;
        this.seconds = seconds;
    }

    /*
     * 정렬 기준 : 시도 횟수가 적은 사람이 먼저,
     *            시도 횟수가 같으면 시간이 짧은 사람이 먼저
     */
    @Override
    public int compareTo(Score other) {
        if (this.tries != other.tries) {
            return this.tries - other.tries;
        }
        return this.seconds - other.seconds;
    }

    // 파일에 저장할 때 사용하는 형식 : 이름,시도횟수,시간
    public String toFileLine() {
        return name + "," + tries + "," + seconds;
    }

    // 파일에서 읽은 한 줄을 Score 객체로 바꾼다
    public static Score fromFileLine(String line) {
        String[] parts = line.split(",");
        return new Score(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    public String getName() { return name; }
    public int getTries() { return tries; }
    public int getSeconds() { return seconds; }
}
