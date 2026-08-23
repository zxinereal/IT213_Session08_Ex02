package vn.rikkei.crm.chunking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CrmTextSplitterConfiguration {
    private static final Logger log = LoggerFactory.getLogger(CrmTextSplitterConfiguration.class);

    /** Type A: retain neighbouring numbered steps; 120 chars avoids orphan step fragments. */
    @Bean("refundTokenTextSplitter")
    TextSplitter refundTokenTextSplitter() {
        TextSplitter splitter = new TokenTextSplitter(600, 120, 5, 10_000, true);
        log.info("TEXT_SPLITTER_REGISTERED name=refundTokenTextSplitter strategy=token chunkSize=600 minChunkSizeChars=120");
        return splitter;
    }

    /** Type B: headings become semantic boundaries, retaining chapter/article structure. */
    @Bean("loyaltyHeaderTextSplitter")
    TextSplitter loyaltyHeaderTextSplitter() {
        TextSplitter splitter = new HeaderBasedMarkdownTextSplitter();
        log.info("TEXT_SPLITTER_REGISTERED name=loyaltyHeaderTextSplitter strategy=markdown-header");
        return splitter;
    }
}
