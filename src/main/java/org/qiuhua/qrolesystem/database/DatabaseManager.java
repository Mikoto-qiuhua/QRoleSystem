package org.qiuhua.qrolesystem.database;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.lang.reflect.Type;
import java.sql.*;
import java.util.*;


public class DatabaseManager {
    private static HikariDataSource dataSource;
    private static final Gson gson = new Gson();
    private static final Type stringListType = new TypeToken<List<String>>(){}.getType();
    public static void load(){
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setPoolName("RoleSystem");
        String databaseType = PluginConfig.dataConfig.getDatabaseType();
        String dataBaseName = PluginConfig.dataConfig.getDataBaseName();
        String username = PluginConfig.dataConfig.getUsername();
        String password = PluginConfig.dataConfig.getPassword();
        int port = PluginConfig.dataConfig.getPort();
        String ip = PluginConfig.dataConfig.getIp();
        if(databaseType.equalsIgnoreCase("mysql")){
            // MySQL配置
            hikariConfig.setJdbcUrl("jdbc:mysql://" + ip + ":" + port + "/" + dataBaseName);
            hikariConfig.setUsername(username);
            hikariConfig.setPassword(password);
            // MySQL优化配置
            hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
            hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
            hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            hikariConfig.addDataSourceProperty("useServerPrepStmts", "true");
            hikariConfig.addDataSourceProperty("useLocalSessionState", "true");
            hikariConfig.addDataSourceProperty("rewriteBatchedStatements", "true");
            hikariConfig.addDataSourceProperty("cacheResultSetMetadata", "true");
            hikariConfig.addDataSourceProperty("cacheServerConfiguration", "true");
            hikariConfig.addDataSourceProperty("elideSetAutoCommits", "true");
            hikariConfig.addDataSourceProperty("maintainTimeStats", "false");
        }else {
            // SQLite配置
            hikariConfig.setJdbcUrl("jdbc:sqlite:" + Main.plugin.getDataFolder().getAbsolutePath() + "/database.db");
            hikariConfig.setDriverClassName("org.sqlite.JDBC");
            hikariConfig.setConnectionTestQuery("SELECT 1");

        }
        // 通用配置
        hikariConfig.setConnectionTimeout(30000);
        hikariConfig.setIdleTimeout(600000);
        hikariConfig.setMaxLifetime(1800000);
        hikariConfig.setMinimumIdle(10);
        hikariConfig.setMaximumPoolSize(10);
        dataSource = new HikariDataSource(hikariConfig);
    }

    /**
     * 创建数据表
     */
    public static void createTables(){
        String sql;
        String activeRolesSql;
        String databaseType = PluginConfig.dataConfig.getDatabaseType();

        if(databaseType.equalsIgnoreCase("mysql")) {
            sql = "CREATE TABLE IF NOT EXISTS player_roles (" +
                    "uuid VARCHAR(36) NOT NULL, " +
                    "role_id VARCHAR(64) NOT NULL, " +
                    "data TEXT NOT NULL, " +
                    "PRIMARY KEY (uuid, role_id), " + // 明确指定复合主键
                    "INDEX idx_uuid (uuid)" + // 添加uuid索引
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

            activeRolesSql = "CREATE TABLE IF NOT EXISTS player_active_roles (" +
                    "uuid VARCHAR(36) PRIMARY KEY, " +
                    "active_roles TEXT" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        } else {
            sql = "CREATE TABLE IF NOT EXISTS player_roles (" +
                    "uuid TEXT NOT NULL, " +
                    "role_id TEXT NOT NULL, " +
                    "data TEXT NOT NULL, " +
                    "PRIMARY KEY (uuid, role_id))";

            activeRolesSql = "CREATE TABLE IF NOT EXISTS player_active_roles (" +
                    "uuid TEXT PRIMARY KEY, " +
                    "active_roles TEXT)";
        }

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            stmt.execute(activeRolesSql);
        } catch (SQLException e) {
            Main.logError("数据库表创建失败: " + e.getMessage());
        }
    }


    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }


    /**
     * 保存角色数据到数据库
     * @param uuid
     * @param roleId
     * @param data
     */
    public static void savePlayerRoleData(UUID uuid, String roleId, RoleDataCache data) {
        String sql;
        String databaseType = PluginConfig.dataConfig.getDatabaseType();

        if(databaseType.equalsIgnoreCase("mysql")) {
            sql = "INSERT INTO player_roles (uuid, role_id, data) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE data = VALUES(data)";
        } else {
            sql = "INSERT OR REPLACE INTO player_roles (uuid, role_id, data) VALUES (?, ?, ?)";
        }

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, roleId);
            stmt.setString(3, gson.toJson(data));
            stmt.executeUpdate();
        } catch (SQLException e) {
            Main.logError("保存角色数据失败: " + e.getMessage());
        }
    }

    /**
     * 批量保存玩家所有角色数据
     * @param uuid 玩家UUID
     * @param roleDataMap 角色数据Map，key为角色名称，value为角色数据
     */
    public static void saveAllPlayerRoles(UUID uuid, Map<String, RoleDataCache> roleDataMap) {
        String sql;
        String databaseType = PluginConfig.dataConfig.getDatabaseType();

        if(databaseType.equalsIgnoreCase("mysql")) {
            sql = "INSERT INTO player_roles (uuid, role_id, data) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE data = VALUES(data)";
        } else {
            sql = "INSERT OR REPLACE INTO player_roles (uuid, role_id, data) VALUES (?, ?, ?)";
        }

        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false); // 明确关闭自动提交

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (Map.Entry<String, RoleDataCache> entry : roleDataMap.entrySet()) {
                    stmt.setString(1, uuid.toString());
                    stmt.setString(2, entry.getKey());
                    stmt.setString(3, gson.toJson(entry.getValue()));
                    stmt.addBatch();
                }
                stmt.executeBatch();
                conn.commit(); // 明确提交事务
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            Main.logError("批量保存角色数据失败: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // 恢复自动提交
                    conn.close();
                } catch (SQLException e) {
                    Main.logError("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }


    /**
     * 保存玩家正在使用的角色列表
     * @param uuid
     * @param activeRoles
     */
    public static void savePlayerActiveRoles(UUID uuid, List<String> activeRoles) {
        String sql;
        String databaseType = PluginConfig.dataConfig.getDatabaseType();

        if(databaseType.equalsIgnoreCase("mysql")) {
            sql = "INSERT INTO player_active_roles (uuid, active_roles) VALUES (?, ?) " +
                    "ON DUPLICATE KEY UPDATE active_roles = VALUES(active_roles)";
        } else {
            sql = "INSERT OR REPLACE INTO player_active_roles (uuid, active_roles) VALUES (?, ?)";
        }

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, gson.toJson(activeRoles));
            stmt.executeUpdate();
        } catch (SQLException e) {
            Main.logError("保存玩家使用角色列表失败: " + e.getMessage());
        }
    }

    /**
     * 加载玩家所有角色数据
     * @param uuid
     * @return
     */
    public static Map<String, RoleDataCache> loadPlayerRoleData(UUID uuid) {
        Map<String, RoleDataCache> map = new HashMap<>();
        String sql = "SELECT role_id, data FROM player_roles WHERE uuid = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String roleId = rs.getString("role_id");
                String dataJson = rs.getString("data");
                RoleDataCache data = gson.fromJson(dataJson, RoleDataCache.class);
                map.put(roleId, data);
            }
        } catch (SQLException e) {
            Main.logError("加载角色数据失败: " + e.getMessage());
        }
        return map;
    }

    /**
     * 根据角色名称列表批量加载角色数据
     * @param uuid 玩家UUID
     * @param roleIds 要加载的角色名称列表
     * @return Map<String, RoleDataCache> key为角色名称，value为角色数据
     */
    public static Map<String, RoleDataCache> loadPlayerRolesByIds(UUID uuid, List<String> roleIds) {
        Map<String, RoleDataCache> resultMap = new HashMap<>();

        if (roleIds == null || roleIds.isEmpty()) {
            return resultMap;
        }

        // 构建IN语句参数占位符(?,?,...)
        String placeholders = String.join(",", Collections.nCopies(roleIds.size(), "?"));
        String sql = "SELECT role_id, data FROM player_roles WHERE uuid = ? AND role_id IN (" + placeholders + ")";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // 设置参数
            stmt.setString(1, uuid.toString());
            for (int i = 0; i < roleIds.size(); i++) {
                stmt.setString(i + 2, roleIds.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String roleId = rs.getString("role_id");
                String dataJson = rs.getString("data");
                RoleDataCache data = gson.fromJson(dataJson, RoleDataCache.class);
                resultMap.put(roleId, data);
            }
        } catch (SQLException e) {
            Main.logError("批量加载角色数据失败: " + e.getMessage());
        }

        return resultMap;
    }



    /**
     * 加载玩家正在使用的角色列表
     * @param uuid
     * @return
     */
    public static List<String> loadPlayerActiveRoles(UUID uuid) {
        String sql = "SELECT active_roles FROM player_active_roles WHERE uuid = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String json = rs.getString("active_roles");
                return gson.fromJson(json, stringListType);
            }
        } catch (SQLException e) {
            Main.logError("加载玩家使用角色列表失败: " + e.getMessage());
        }

        return new ArrayList<>();
    }


    /**
     * 删除指定玩家的角色数据
     * @param uuid
     * @param roleId
     */
    public static void deleteRoleData(UUID uuid, String roleId) {
        String sql = "DELETE FROM player_roles WHERE uuid = ? AND role_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uuid.toString());
            stmt.setString(2, roleId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            Main.logError("删除角色数据失败: " + e.getMessage());
        }
    }


    public static void autoSave() {
        int autoTime = PluginConfig.dataConfig.getAutoSave();
        Bukkit.getScheduler().runTaskTimerAsynchronously(Main.plugin, ()->{
            PlayerDataManager.allPlayerData.forEach(((uuid, playerData) -> {
                Map<String, RoleDataCache> map = PlayerDataManager.getRoleDataCache(uuid);
                List<String> useList = new ArrayList<>();
                playerData.getUseRoleDataList().forEach(roleData -> {
                    useList.add(roleData.getRoleId());
                });
                savePlayerActiveRoles(uuid, useList);
                saveAllPlayerRoles(uuid, map);
            }));
            Main.log("保存数据完成");
        },(autoTime * 60L) * 20L,   (autoTime * 60L) * 20L);

    }



}
