package org.example.com619.com619controller.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the Vue app's index.html for the app's own pages, so they load when opened directly.
 *
 * <p>The Vue router uses HTML5 history mode, so paths such as {@code /policies/terms-of-use} exist only
 * in the browser, not as files in {@code static/}. Clicking a link inside the app works, but a new tab,
 * a refresh or a bookmark asks the server for that path, and Spring answers 404 ("No static resource").
 * The sign up form's policy links open in a new tab, so they depend on this.
 *
 * <p>The frontend's web.xml fallback does not help here: this app runs as an executable Spring Boot jar,
 * which never reads web.xml.
 *
 * <p>This is a plain {@link Controller}, not a {@code RestController}, so the {@code /api/v1} prefix
 * from {@code WebConfig} does not apply. Keep the paths in step with the routes in the frontend's
 * {@code src/router}, and with {@link #PAGE_PATHS}, which SecurityConfig makes public.
 */
@Controller
public class SpaPageController {

    /**
     * Ant patterns for the app's pages. The page shell holds no private data: the Vue router guards
     * decide who sees what, and the API checks the JWT on every call. A browser never sends the
     * Authorization header when it loads a page, so these must be public for a refresh to work.
     */
    private static final String[] PAGE_PATHS = {
            "/auth",
            "/forbidden",
            "/recipes/*",
            "/recipes/*/edit",
            "/policies/*",
            "/profile",
            "/profile/*",
    };

    public static String[] pagePaths() {
        return PAGE_PATHS.clone();
    }

    /**
     * Forwards an app page to index.html, so the Vue router can show it.
     *
     * @return a forward to the app shell
     */
    @GetMapping({
            "/auth",
            "/forbidden",
            "/recipes/{page}",
            "/recipes/{recipeId}/edit",
            "/policies/{name}",
            "/profile",
            "/profile/{page}",
    })
    public String page() {
        return "forward:/index.html";
    }
}
