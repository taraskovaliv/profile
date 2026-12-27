package dev.kovaliv.view;

import io.javalin.http.Context;
import j2html.tags.DomContent;
import j2html.tags.specialized.HtmlTag;

import java.util.List;

import static dev.kovaliv.view.Layout.external;
import static dev.kovaliv.view.Layout.socials;
import static j2html.TagCreator.*;

public class Pages {

    private static final String KEBUK_URL = "https://link.kovaliv.dev/kebuk";
    private static final String KEBUK_ANDROID_URL = "https://play.google.com/store/apps/details?id=ua.com.kebuk.app";

    private record Text(String uk, String en) {
        String in(boolean isEn) {
            return isEn ? en : uk;
        }
    }

    private record Project(String image, String url, Text title, Text kind, Text description) {
    }

    private static final List<Project> PROJECTS = List.of(
            new Project("/img/stop_ru_music.webp", "https://link.kovaliv.dev/stoprumusic",
                    new Text("STOPruMUSIC", "STOPruMUSIC"),
                    new Text("Вебсервіс", "Web service"),
                    new Text("Допомагає позбутися російської музики у Spotify.",
                            "Helps you get rid of Russian music on Spotify.")),
            new Project("/img/spike.webp", "https://link.kovaliv.dev/spike",
                    new Text("Spike", "Spike"),
                    new Text("Застосунок для Android", "Android app"),
                    new Text("Списки справ і покупок. Розпізнає параметри завдання просто з тексту.",
                            "To-do and shopping lists. It picks up task details straight from the text you type.")),
            new Project("/img/electricity.webp", "https://electricity.kovaliv.dev",
                    new Text("Імпорт та експорт електроенергії", "Electricity import and export"),
                    new Text("Вебзастосунок", "Web app"),
                    new Text("Статистика перетоків електроенергії між Україною та сусідніми країнами.",
                            "Statistics on electricity flows between Ukraine and its neighbours.")),
            new Project("/img/made-in-ukraine.webp", "https://made-in-ukraine.kovaliv.dev",
                    new Text("Товари «Національного кешбеку»", "National Cashback products"),
                    new Text("Вебсайт", "Website"),
                    new Text("Товари українського виробництва, які беруть участь у програмі «Національний кешбек».",
                            "Ukrainian-made products that take part in the National Cashback programme."))
    );

    public static HtmlTag getIndex(Context ctx) {
        boolean en = isEn(ctx);
        Layout.Meta meta = en
                ? new Layout.Meta("Taras Kovaliv, Java developer from Lviv",
                "Taras Kovaliv is a Java developer from Lviv. He builds web services and mobile apps, including the Kebuk bookstore.",
                "en", "/", true)
                : new Layout.Meta("Тарас Ковалів, Java-розробник зі Львова",
                "Тарас Ковалів, Java-розробник зі Львова. Створює вебсервіси та мобільні застосунки, серед них книгарня Kebuk.",
                "uk", "/", true);
        return Layout.page(meta, hero(en), projects(en), about(en), contact(en));
    }

    public static HtmlTag getError(Context ctx) {
        boolean en = isEn(ctx);
        String title = attribute(ctx, "title", en ? "Something went wrong" : "Щось пішло не так");
        return message(ctx, en, title, attribute(ctx, "error", null));
    }

    public static HtmlTag getSuccess(Context ctx) {
        boolean en = isEn(ctx);
        String title = attribute(ctx, "title", en ? "Done" : "Готово");
        return message(ctx, en, title, attribute(ctx, "message", null));
    }

    private static HtmlTag message(Context ctx, boolean en, String title, String text) {
        Layout.Meta meta = new Layout.Meta(title, text == null ? title : text, en ? "en" : "uk", ctx.path(), false);
        return Layout.page(meta, section(div(
                h1(title),
                iff(text != null, p(text).withClass("lead")),
                a(attribute(ctx, "back_text", en ? "Back to home page" : "На головну"))
                        .withHref(attribute(ctx, "back_path", "/")).withClasses("btn", "btn-brass")
        ).withClass("wrap")).withClasses("page-head", "page-message"));
    }

    private static String attribute(Context ctx, String name, String fallback) {
        String value = ctx.sessionAttribute(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    private static boolean isEn(Context ctx) {
        return "en".equals(Base.getLang(ctx));
    }

    private static DomContent hero(boolean en) {
        return section(
                div(
                        h1(en ? "Taras Kovaliv" : "Тарас Ковалів"),
                        p(en ? "Java developer from Lviv. I build web services and mobile apps."
                                : "Java-розробник зі Львова. Створюю вебсервіси та мобільні застосунки.").withClass("lead"),
                        div(
                                a(en ? "View projects" : "Переглянути проєкти").withHref("#projects").withClasses("btn", "btn-brass"),
                                a(en ? "Get in touch" : "Написати мені").withHref("#contact").withClasses("btn", "btn-line")
                        ).withClass("actions"),
                        socials()
                ).withClass("hero-text"),
                img().withSrc("/img/profile.webp").withClass("hero-photo")
                        .withAlt(en ? "Portrait of Taras Kovaliv" : "Портрет Тараса Коваліва")
                        .withWidth("935").withHeight("1013").attr("fetchpriority", "high")
        ).withClass("hero");
    }

    private static DomContent projects(boolean en) {
        return section(div(
                h2(en ? "Projects" : "Проєкти"),
                kebuk(en),
                ul(each(PROJECTS, project -> projectRow(project, en))).withClass("rows")
        ).withClass("wrap")).withId("projects").withClass("section");
    }

    private static DomContent kebuk(boolean en) {
        return article(
                a(img().withSrc("/img/kebuk.webp").withAlt("").withWidth("1520").withHeight("800").attr("loading", "lazy"))
                        .withHref(KEBUK_URL).withTabindex(-1).attr("aria-hidden", "true").withClass("kebuk-image"),
                div(
                        h3(a("Kebuk").withHref(KEBUK_URL)),
                        p(en ? "A bookstore of Ukrainian e-books and audiobooks. It also compares prices across other stores and gives readers a place to talk about books."
                                : "Книгарня українських електронних та аудіокниг. А ще порівняння цін в інших книгарнях і місце, де читачі говорять про книги."),
                        ul(
                                li(en ? "Prices from more than 40 Ukrainian bookstores" : "Ціни з понад 40 українських книгарень"),
                                li(en ? "Read online, in the Android app, on Kindle or PocketBook" : "Читання онлайн, у застосунку для Android, на Kindle і PocketBook"),
                                li(en ? "Reading diary, book clubs and second-hand books" : "Щоденник читача, читацькі клуби та вживані книги")
                        ).withClass("facts"),
                        div(
                                a(en ? "Open Kebuk" : "Відкрити Kebuk").withHref(KEBUK_URL).withClasses("btn", "btn-brass"),
                                external("Google Play", KEBUK_ANDROID_URL).withClasses("btn", "btn-line")
                        ).withClass("actions"),
                        p(
                                text(en ? "In the press: " : "Про Kebuk писали "),
                                external("dev.ua", en ? "https://dev.ua/en/news/kebuk-1770133407" : "https://dev.ua/news/kebuk-1770133406"),
                                text(en ? " and " : " та "),
                                external("ITC.ua", "https://itc.ua/ua/novini/ukrayinets-zapustyv-sajt-agregator-knygaren-kebuk-z-porivnyannyam-tsin-pereprodazhem-ta-chytatskym-shhodennykom/")
                        ).withClass("press")
                ).withClass("kebuk-text")
        ).withClass("kebuk");
    }

    private static DomContent projectRow(Project project, boolean en) {
        return li(
                div(img().withSrc(project.image()).withAlt("").withWidth("609").withHeight("390").attr("loading", "lazy"))
                        .withClass("row-image"),
                div(
                        h3(a(project.title().in(en)).withHref(project.url())),
                        p(project.description().in(en))
                ).withClass("row-text"),
                span(project.kind().in(en)).withClass("row-kind")
        );
    }

    private static DomContent about(boolean en) {
        return section(div(
                h2(en ? "About me" : "Про мене"),
                div(
                        p(en ? "I have been developing commercial software for more than 5 years and have worked in the automotive and fintech sectors."
                                : "Понад 5 років займаюся комерційною розробкою. Працював у сферах автомотив та фінтех.").withClass("large"),
                        p(en ? "I have experience with websites, mobile apps and services. I learn easily and enjoy picking up new technologies."
                                : "Маю досвід розробки вебсайтів, мобільних застосунків і сервісів. Легко навчаюся та готовий опановувати нові технології.")
                )
        ).withClasses("wrap", "about")).withId("about").withClass("section");
    }

    private static DomContent contact(boolean en) {
        return section(div(
                h2(en ? "Want to work together?" : "Хочете обговорити співпрацю?"),
                p(en ? "Write to me by email:" : "Напишіть мені на пошту:"),
                Base.getEmail().withClass("email")
        ).withClass("wrap")).withId("contact").withClass("contact");
    }
}
