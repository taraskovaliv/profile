package dev.kovaliv.view;

import dev.kovaliv.utils.GsonUtils;
import io.javalin.http.Context;
import j2html.tags.specialized.HtmlTag;
import j2html.tags.specialized.LiTag;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

import static j2html.TagCreator.*;
import static java.lang.Thread.currentThread;
import static java.util.Objects.requireNonNull;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Log4j2
public class HelpersPage {

    public static HtmlTag getHelpers(Context ctx, String jsonFilename) {
        HelperPage helperPage = parseHelperPage(jsonFilename);
        helperPage.getHelpers().sort((a, b) -> b.wage.compareTo(a.wage));

        return Layout.page(
                new Layout.Meta(helperPage.title, "Лінк на збір: " + helperPage.url, "uk", "/davinchi-1-11-2024", false),
                section(div(
                        h1("Дякую всім, хто допомагав зі збором"),
                        p("Проєкти, сайти та сторінки людей, які допомогли зібрати кошти на збір «%s».".formatted(helperPage.title))
                                .withClass("lead"),
                        a("Переглянути збір").withHref(helperPage.url).withClasses("btn", "btn-brass")
                ).withClass("wrap")).withClass("page-head"),
                section(div(
                        ul(each(helperPage.helpers, HelpersPage::getHelperBlock)).withClasses("rows", "helpers")
                ).withClass("wrap")).withClass("section"));
    }

    private static LiTag getHelperBlock(Helper helper) {
        boolean hasAuthor = isNotBlank(helper.name) && isNotBlank(helper.social);
        return li(
                div(
                        h3(a(helper.getTitle()).withHref(helper.getUrl())),
                        iff(isNotBlank(helper.description), p(helper.getDescription()))
                ).withClass("row-text"),
                iff(hasAuthor, a(helper.getName()).withHref(helper.getSocial()).withClass("row-kind"))
        );
    }

    private static HelperPage parseHelperPage(String jsonFilename) {
        try (InputStream json = currentThread()
                .getContextClassLoader()
                .getResourceAsStream("helpers/" + jsonFilename + ".json")) {

            return GsonUtils.gson().fromJson(new InputStreamReader(requireNonNull(json)), HelperPage.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HelperPage {
        private String title;
        private String url;
        private List<Helper> helpers;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Helper {
        private String title;
        private String description;
        private String url;
        private String name;
        private String social;
        private Integer wage;
    }
}
