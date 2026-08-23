package vn.rikkei.crm.chunking;

import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.transformer.splitter.TextSplitter;

/** Splits before Markdown headings; the heading remains with the section it names. */
public final class HeaderBasedMarkdownTextSplitter extends TextSplitter {
    @Override
    protected List<String> splitText(String text) {
        List<String> sections = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : text.split("\\R")) {
            if (line.matches("^#{1,6}\\s+.*") && !current.isEmpty()) {
                sections.add(current.toString().trim());
                current.setLength(0);
            }
            current.append(line).append(System.lineSeparator());
        }
        if (!current.isEmpty()) sections.add(current.toString().trim());
        return sections;
    }
}
