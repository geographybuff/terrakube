package io.terrakube.common.storage;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleArchivePathTest {

    @Test
    void onlyAPathSegmentIsAName() {
        assertTrue(ModuleArchivePath.isName("terraform-aws_vpc.v2"));
        for (String name : new String[]{null, "", "..", "a/b", "a\\b", "a+b"}) {
            assertFalse(ModuleArchivePath.isName(name), name);
        }
    }

    @Test
    void onlyAPathSegmentIsAVersion() {
        for (String version : new String[]{"1.0.0", "1.1.0-beta+build_1", "v2"}) {
            assertTrue(ModuleArchivePath.isVersion(version), version);
        }
        for (String version : new String[]{null, "", ".", "..", "../1.0.0", "1.0.0/..", "a/b", "a\\b", "1.0.0\n"}) {
            assertFalse(ModuleArchivePath.isVersion(version), version);
        }
    }

    private static final String ROW = "4d85165f-0e99-4d45-bdcc-6b6bf4577f27";
    private static final String OTHER_ROW = "25778e8a-6989-4792-9f38-17bb3f09543b";
    private static final String COMMIT = "0123456789abcdef0123456789abcdef01234567";
    private static final String OTHER_COMMIT = "fedcba9876543210fedcba9876543210fedcba98";

    @Test
    void rowCommitAndFolderEachChangeThePath() {
        String path = ModuleArchivePath.of("1.0.0", ROW, COMMIT, null);

        assertEquals(4, Set.of(path,
                ModuleArchivePath.of("1.0.0", OTHER_ROW, COMMIT, null),
                ModuleArchivePath.of("1.0.0", ROW, OTHER_COMMIT, null),
                ModuleArchivePath.of("1.0.0", ROW, COMMIT, "modules/vpc")).size());
        assertEquals(path, ModuleArchivePath.of("1.0.0", ROW, COMMIT, ""));
    }

    @Test
    void theFoldersTheApiDeletesHoldTheArchive() {
        String path = ModuleArchivePath.of("1.0.0", ROW, COMMIT, "modules/vpc");

        assertTrue(path.startsWith(ModuleArchivePath.ofCommit("1.0.0", ROW, COMMIT) + "/"));
        assertTrue(path.startsWith(ModuleArchivePath.ofVersion("1.0.0", ROW) + "/"));
    }

    @Test
    void valuesThatAreNoIdNeverReachThePath() {
        String withoutCommit = ModuleArchivePath.of("1.0.0", ROW, null, null);

        assertEquals(withoutCommit, ModuleArchivePath.of("1.0.0", ROW, "../../other", null));
        assertEquals(withoutCommit, ModuleArchivePath.of("1.0.0", ROW, "main", null));
        assertThrows(IllegalArgumentException.class, () -> ModuleArchivePath.of("1.0.0", "../x", COMMIT, null));
    }
}
