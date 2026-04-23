package app.shell;

import app.calculation.CalculationException;
import app.calculation.ExpressionEvaluationService;
import app.greeting.GreetingService;
import app.io.IoService;
import app.localization.LocaleHolder;
import app.localization.LocalizationService;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;

import java.util.Locale;

@ShellComponent
public class CalculatorCommands {

    private final ExpressionEvaluationService expressionEvaluationService;
    private final GreetingService greetingService;
    private final LocalizationService localizationService;
    private final LocaleHolder localeHolder;
    private final IoService ioService;

    public CalculatorCommands(
            ExpressionEvaluationService expressionEvaluationService,
            GreetingService greetingService,
            LocalizationService localizationService,
            LocaleHolder localeHolder,
            IoService ioService
    ) {
        this.expressionEvaluationService = expressionEvaluationService;
        this.greetingService = greetingService;
        this.localizationService = localizationService;
        this.localeHolder = localeHolder;
        this.ioService = ioService;
    }

    @ShellMethod(key = "calc", value = "Calculate arithmetic expression")
    public String calc(String expression) {
        try {
            double result = expressionEvaluationService.evaluate(expression);
            return localizationService.getMessage("calculator.result", result);
        } catch (CalculationException e) {
            return localizationService.getMessage(e.getMessageCode(), e.getArgs());
        } catch (Exception e) {
            return localizationService.getMessage("calculator.error", e.getMessage());
        }
    }

    @ShellMethod(key = "greet", value = "Show greeting")
    public String greet() {
        return greetingService.greet();
    }

    @ShellMethod(key = "locale", value = "Change locale: ru or en")
    public String locale(String languageTag) {
        Locale locale = Locale.forLanguageTag(languageTag);
        localeHolder.setCurrentLocale(locale);
        return localizationService.getMessage("locale.changed", localeHolder.getCurrentLocale());
    }

    @ShellMethod(key = "current-locale", value = "Show current locale")
    public String currentLocale() {
        return localizationService.getMessage("locale.current", localeHolder.getCurrentLocale());
    }

    @ShellMethod(key = "io-service", value = "Show active IO service implementation")
    public String ioService() {
        return localizationService.getMessage("io.service.active", ioService.getClass().getSimpleName());
    }
}
