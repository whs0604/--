package com.travel.service;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;
import org.springframework.stereotype.Service;

@Service
public class MarkdownService {
    private final Parser parser=Parser.builder().build();
    private final HtmlRenderer renderer=HtmlRenderer.builder().escapeHtml(true).build();
    private final PolicyFactory policy=new HtmlPolicyBuilder()
            .allowElements("p","br","strong","em","ul","ol","li","h1","h2","h3","h4","blockquote","code","pre","hr","table","thead","tbody","tr","th","td")
            .allowAttributes("class").onElements("code","pre","table")
            .toFactory();
    public String render(String markdown){return policy.sanitize(renderer.render(parser.parse(markdown==null?"":markdown)));}
}
