package etl.extract;

import org.jdom2.*;
import org.jdom2.input.SAXBuilder;
import java.io.File;
import java.util.*;

public class XmlExtractor {
    public List<Element> extract(String filePath, String childTag) throws Exception {
        SAXBuilder builder = new SAXBuilder();
        Document doc = builder.build(new File(filePath));
        return doc.getRootElement().getChildren(childTag);
    }
}
