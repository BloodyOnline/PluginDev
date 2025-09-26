package org.bloody.bLDWarp;

import org.bloody.bLDWarp.command.WarpCommand;
import org.bloody.bLDWarp.database.DatabaseManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class BLDWarp extends JavaPlugin {

    private static BLDWarp instance;
    private DatabaseManager database;

    public static BLDWarp getInstance() {
        return instance;
    }

    public DatabaseManager getDatabase() {
        return database;
    }

    @Override
    public void onEnable() {
        instance = this;

        // 플러그인 데이터 폴더 생성
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        // 데이터베이스 초기화
        database = new DatabaseManager();
        database.init();

        // 명령어 등록
        getCommand("워프").setExecutor(new WarpCommand());

        getLogger().info("[BLD] 워프 플러그인이 활성화되었습니다!");
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.close();
        }
        getLogger().info("[BLD] 워프 플러그인이 비활성화되었습니다!");
    }
}
