package io.terrakube.common.storage;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Where a module version's {@code module.zip} is stored below the module's folder:
 * {@code <version>/<version row id>/<commit>/<folder hash>}. The registry writes and reads it and the API deletes it.
 * A moved tag, a tag that was deleted and created again and a changed module folder each get a path of their own, so
 * a slow clone of the old code can never replace the new archive.
 */
public final class ModuleArchivePath {

    // A tag's object id, SHA-1 or SHA-256. The value can be written through the API, so nothing else goes into a path.
    private static final Pattern OBJECT_ID = Pattern.compile("[0-9a-f]{40}|[0-9a-f]{64}");
    // One path segment each. The registry serves nothing else, so nothing else has an archive.
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
    private static final Pattern VERSION = Pattern.compile("[0-9A-Za-z][0-9A-Za-z.+_-]{0,127}");
    private static final String NO_COMMIT = "no-commit";

    private ModuleArchivePath() {
    }

    /** False for a name of an organization, module or provider that is no path segment. */
    public static boolean isName(String name) {
        return name != null && NAME.matcher(name).matches();
    }

    /** False for a version that is no path segment, such as {@code ../other}: a version row can hold any text. */
    public static boolean isVersion(String version) {
        return version != null && VERSION.matcher(version).matches();
    }

    /** False for a version without a usable commit. Its archive cannot be compared with one. */
    public static boolean isCommit(String commit) {
        return commit != null && OBJECT_ID.matcher(commit).matches();
    }

    public static String of(String version, String versionId, String commit, String folder) {
        return ofCommit(version, versionId, commit) + "/" + hash(folder == null ? "" : folder);
    }

    /** Holds the archives of one commit, for every module folder. */
    public static String ofCommit(String version, String versionId, String commit) {
        return ofVersion(version, versionId) + "/" + (isCommit(commit) ? commit : NO_COMMIT);
    }

    /** Holds every archive of one version row. */
    public static String ofVersion(String version, String versionId) {
        return version + "/" + UUID.fromString(versionId);
    }

    private static String hash(String folder) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(folder.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest, 0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
