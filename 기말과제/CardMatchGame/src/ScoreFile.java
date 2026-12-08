import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * [입출력] 랭킹 기록을 텍스트 파일(ranking.txt)에 저장하고 불러오는 클래스
 * 한 줄에 기록 하나씩 "이름,시도횟수,시간" 형식으로 저장한다.
 */
public class ScoreFile {
    private String fileName;

    public ScoreFile(String fileName) {
        this.fileName = fileName;
    }

    /*
     * 파일에서 기록을 읽어 랭킹 보드에 추가한다.
     * BufferedReader로 한 줄씩 읽고, 파일이 없으면(처음 실행) 그냥 넘어간다.
     */
    public void load(RankingBoard<Score> board) {
        File file = new File(fileName);
        if (!file.exists()) {
            return; // 처음 실행이라 파일이 없음
        }
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty()) continue;   // 빈 줄은 건너뜀
                board.add(Score.fromFileLine(line));
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("랭킹 파일을 읽는 중 오류 : " + e.getMessage());
        }
    }

    /*
     * 랭킹 보드의 모든 기록을 파일에 다시 쓴다.
     * BufferedWriter로 한 줄씩 쓰고 newLine()으로 줄을 바꾼다.
     */
    public void save(RankingBoard<Score> board) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(fileName))) {
            List<Score> all = board.getAll();
            for (Score s : all) {
                out.write(s.toFileLine());
                out.newLine();
            }
            out.flush();
        } catch (IOException e) {
            System.out.println("랭킹 파일을 저장하는 중 오류 : " + e.getMessage());
        }
    }
}
