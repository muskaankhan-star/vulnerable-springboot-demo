package com.example.vulndemo.util;

import org.yaml.snakeyaml.Yaml;

import java.util.Map;

/**
 * Loads supplemental product config from a YAML string using snakeyaml's
 * default (unsafe) Yaml.load(). Vulnerable to CVE-2022-1471 - the default
 * Constructor allows instantiation of arbitrary Java types during
 * deserialization, which can lead to RCE if the YAML content isn't trusted.
 * The safe fix is SafeConstructor (or upgrading past 2.0, which changed the
 * default). See README.md.
 */
public class YamlConfigLoader {

    @SuppressWarnings("unchecked")
    public Map<String, Object> loadConfig(String yamlContent) {
        Yaml yaml = new Yaml();
        return (Map<String, Object>) yaml.load(yamlContent);
    }
}
