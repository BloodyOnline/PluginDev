package org.bloody.bLDWarp.command;

import org.bloody.bLDWarp.BLDWarp;
import org.bloody.bLDWarp.database.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class WarpCommand implements CommandExecutor, TabCompleter {

    private final DatabaseManager db = BLDWarp.getInstance().getDatabase();

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§e사용 가능한 명령어:");
            player.sendMessage("§f/워프 지정 [이름] - 현재 위치를 워프로 저장");
            player.sendMessage("§f/워프 제거 [이름] - 해당 워프 삭제");
            player.sendMessage("§f/워프 이동 [이름] - 해당 워프로 이동");
            player.sendMessage("§f/워프 초기화 - 모든 워프 초기화");
            player.sendMessage("§f/워프 목록 - 등록된 워프 목록 확인");
            return true;
        }

        String sub = args[0];

        try {
            switch (sub) {
                case "지정" -> {
                    if (args.length < 2) {
                        player.sendMessage("§c사용법: /워프 지정 [이름]");
                        return true;
                    }
                    String name = args[1];
                    ResultSet rs = db.getWarp(name);
                    if (rs.next()) {
                        player.sendMessage("§c이미 존재하는 워프입니다.");
                        return true;
                    }
                    Location loc = player.getLocation();
                    db.addWarp(name, loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
                    player.sendMessage("§a워프 '" + name + "' 이(가) 저장되었습니다.");
                }

                case "제거" -> {
                    if (args.length < 2) {
                        player.sendMessage("§c사용법: /워프 제거 [이름]");
                        return true;
                    }
                    String name = args[1];
                    ResultSet rs = db.getWarp(name);
                    if (!rs.next()) {
                        player.sendMessage("§c해당 워프는 존재하지 않습니다.");
                        return true;
                    }
                    db.removeWarp(name);
                    player.sendMessage("§a워프 '" + name + "' 이(가) 제거되었습니다.");
                }

                case "이동" -> {
                    if (args.length < 2) {
                        player.sendMessage("§c사용법: /워프 이동 [이름]");
                        return true;
                    }
                    String name = args[1];
                    ResultSet rs = db.getWarp(name);
                    if (!rs.next()) {
                        player.sendMessage("§c해당 워프는 존재하지 않습니다.");
                        return true;
                    }
                    String worldName = rs.getString("world");
                    World world = Bukkit.getWorld(worldName);
                    if (world == null) {
                        player.sendMessage("§c해당 월드를 찾을 수 없습니다.");
                        return true;
                    }
                    Location loc = new Location(world,
                            rs.getDouble("x"),
                            rs.getDouble("y"),
                            rs.getDouble("z"),
                            rs.getFloat("yaw"),
                            rs.getFloat("pitch"));
                    player.teleport(loc);
                    player.sendMessage("§a워프 '" + name + "' 으로 이동했습니다.");
                }

                case "초기화" -> {
                    db.clearWarps();
                    player.sendMessage("§c모든 워프가 초기화되었습니다.");
                }

                case "목록" -> {
                    ResultSet rs = db.getAllWarps();
                    List<String> warps = new ArrayList<>();
                    while (rs.next()) {
                        warps.add(rs.getString("name"));
                    }
                    if (warps.isEmpty()) {
                        player.sendMessage("§7등록된 워프가 없습니다.");
                    } else {
                        player.sendMessage("§a등록된 워프: §f" + String.join(", ", warps));
                    }
                }

                default -> player.sendMessage("§c잘못된 명령어입니다. /워프 입력으로 도움말 확인하세요.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            player.sendMessage("§c데이터베이스 오류가 발생했습니다.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.add("지정");
            completions.add("제거");
            completions.add("이동");
            completions.add("초기화");
            completions.add("목록");
        }
        return completions;
    }
}
