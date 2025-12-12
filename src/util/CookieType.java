package util;

import lombok.ToString;

@ToString
public enum CookieType {
    COOKIE1, COOKIE2, COOKIE3, COOKIE4,
    NONE; // ONLY USE IN SELECT PANEL

    public static CookieType getCookieType(int cookieId) {
        if (cookieId == 1) {
            return COOKIE1;
        } else if (cookieId == 2) {
            return COOKIE2;
        } else if (cookieId == 3) {
            return COOKIE3;
        } else {
            return COOKIE4;
        }
    }
}
