package app.greeting;

import app.localization.LocalizationService;
import app.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    private final User user;
    private final LocalizationService localizationService;

    public GreetingService(@Value("${app.user}") User user, LocalizationService localizationService) {
        this.user = user;
        this.localizationService = localizationService;
    }

    public String greet() {
        return localizationService.getMessage("greeting.message", user.getForm().getDisplayValue(), user.getName());
    }
}
