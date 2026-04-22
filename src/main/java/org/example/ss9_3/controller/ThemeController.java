package org.example.ss9_3.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Duration;

@Controller
public class ThemeController {

    private static final String THEME_COOKIE_NAME = "theme";
    private static final String LIGHT_THEME = "light";
    private static final String DARK_THEME = "dark";
    private static final Duration THEME_COOKIE_TTL = Duration.ofDays(30);

    @PostMapping("/change-theme")
    public String changeTheme(
            @RequestParam(name = "theme", defaultValue = LIGHT_THEME) String theme,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String safeTheme = normalizeTheme(theme);

        ResponseCookie themeCookie = ResponseCookie.from(THEME_COOKIE_NAME, safeTheme)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(THEME_COOKIE_TTL)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, themeCookie.toString());
        return "redirect:/";
    }

    @GetMapping("/")
    public String home(
            @CookieValue(name = THEME_COOKIE_NAME, defaultValue = LIGHT_THEME) String themeFromCookie,
            Model model
    ) {
        String safeTheme = normalizeTheme(themeFromCookie);

        model.addAttribute("currentTheme", safeTheme);
        model.addAttribute("themeClass", DARK_THEME.equals(safeTheme) ? "theme-dark" : "theme-light");

        return "home";
    }

    private String normalizeTheme(String rawTheme) {
        if (rawTheme == null) {
            return LIGHT_THEME;
        }
        return DARK_THEME.equalsIgnoreCase(rawTheme) ? DARK_THEME : LIGHT_THEME;
    }
}
