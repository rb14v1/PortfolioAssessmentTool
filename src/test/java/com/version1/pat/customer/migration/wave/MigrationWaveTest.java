package com.version1.pat.customer.migration.wave;

import com.version1.pat.customer.migration.MigrationTest;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;

public class MigrationWaveTest {

    public static MigrationWave getMockMigrationWave() {
        MigrationWave migrationWave = new MigrationWave();
        migrationWave.setMigration(MigrationTest.getMockMigration());
        migrationWave.setId(1l);
        migrationWave.setName("test");
        migrationWave.setStatus(MigrationStatus.NOT_STARTED);
        return migrationWave;
    }
}
