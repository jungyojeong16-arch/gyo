import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * [제네릭 클래스] 기록을 모아서 순위를 매기는 랭킹 보드
 * - T는 Comparable<T>를 구현한 타입만 올 수 있다. (예: Score)
 * - 내부 저장소로 컬렉션 ArrayList<T>를 사용한다.
 */
public class RankingBoard<T extends Comparable<T>> {
    private ArrayList<T> records = new ArrayList<T>();

    // 기록 추가 후 바로 정렬 (compareTo 기준)
    public void add(T record) {
        records.add(record);
        Collections.sort(records);
    }

    // 상위 n개의 기록만 돌려준다
    public List<T> getTop(int n) {
        int count = Math.min(n, records.size());
        return new ArrayList<T>(records.subList(0, count));
    }

    // 전체 기록 (파일 저장용)
    public List<T> getAll() {
        return records;
    }

    // 몇 등인지 알려준다 (1등부터 시작)
    public int getRank(T record) {
        return records.indexOf(record) + 1;
    }

    public int size() {
        return records.size();
    }
}
