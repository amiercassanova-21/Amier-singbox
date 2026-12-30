package io.nekohasekai.sagernet.database

import io.nekohasekai.sagernet.amier.proxy.PingRowDao
import io.nekohasekai.sagernet.amier.proxy.PingRow
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.usage.DailyUsage
import io.nekohasekai.sagernet.amier.usage.DailyUsageDao
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.fmt.gson.GsonConverters
import io.nekohasekai.sagernet.amier.lock.LockedProfile
import io.nekohasekai.sagernet.amier.lock.LockedProfileDao
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProxyGroup::class,
        ProxyEntity::class,
        RuleEntity::class,
        AssetEntity::class,
        DailyUsage::class,
        LockedProfile::class,
        PingRow::class,
    ],
    version = 5,
)
@TypeConverters(value = [KryoConverters::class, GsonConverters::class])
abstract class SagerDatabase : RoomDatabase() {

    companion object {
        // Amier: tabel kuota harian. Hanya menambah tabel; data lama tidak disentuh.
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `daily_usage` (`day` TEXT NOT NULL, `rx` INTEGER NOT NULL, `tx` INTEGER NOT NULL, PRIMARY KEY(`day`))",
                )
            }
        }

        // Amier: tabel config terkunci. Hanya menambah tabel; data lama tidak disentuh.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `amier_locked` (`profileId` INTEGER NOT NULL, `body` TEXT NOT NULL, `fingerprint` TEXT NOT NULL, PRIMARY KEY(`profileId`))",
                )
            }
        }

        // Amier: tabel riwayat ping. Hanya menambah tabel; data lama tidak disentuh.
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `amier_ping` (`profileId` INTEGER NOT NULL, `history` TEXT NOT NULL, `score` INTEGER NOT NULL, `label` TEXT NOT NULL, PRIMARY KEY(`profileId`))",
                )
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `rules` ADD COLUMN `dnsServerAddress` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `rules` ADD COLUMN `dnsSearchDomain` TEXT NOT NULL DEFAULT ''")

                val proxyColumns = listOf(
                    "id", "groupId", "type", "userOrder", "tx", "rx", "status", "ping", "uuid", "error",
                    "socksBean", "httpBean", "ssBean", "vmessBean", "trojanBean", "trojanGoBean",
                    "mieruBean", "naiveBean", "hysteriaBean", "tuicBean", "juicityBean", "sshBean",
                    "wgBean", "awgBean", "masterDnsVPNBean", "byeDPIBean", "shadowTLSBean", "anyTLSBean",
                    "chainBean", "nekoBean", "configBean", "snellBean", "directBean", "tailscaleBean",
                    "tailcatBean", "masqueBean", "openVPNBean", "openConnectBean", "proxySetBean",
                    "trustTunnelBean", "shadowQUICBean", "customPluginBean",
                ).joinToString(", ") { "`$it`" }

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `proxy_entities_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `groupId` INTEGER NOT NULL,
                        `type` INTEGER NOT NULL,
                        `userOrder` INTEGER NOT NULL,
                        `tx` INTEGER NOT NULL,
                        `rx` INTEGER NOT NULL,
                        `status` INTEGER NOT NULL,
                        `ping` INTEGER NOT NULL,
                        `uuid` TEXT NOT NULL,
                        `error` TEXT,
                        `socksBean` BLOB,
                        `httpBean` BLOB,
                        `ssBean` BLOB,
                        `vmessBean` BLOB,
                        `trojanBean` BLOB,
                        `trojanGoBean` BLOB,
                        `mieruBean` BLOB,
                        `naiveBean` BLOB,
                        `hysteriaBean` BLOB,
                        `tuicBean` BLOB,
                        `juicityBean` BLOB,
                        `sshBean` BLOB,
                        `wgBean` BLOB,
                        `awgBean` BLOB,
                        `masterDnsVPNBean` BLOB,
                        `byeDPIBean` BLOB,
                        `shadowTLSBean` BLOB,
                        `anyTLSBean` BLOB,
                        `chainBean` BLOB,
                        `nekoBean` BLOB,
                        `configBean` BLOB,
                        `snellBean` BLOB,
                        `directBean` BLOB,
                        `tailscaleBean` BLOB,
                        `tailcatBean` BLOB,
                        `masqueBean` BLOB,
                        `openVPNBean` BLOB,
                        `openConnectBean` BLOB,
                        `proxySetBean` BLOB,
                        `trustTunnelBean` BLOB,
                        `shadowQUICBean` BLOB,
                        `customPluginBean` BLOB
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "INSERT INTO `proxy_entities_new` ($proxyColumns) SELECT $proxyColumns FROM `proxy_entities` WHERE `type` != 3",
                )
                db.execSQL("DROP TABLE `proxy_entities`")
                db.execSQL("ALTER TABLE `proxy_entities_new` RENAME TO `proxy_entities`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `groupId` ON `proxy_entities` (`groupId`)")
            }
        }

        @OptIn(DelicateCoroutinesApi::class)
        @Suppress("EXPERIMENTAL_API_USAGE")
        val instance by lazy {
            SagerNet.application.getDatabasePath(Key.DB_PROFILE).parentFile?.mkdirs()
            Room.databaseBuilder(SagerNet.application, SagerDatabase::class.java, Key.DB_PROFILE)
                .setJournalMode(JournalMode.TRUNCATE)
                .allowMainThreadQueries()
                .enableMultiInstanceInvalidation()
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .fallbackToDestructiveMigrationOnDowngrade(true)
                .setQueryExecutor { GlobalScope.launch { it.run() } }
                .build()
        }

        val groupDao get() = instance.groupDao()
        val proxyDao get() = instance.proxyDao()
        val rulesDao get() = instance.rulesDao()
        val assetDao get() = instance.assetDao()
        val dailyUsageDao get() = instance.dailyUsageDao()
        val lockedProfileDao get() = instance.lockedProfileDao()
        val pingRowDao get() = instance.pingRowDao()
    }

    abstract fun groupDao(): ProxyGroup.Dao
    abstract fun proxyDao(): ProxyEntity.Dao
    abstract fun rulesDao(): RuleEntity.Dao
    abstract fun assetDao(): AssetEntity.Dao
    abstract fun dailyUsageDao(): DailyUsageDao
    abstract fun lockedProfileDao(): LockedProfileDao
    abstract fun pingRowDao(): PingRowDao
}
