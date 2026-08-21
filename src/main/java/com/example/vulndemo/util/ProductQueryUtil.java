package com.example.vulndemo.util;

import org.apache.commons.jxpath.JXPathContext;

/**
 * Evaluates a caller-supplied expression against a Product bean using
 * commons-jxpath. Vulnerable to CVE-2022-41852 - JXPath expressions can
 * invoke arbitrary constructors and methods via reflection (e.g.
 * "new java.lang.ProcessBuilder(...)"), so passing an untrusted expression
 * straight to JXPathContext.getValue() can lead to RCE. See README.md.
 */
public class ProductQueryUtil {

    public Object evaluate(Object bean, String expression) {
        JXPathContext context = JXPathContext.newContext(bean);
        return context.getValue(expression);
    }
}
