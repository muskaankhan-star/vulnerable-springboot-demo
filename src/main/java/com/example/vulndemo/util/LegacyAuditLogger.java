package com.example.vulndemo.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Deliberately uses log4j 1.x (org.apache.log4j.*), not SLF4J/Logback which
 * Spring Boot normally ships with. log4j 1.x is EOL and CVE-affected -
 * see README.md for the specific CVE IDs.
 *
 * This is the intentional test case for the fix-and-verify retry loop: the
 * real fix is migrating to log4j2, where every class lives under
 * org.apache.logging.log4j.* instead of org.apache.log4j.* - a naive
 * "bump the version number" fix will NOT compile, since the package no
 * longer exists at all under the old name. An agent fixing this needs to
 * actually update the import and adjust the API calls, not just the pom.xml
 * version number.
 */
public class LegacyAuditLogger {

    private static final Logger logger = LogManager.getLogger(LegacyAuditLogger.class);

    public void logProductAccess(Long productId) {
        logger.info("Product accessed: id=" + productId);
    }

    public void logProductCreated(Long productId, String name) {
        logger.info("Product created: id=" + productId + " name=" + name);
    }
}
