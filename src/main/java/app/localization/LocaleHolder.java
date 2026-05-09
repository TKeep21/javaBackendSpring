package app.localization;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class LocaleHolder {

    private Locale currentLocale = Locale.ENGLISH;

    public Locale getCurrentLocale() {
        return currentLocale;
    }

    public void setCurrentLocale(Locale currentLocale) {
        this.currentLocale = currentLocale;
    }
}