package me.astrax.race;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Cập nhật file cấu hình khi plugin được nâng cấp.
 * Mỗi file mặc định trong jar có khóa {@code config-version}. Nếu file trên server có version thấp hơn (hoặc không có):
 *  - config.yml / messages.yml: bổ sung các khóa còn thiếu, GIỮ NGUYÊN giá trị server đã chỉnh;
 *  - races.yml: sao lưu rồi ghi đè bằng bản mới (hoặc giữ nguyên nếu config-update.races = keep).
 * Mọi thay đổi đều được sao lưu vào thư mục backups/ trước.
 */
public final class ConfigUpdater {

    public static final String VERSION_KEY = "config-version";
    private static final String[] FILES = {"config.yml", "races.yml", "messages.yml"};

    /** action: up-to-date | outdated (chỉ kiểm tra) | merged | replaced | kept | failed */
    public record Report(String file, int from, int to, String action, int added, String backup) {
        public boolean changed() {
            return action.equals("merged") || action.equals("replaced");
        }
    }

    private final AstraXRace plugin;

    public ConfigUpdater(AstraXRace plugin) {
        this.plugin = plugin;
    }

    /** Chỉ kiểm tra, không sửa file nào. */
    public List<Report> check() {
        return run(false);
    }

    /** Cập nhật các file cũ (có sao lưu). */
    public List<Report> apply() {
        return run(true);
    }

    private List<Report> run(boolean apply) {
        List<Report> out = new ArrayList<>();
        for (String name : FILES) {
            File f = new File(plugin.getDataFolder(), name);
            YamlConfiguration bundled = bundled(name);
            if (bundled == null || !f.exists()) continue;
            int to = bundled.getInt(VERSION_KEY, 1);
            YamlConfiguration disk = YamlConfiguration.loadConfiguration(f);
            int from = disk.getInt(VERSION_KEY, 0);
            if (from >= to) {
                out.add(new Report(name, from, to, "up-to-date", 0, null));
                continue;
            }
            out.add(update(name, f, disk, bundled, from, to, apply));
        }
        return out;
    }

    private Report update(String name, File f, YamlConfiguration disk, YamlConfiguration bundled,
                          int from, int to, boolean apply) {
        boolean isRaces = name.equals("races.yml");
        if (isRaces && !"replace".equalsIgnoreCase(plugin.getConfig().getString("config-update.races", "replace"))) {
            return new Report(name, from, to, "kept", 0, null);
        }
        if (!apply) return new Report(name, from, to, "outdated", 0, null);

        String backup = backup(f, from);
        if (backup == null) return new Report(name, from, to, "failed", 0, null);
        try {
            if (isRaces) {
                plugin.saveResource(name, true);
                return new Report(name, from, to, "replaced", 0, backup);
            }
            int added = merge(disk, bundled);
            disk.set(VERSION_KEY, to);
            disk.save(f);
            return new Report(name, from, to, "merged", added, backup);
        } catch (IOException | RuntimeException ex) {
            plugin.getLogger().warning("Không cập nhật được " + name + ": " + ex.getMessage());
            return new Report(name, from, to, "failed", 0, backup);
        }
    }

    /** Thêm các khóa còn thiếu từ bản mặc định; không ghi đè giá trị có sẵn. */
    private int merge(YamlConfiguration disk, YamlConfiguration bundled) {
        List<String> keep = plugin.getConfig().getStringList("config-update.keep-sections");
        int added = 0;
        for (String key : bundled.getKeys(true)) {
            if (bundled.isConfigurationSection(key)) continue;
            if (disk.contains(key, true)) continue;
            if (underAny(key, keep)) continue;
            disk.set(key, bundled.get(key));
            added++;
        }
        return added;
    }

    private static boolean underAny(String key, List<String> sections) {
        for (String s : sections) {
            if (key.equals(s) || key.startsWith(s + ".")) return true;
        }
        return false;
    }

    private String backup(File f, int from) {
        try {
            File dir = new File(plugin.getDataFolder(), "backups");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            String base = f.getName().replace(".yml", "");
            File dest = new File(dir, base + "-v" + from + "-" + stamp + ".yml");
            Files.copy(f.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return "backups/" + dest.getName();
        } catch (IOException e) {
            plugin.getLogger().warning("Không sao lưu được " + f.getName() + ": " + e.getMessage());
            return null;
        }
    }

    private YamlConfiguration bundled(String name) {
        try (InputStream in = plugin.getResource(name)) {
            if (in == null) return null;
            return YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return null;
        }
    }
}
