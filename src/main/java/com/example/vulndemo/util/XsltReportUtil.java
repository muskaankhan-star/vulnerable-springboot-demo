package com.example.vulndemo.util;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * Transforms a product XML document using a caller-supplied XSLT stylesheet,
 * forcing Xalan-J as the transformer implementation. Vulnerable to
 * CVE-2022-34169 - an integer truncation bug in Xalan's XSLT number
 * formatting can be triggered by a crafted stylesheet, leading to type
 * confusion and potential arbitrary code execution. See README.md.
 */
public class XsltReportUtil {

    public String transform(String xml, String xslt) throws Exception {
        TransformerFactory factory =
                TransformerFactory.newInstance("org.apache.xalan.processor.TransformerFactoryImpl", null);
        Transformer transformer = factory.newTransformer(new StreamSource(new StringReader(xslt)));
        StringWriter writer = new StringWriter();
        transformer.transform(new StreamSource(new StringReader(xml)), new StreamResult(writer));
        return writer.toString();
    }
}
