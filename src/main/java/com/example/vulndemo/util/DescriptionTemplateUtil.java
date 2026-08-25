package com.example.vulndemo.util;

import org.apache.commons.text.StringSubstitutor;

import java.util.Map;

/**
 * Uses commons-text 1.6's StringSubstitutor to render product description
 * templates like "Fresh ${name}, only $${price}!". Vulnerable to
 * CVE-2022-42889 ("Text4Shell") - versions before 1.10.0 enable script/dns/url
 * interpolators by default, allowing RCE if user-controlled input reaches
 * the template. See README.md.
 */
public class DescriptionTemplateUtil {

    public String renderDescription(String template, Map<String, String> values) {
        StringSubstitutor substitutor = new StringSubstitutor(values);
        substitutor.setEscapeChar((char) 0);
        return substitutor.replace(template);
    }
}
