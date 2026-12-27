package dev.kovaliv.view;

import com.google.gson.JsonObject;
import j2html.tags.DomContent;
import j2html.tags.specialized.ATag;
import j2html.tags.specialized.HeadTag;
import j2html.tags.specialized.HtmlTag;

import java.time.Year;

import static j2html.TagCreator.*;

/**
 * Page shell of the profile site: head, header, footer. Styles live in /css/site.css.
 */
public class Layout {

    private static final String FONTS = "/fonts/fixel/";

    /**
     * @param path      path of the page without query, e.g. "/"
     * @param bilingual whether the page exists in both languages (adds the switcher and hreflang links)
     */
    public record Meta(String title, String description, String lang, String path, boolean bilingual) {
        public boolean isEn() {
            return "en".equals(lang);
        }
    }

    public static HtmlTag page(Meta meta, DomContent... content) {
        return html(
                head(meta),
                body(
                        a(meta.isEn() ? "Skip to content" : "Перейти до вмісту").withHref("#main").withClass("skip"),
                        supportBar(meta.isEn()),
                        siteHeader(meta),
                        main(content).withId("main"),
                        siteFooter(meta.isEn())
                )
        ).withLang(meta.lang());
    }

    private static HeadTag head(Meta meta) {
        String url = origin() + meta.path();
        String image = origin() + "/img/og.jpg";
        return j2html.TagCreator.head(
                meta().withCharset("UTF-8"),
                meta().withName("viewport").withContent("width=device-width, initial-scale=1"),
                title(meta.title()),
                meta().withName("description").withContent(meta.description()),
                meta().withName("color-scheme").withContent("light dark"),
                meta().withName("theme-color").withContent("#123a2d"),
                link().withRel("canonical").withHref(meta.bilingual() ? url + "?lang=" + meta.lang() : url),
                iff(meta.bilingual(), each(
                        alternate("uk", url + "?lang=uk"),
                        alternate("en", url + "?lang=en"),
                        alternate("x-default", url)
                )),
                property("og:type", "website"),
                property("og:title", meta.title()),
                property("og:description", meta.description()),
                property("og:url", url),
                property("og:image", image),
                property("og:locale", meta.isEn() ? "en_US" : "uk_UA"),
                meta().withName("twitter:card").withContent("summary_large_image"),
                link().withRel("icon").withType("image/x-icon").withHref("/img/favicon.ico"),
                preloadFont("fixel-display-" + (meta.isEn() ? "latin" : "cyrillic") + "-600-normal.woff2"),
                preloadFont("fixel-text-" + (meta.isEn() ? "latin" : "cyrillic") + "-400-normal.woff2"),
                link().withRel("stylesheet").withHref("/css/site.css"),
                script().withType("application/ld+json").with(rawHtml(personSchema(meta.isEn()))),
                script().withSrc("https://plausible.kovaliv.dev/js/script.js").isDefer()
                        .attr("data-domain", Base.getDomain())
        );
    }

    private static DomContent supportBar(boolean en) {
        return aside(
                a(en ? "Support Ukraine’s defenders with Come Back Alive" : "Підтримайте військових разом із «Повернись живим»")
                        .withHref("https://link.kovaliv.dev/savelife")
        ).withClass("support").attr("aria-label", en ? "Donate" : "Допомога війську");
    }

    private static DomContent siteHeader(Meta meta) {
        boolean en = meta.isEn();
        return header(div(
                a("Kovaliv DEV").withHref("/").withClass("wordmark"),
                nav(
                        a(en ? "Projects" : "Проєкти").withHref("/#projects"),
                        a(en ? "About" : "Про мене").withHref("/#about"),
                        a(en ? "Contact" : "Контакти").withHref("/#contact")
                ).withClass("menu").attr("aria-label", en ? "Main" : "Головне меню"),
                iff(meta.bilingual(), nav(
                        langLink("uk", "УКР", "Українська", !en),
                        langLink("en", "ENG", "English", en)
                ).withClass("langs").attr("aria-label", en ? "Language" : "Мова"))
        ).withClass("wrap")).withClass("site-header");
    }

    private static ATag langLink(String lang, String text, String label, boolean current) {
        return a(text).withHref("?lang=" + lang).withLang(lang)
                .attr("hreflang", lang)
                .attr("aria-label", text + ", " + label)
                .condAttr(current, "aria-current", "true");
    }

    private static DomContent siteFooter(boolean en) {
        return footer(div(
                span("© " + Year.now() + " " + (en ? "Taras Kovaliv" : "Тарас Ковалів")),
                socials()
        ).withClass("wrap")).withClass("site-footer");
    }

    public static DomContent socials() {
        return ul(
                li(external("LinkedIn", "https://link.kovaliv.dev/linkedin")),
                li(external("GitHub", "https://link.kovaliv.dev/github")),
                li(external("X", "https://link.kovaliv.dev/twitter"))
        ).withClass("socials");
    }

    public static ATag external(String text, String url) {
        return a(text).withHref(url).withTarget("_blank").withRel("noopener");
    }

    private static DomContent alternate(String lang, String url) {
        return link().withRel("alternate").attr("hreflang", lang).withHref(url);
    }

    private static DomContent property(String name, String content) {
        return meta().attr("property", name).withContent(content);
    }

    private static DomContent preloadFont(String file) {
        return link().withRel("preload").withHref(FONTS + file)
                .attr("as", "font").withType("font/woff2").attr("crossorigin", "anonymous");
    }

    private static String personSchema(boolean en) {
        JsonObject address = new JsonObject();
        address.addProperty("@type", "PostalAddress");
        address.addProperty("addressLocality", en ? "Lviv" : "Львів");
        address.addProperty("addressCountry", "UA");

        JsonObject person = new JsonObject();
        person.addProperty("@context", "https://schema.org");
        person.addProperty("@type", "Person");
        person.addProperty("name", en ? "Taras Kovaliv" : "Тарас Ковалів");
        person.addProperty("jobTitle", en ? "Java developer" : "Java-розробник");
        person.addProperty("url", origin() + "/");
        person.addProperty("image", origin() + "/img/profile.jpg");
        person.add("address", address);
        // Gson escapes <, > and & by default, so the result is safe inside a script tag
        return new com.google.gson.Gson().toJson(person);
    }

    private static String origin() {
        String host = System.getenv("HOST_URI");
        return host == null ? "" : host.replaceAll("/+$", "");
    }
}
