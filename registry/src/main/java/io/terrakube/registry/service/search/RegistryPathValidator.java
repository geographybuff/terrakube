package io.terrakube.registry.service.search;

import io.terrakube.common.storage.ModuleArchivePath;

/**
 * Validates organization, module, provider, platform, and version path parameters against strict
 * allowlists before interpolating them into Elide RSQL or GraphQL queries.
 */
public final class RegistryPathValidator {

    private RegistryPathValidator() {
    }

    public static boolean isValidIdentifier(String value) {
        return ModuleArchivePath.isName(value);
    }

    public static boolean isValidIdentifiers(String... values) {
        if (values == null || values.length == 0) {
            return false;
        }
        for (String value : values) {
            if (!isValidIdentifier(value)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidVersion(String value) {
        return ModuleArchivePath.isVersion(value);
    }
}
