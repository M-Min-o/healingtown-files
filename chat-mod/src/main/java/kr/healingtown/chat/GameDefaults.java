package kr.healingtown.chat;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * 힐링타운 런처 기본 설정 (1.0.8) - 마인크래프트가 options.txt 를 읽기 전에 (preLaunch) 한 번만 바꿈
 *  - 언어: 한국어 (lang:ko_kr)
 *  - 소리: 전체 음량 · 음악 · 주크박스 · 블록 · 적대적 · 우호적 · 플레이어 · 음성 50% · 날씨 · 환경/분위기는 끔 (0%)
 *  한 번 바꾸면 config/healingtown-defaults-v1.done 을 만들어 다음부터는 안 건드림 (플레이어가 바꾼 값은 그대로)
 *  다시 적용하려면 그 파일을 지우거나, 아래 VERSION 을 올리면 모든 플레이어에게 한 번 더 적용됨
 */
public class GameDefaults implements PreLaunchEntrypoint {

    private static final int VERSION = 1;
    private static final String LANG = "ko_kr";
    private static final String VOLUME = "0.5";
    private static final String[] SOUNDS = {"master", "music", "record", "weather", "block", "hostile", "neutral", "player", "ambient", "voice"};

    @Override
    public void onPreLaunch() {
        try {
            Path dir = FabricLoader.getInstance().getGameDir();
            Path done = dir.resolve("config").resolve("healingtown-defaults-v" + VERSION + ".done");
            if (Files.exists(done)) return;
            Path opt = dir.resolve("options.txt");
            Map<String, String> want = new LinkedHashMap<>();
            want.put("lang", LANG);
            for (String s : SOUNDS) want.put("soundCategory_" + s, s.equals("weather") || s.equals("ambient") ? "0.0" : VOLUME);   // 날씨 · 환경/분위기 소리는 끔
            List<String> lines = Files.exists(opt) ? new ArrayList<>(Files.readAllLines(opt, StandardCharsets.UTF_8)) : new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < lines.size(); i++) {
                String ln = lines.get(i);
                int c = ln.indexOf(':');
                if (c <= 0) continue;
                String k = ln.substring(0, c);
                if (want.containsKey(k)) { lines.set(i, k + ":" + want.get(k)); seen.add(k); }
            }
            for (Map.Entry<String, String> e : want.entrySet()) if (!seen.contains(e.getKey())) lines.add(e.getKey() + ":" + e.getValue());
            Files.write(opt, lines, StandardCharsets.UTF_8);
            Files.createDirectories(done.getParent());
            Files.writeString(done, "언어 " + LANG + " · 소리 " + VOLUME + " (날씨 · 환경/분위기 0) 을 적용했습니다. 이 파일을 지우면 다음 실행 때 다시 적용합니다.\n", StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ex) {
            System.err.println("[htchat] 기본 설정 (한국어 · 음량 50%) 적용 실패: " + ex);
        }
    }
}
